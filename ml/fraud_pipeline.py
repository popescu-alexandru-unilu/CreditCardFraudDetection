import argparse
import json
import os
import pickle
import sys
from pathlib import Path
import optuna
import numpy as np
import pandas as pd
import lightgbm as lgb
import xgboost as xgb
from bisect import bisect_left
from data_contract import validate_data_contract
from sklearn.model_selection import ParameterGrid
from sklearn.ensemble import RandomForestClassifier
from sklearn.feature_selection import mutual_info_classif
from sklearn.metrics import precision_score, average_precision_score,recall_score, confusion_matrix, f1_score, roc_auc_score
from pulp import LpProblem, LpMinimize, LpVariable, lpSum, PULP_CBC_CMD, LpStatus, value


optuna.logging.set_verbosity(optuna.logging.WARNING)

TARGET_COL = "is_fraud"
TIME_COL = "trans_date_trans_time"

REQUIRED_RAW_COLS = [TIME_COL, TARGET_COL, "cc_num", "amt", "category", "lat","long", "merch_lat", "merch_long", "city_pop" ,"dob"]

RANDOM_STATE = 42
CORR_THRESHOLD = 0.95
FINAL_K = 50
K_VALUES = [30, 50, 70, "all"]
DEFAULT_ARTIFACTS_DIR = Path("ml_service")/"artifacts"


def to_serializable(value):
    if isinstance(value, dict):
        return {str(key) : to_serializable(item) for key, item in value.items()}
    if isinstance(value, (list, tuple, set)):
        return [to_serializable(item) for item in value]

    if isinstance(value,(np.ndarray, pd.Series, pd.Index)):
        return to_serializable(value.tolist())

    if isinstance(value, np.integer):
        return int(value)

    if isinstance(value, np.floating):
        return float(value)

    return value

def load_data(data_path):
    if not os.path.exists(data_path):
        raise FileNotFoundError(f"Path checked: {data_path}")
    df = pd.read_csv(data_path)

    if "Unnamed: 0" in df.columns:
        df = df.drop(columns=["Unnamed: 0"])

    print("loaded before data contract:", df.shape)
    print("Columns:", df.columns.tolist())
    print(df.head())
    
    #validate data contract before processing
    df = validate_data_contract(df, dataset_name="Sparkov fraudTrain", remove_duplicates=True)
    print("Loaded after data contract:", df.shape)
    return df

def save_json_file(path, payload):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(to_serializable(payload), indent=2), encoding="utf-8")

def save_pickle_file(path, payload):
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("wb") as handle:
        pickle.dump(payload, handle)

def save_model_file(model, path):
    path.parent.mkdir(parents=True, exist_ok=True)
    if isinstance(model ,xgb.XGBClassifier):
        model.save_model(str(path))
    elif isinstance(model, lgb.LGBMClassifier):
        model.booster_.save_model(str(path))
    else:
        save_pickle_file(path, model)

def save_manifest_json(artifact_dir, manifest):
    save_json_file(artifact_dir/"model_manifest.json", manifest)

def save_prep_files(artifact_dir, candidate_builder, selector, selected_feature_names, base_feature_cols):
    save_json_file(artifact_dir/"candidate_builder.json", candidate_builder)
    save_json_file(artifact_dir/"selector_state.json", { "medians": selector["medians"].to_dict(), "constant_features": selector["constant_features"], "correlated_features": selector["correlated_features"]})
    save_json_file(artifact_dir/"selected_features.json",{"selected_features":selected_feature_names,
            "base_feature_cols":base_feature_cols})


def calc_dist_km(lat1, lon1, lat2, lon2):
    radius_km = 6371.0

    lat1 =np.radians(pd.Series(lat1).astype(float))
    lon1 = np.radians(pd.Series(lon1).astype(float))
    lat2 = np.radians(pd.Series(lat2).astype(float))
    lon2 = np.radians(pd.Series(lon2).astype(float))

    dlat = lat2 - lat1
    dlon = lon2 - lon1

    a = (np.sin(dlat / 2.0)** 2 + np.cos(lat1) * np.cos(lat2) * np.sin(dlon/2.0) ** 2 )
    c = 2 * np.arcsin(np.sqrt(a))
    return radius_km * c


def add_recent_card_features(data):
    txn_count_last_1h = np.zeros(len(data), dtype=np.int32)
    total_amt_last_24h = np.zeros(len(data), dtype=np.float64)
    unique_merchants_last_24h = np.zeros(len(data), dtype=np.int32)
    one_hour_ns = pd.Timedelta("1h").value
    twenty_four_hours_ns = pd.Timedelta("24h").value

    if "merchant" in data.columns:
        merchant_codes = pd.factorize(data["merchant"])[0]
    else:
        merchant_codes = np.zeros(len(data), dtype=np.int32)

    for _, idx in data.groupby("cc_num", sort=False).groups.items():
# velocity features must be calculated per card not globally.
        idx = np.asarray(idx)
        times = data.loc[idx, TIME_COL].astype("int64").to_numpy()
        amounts = data.loc[idx, "amt"].to_numpy()
        merchants = merchant_codes[idx]
        order = np.argsort(times)
        idx_ordered = idx[order]
        times = times[order]
        amounts = amounts[order]
        merchants = merchants[order]
        start_1h = 0
        start_24h = 0
        running_total_24h = 0.0
        merchant_counts = {}
        for i in range(len(times)):
            current_time = times[i]
            cutoff_1h = current_time - one_hour_ns
            start_1h = bisect_left(times, cutoff_1h, lo=start_1h, hi=i)
            while start_24h < i and times[start_24h] < current_time - twenty_four_hours_ns:
                old_merchant = merchants[start_24h]
                old_amount = amounts[start_24h]
                running_total_24h -= old_amount
                merchant_counts[old_merchant] -= 1
                if merchant_counts[old_merchant] == 0:
                    del merchant_counts[old_merchant]
                start_24h += 1

            txn_count_last_1h[idx_ordered[i]] = i - start_1h
            total_amt_last_24h[idx_ordered[i]] = running_total_24h
            unique_merchants_last_24h[idx_ordered[i]] = len(merchant_counts)
            current_merchant = merchants[i]
            running_total_24h += amounts[i]
            merchant_counts[current_merchant] = merchant_counts.get(current_merchant, 0) + 1

    data["txn_count_last_1h"] = txn_count_last_1h
    data["total_amt_last_24h"] = total_amt_last_24h
    data["unique_merchants_last_24h"] = unique_merchants_last_24h
    return data

def make_features(df):
    missing_raw_cols = [col for col in REQUIRED_RAW_COLS if col not in df.columns]
    if missing_raw_cols:
        raise ValueError(f"Missing raw columns: {missing_raw_cols}")
    df[TIME_COL] = pd.to_datetime(df[TIME_COL], errors="coerce")
    df["dob"] = pd.to_datetime(df["dob"], errors="coerce")
    # check if required cols exist
    df = df.dropna(subset=[TIME_COL, TARGET_COL, "cc_num", "amt"]).copy()
    df[TARGET_COL] = df[TARGET_COL].astype(int)# fraud label to numeric

    df = df.sort_values(TIME_COL).reset_index(drop=True)
    df["amount_log"] = np.log1p(df["amt"])
    df["hour"] = df[TIME_COL].dt.hour
    df["dayofweek"] = df[TIME_COL].dt.dayofweek
    df["is_night"] = df["hour"].isin([0, 1, 2, 3, 4, 5]).astype(int)
    df["is_weekend"] = df["dayofweek"].isin([5, 6]).astype(int)#whether it happened on Saturday or Sunday

    df["customer_age"] = (df[TIME_COL] - df["dob"]).dt.days / 365.25#age of cardholder
    df["customer_age"] = df["customer_age"].clip(lower=0, upper=120)
    df["city_pop_log"] = np.log1p(df["city_pop"])
    df["merchant_distance_km"] = calc_dist_km(df["lat"], df["long"],df["merch_lat"],df["merch_long"])
    g_user = df.groupby("cc_num", sort=False)
    df["past_txn_count"] = g_user.cumcount()#how many earlier transactions this card already had

    user_cumsum_amt = g_user["amt"].cumsum()
    user_cumsum_amt_sq = g_user["amt"].transform(lambda s: (s ** 2).cumsum())

    past_amt_sum = user_cumsum_amt - df["amt"]
    past_amt_sq_sum = user_cumsum_amt_sq - (df["amt"] ** 2)
    past_count = df["past_txn_count"]
    past_amt_mean = past_amt_sum / past_count.replace(0, np.nan)
    past_amt_var =((past_amt_sq_sum - (past_amt_sum ** 2 / past_count.replace(0, np.nan)))/(past_count - 1).replace(0, np.nan))
        # if their spending jumps around a lot , variance is high
    past_amt_std = np.sqrt(past_amt_var.clip(lower=0))

    df["amount_vs_past_mean"] = df["amt"] / past_amt_mean.replace(0, np.nan)
    df["amount_zscore"] = (df["amt"] - past_amt_mean) / past_amt_std.replace(0, np.nan)
    df["amount_vs_past_mean"] = df["amount_vs_past_mean"].replace([np.inf, -np.inf], np.nan).fillna(1.0)#curr 
    df["amount_zscore"] = df["amount_zscore"].replace([np.inf, -np.inf], np.nan).fillna(0.0)
    g_user_cat = df.groupby(["cc_num", "category"], sort=False)
    df["category_txn_count_past"] = g_user_cat.cumcount()

    cat_cumsum_amt = g_user_cat["amt"].cumsum()
    cat_cumsum_amt_sq = g_user_cat["amt"].transform(lambda s: (s ** 2).cumsum())

    past_cat_amt_sum = cat_cumsum_amt - df["amt"]
    past_cat_amt_sq_sum = cat_cumsum_amt_sq - (df["amt"]** 2)
    past_cat_count = df["category_txn_count_past"]
    past_cat_amt_mean = past_cat_amt_sum / past_cat_count.replace(0, np.nan)
    past_cat_amt_var = ((past_cat_amt_sq_sum - (past_cat_amt_sum ** 2 / past_cat_count.replace(0, np.nan)))/(past_cat_count - 1).replace(0, np.nan))
    past_cat_amt_std = np.sqrt(past_cat_amt_var.clip(lower=0))

    df["amount_vs_past_category_mean"] = df["amt"] / past_cat_amt_mean.replace(0, np.nan)
    df["category_amount_zscore"] = (df["amt"] - past_cat_amt_mean)/ past_cat_amt_std.replace(0, np.nan)
    df["amount_vs_past_category_mean"] = df["amount_vs_past_category_mean"].replace([np.inf, -np.inf], np.nan).fillna(1.0)
    df["category_amount_zscore"] = df["category_amount_zscore"].replace([np.inf, -np.inf], np.nan).fillna(0.0)

    df["prev_txn_time"] = g_user[TIME_COL].shift(1)
    df["hours_since_last_txn"] = ((df[TIME_COL] - df["prev_txn_time"]).dt.total_seconds()/ 3600.0)
    df["hours_since_last_txn"] = df["hours_since_last_txn"].fillna(9999).clip(lower=0, upper=9999)
    df = add_recent_card_features(df)
    df["prev_merch_lat"]=g_user["merch_lat"].shift(1)
    df["prev_merch_long"] = g_user["merch_long"].shift(1)

    df["distance_from_prev_merchant_km"] = calc_dist_km(
        df["prev_merch_lat"].fillna(df["merch_lat"]),
        df["prev_merch_long"].fillna(df["merch_long"]),
        df["merch_lat"],
        df["merch_long"])
    safe_hours = df["hours_since_last_txn"].replace(0, np.nan)
    df["travel_speed_kmh"] = df["distance_from_prev_merchant_km"] / safe_hours
    df["travel_speed_kmh"] = (
        df["travel_speed_kmh"].replace([np.inf, -np.inf], np.nan).fillna(0.0).clip(lower=0, upper=1000))
    df["night_far_interaction"] = df["is_night"] * df["merchant_distance_km"]

    feature_cols = ["amt", "amount_log", "night_far_interaction", "travel_speed_kmh", "is_weekend", "total_amt_last_24h", "dayofweek", "customer_age", "city_pop_log" , "amount_vs_past_mean", "past_txn_count", "hour", "merchant_distance_km", "amount_vs_past_category_mean", "category_amount_zscore","is_night", "txn_count_last_1h", "amount_zscore", "category_txn_count_past", "hours_since_last_txn", "unique_merchants_last_24h"]
    print("Rows:", len(df))
    print("Feature count:", len(feature_cols))
    print("Fraud rate:", round(df[TARGET_COL].mean(), 6))
    print("Fraud count:", int(df[TARGET_COL].sum()))
    return df, feature_cols

def split_by_time(df, feature_cols):
    df = df.sort_values(TIME_COL).reset_index(drop=True)
    n = len(df)
    train_end = int(0.60 * n)
    val_end = int(0.80 * n)
    train_df =df.iloc[:train_end].copy()
    val_df = df.iloc[train_end:val_end ].copy()
    test_df = df.iloc[val_end:].copy()

    cv_folds = []
    trainval_df = df.iloc[:val_end].copy()
    m = len(trainval_df)

    cv_folds.extend([(trainval_df.iloc[:int(0.40 * m)].copy(), trainval_df.iloc[int(0.40 * m):int(0.60 * m)].copy()),
        (trainval_df.iloc[:int(0.60 * m)].copy(), trainval_df.iloc[int(0.60 * m):int(0.80 * m)].copy()),
        (trainval_df.iloc[:int(0.80 * m)].copy(), trainval_df.iloc[int(0.80 * m):].copy())])
    print("Train:", train_df.shape)
    print("Val:", val_df.shape)
    print("Test:", test_df.shape)

    print("Fraud counts:")
    print("Train:", int(train_df[TARGET_COL].sum()))
    print("Vasl:", int(val_df[TARGET_COL].sum()))
    print("Test:", int(test_df[TARGET_COL].sum()))

    print("Fraud rates:")
    print("Train:" , round(train_df[TARGET_COL].mean(), 6))
    print("Val:", round(val_df[TARGET_COL].mean(), 6))
    print("Test:", round(test_df[TARGET_COL].mean(), 6))
    return train_df, val_df,test_df, cv_folds

def make_candidate_builder(fit_df, categorical_candidates, threshold_features):
    thresholds = {col: {q: fit_df[col].quantile(q) for q in [0.75, 0.85, 0.90, 0.95]}
                for col in threshold_features}
    if categorical_candidates:#if the list is not empty ,continue, if is not empty skip that part
        train_dummies = pd.get_dummies(fit_df[categorical_candidates].astype(str),prefix=categorical_candidates, dtype="int8")
        dummy_columns = train_dummies.columns.tolist()
    else:
        dummy_columns = []
    return {"thresholds":thresholds,"categorical_cols": categorical_candidates, "dummy_columns": dummy_columns}

def make_candidate_features(df_part, builder, base_features):
    X = df_part[base_features].copy()#we take a dataset chunk and actually builds the model input features from it
    #
    X["amt_sqrt"] = np.sqrt(df_part["amt"].clip(lower=0))
    X["merchant_distance_log"] = np.log1p(df_part["merchant_distance_km"].clip(lower=0))
    X["travel_speed_log"] = np.log1p(df_part["travel_speed_kmh"].clip(lower=0))
    X["total_amt_24h_log"] = np.log1p(df_part["total_amt_last_24h"].clip(lower=0))

    X["abs_amount_zscore"] = df_part["amount_zscore"].abs()
    X["abs_category_amount_zscore"] = df_part["category_amount_zscore"].abs()

    X["hour_sin"] = np.sin(2 * np.pi * df_part["hour"] / 24)
    X["hour_cos"] = np.cos(2 * np.pi * df_part["hour"] / 24)
    X["dayofweek_sin"] = np.sin(2 * np.pi * df_part["dayofweek"] / 7)
    X["dayofweek_cos"] = np.cos(2 * np.pi * df_part["dayofweek"] / 7)
    for col, q_dict in builder["thresholds"].items():
        for q, threshold in q_dict.items():
            q_name = int(q * 100)
            if col == "hours_since_last_txn":
                X[f"{col}_le_q{q_name}"] = (df_part[col]<=threshold).astype("int8")
            else:
                X[f"{col}_ge_q{q_name}"]= (df_part[col]>=threshold).astype("int8")

    if builder["categorical_cols"]:
        dummies = pd.get_dummies(df_part[builder["categorical_cols"]].astype(str), prefix=builder["categorical_cols"], dtype="int8")
        dummies = dummies.reindex(columns=builder["dummy_columns"], fill_value=0)
        X = pd.concat([X.reset_index(drop=True), dummies.reset_index(drop=True)], axis=1)
    return X.replace([np.inf, -np.inf], np.nan).fillna(0)

def pick_features(X_fit, y_fit, corr_threshold= CORR_THRESHOLD):
    X_imp = X_fit.copy().fillna(X_fit.median(numeric_only=True)).fillna(0)#weavoid changing the original datset,fill misssing numeric values with median
    constant_features = [col for col in X_imp.columns if X_imp[col].nunique() <= 1]
    X_const = X_imp.drop(columns=constant_features)

    corr_matrix = X_const.corr(method="pearson").abs()
    upper_triangle = corr_matrix.where(np.triu(np.ones(corr_matrix.shape), k=1).astype(bool))
    correlated_features = [col for col in upper_triangle.columns if any(upper_triangle[col] > corr_threshold)]
    X_corr = X_const.drop(columns=correlated_features)#remove high correlated cols

    if X_corr.shape[1] < FINAL_K:
        raise ValueError(f"Only {X_corr.shape[1]} features remain using Pearson filtering- no top {FINAL_K} selected")
    mi_scores = mutual_info_classif(X_corr, pd.Series(y_fit).astype(int), random_state=RANDOM_STATE)
    mi_scores = pd.Series(mi_scores, index=X_corr.columns, name="information_gain_score").sort_values(ascending=False)
    return {"medians": X_fit.median(numeric_only=True), "mi_scores": mi_scores, "correlated_features": correlated_features,"constant_features": constant_features }

def use_picked_features(X, selector, selected_features):
    X = X.copy().fillna(selector["medians"]).fillna(0)
    drop_cols = [col for col in selector["constant_features"] + selector["correlated_features"] if col in X.columns]
    X = X.drop(columns=drop_cols)
    return X[selected_features].copy()

def select_top_features(mi_scores, k):
    if k=="all":
        return mi_scores.index.tolist(),"all"

    selected_k = min(k, len(mi_scores))
    return mi_scores.head(selected_k).index.tolist(), f"top_{selected_k}"

def check_feature_counts(k, cv_candidate_folds):
    rows = []
    for fold_id, (X_fold_train, y_fold_train, X_fold_val, y_fold_val) in enumerate(cv_candidate_folds, start=1):
        selector = pick_features(X_fold_train, y_fold_train)
        selected_features, label = select_top_features(selector["mi_scores"], k)

        X_fold_train_selected = use_picked_features(X_fold_train, selector, selected_features)
        X_fold_val_selected = use_picked_features(X_fold_val, selector, selected_features)

        model = RandomForestClassifier(n_estimators=100, random_state=RANDOM_STATE, class_weight="balanced", n_jobs=-1)
        model.fit(X_fold_train_selected, y_fold_train)
        val_scores = model.predict_proba(X_fold_val_selected)[:, 1]
        pr_auc = average_precision_score(y_fold_val, val_scores)
        rows.append({"fold": fold_id, "feature_set":label, "n_features": len(selected_features), "pr_auc": pr_auc})
    return rows

def get_class_weight(y):
    y = pd.Series(y)
    y = y.astype(int)
    fraud_rows = y==1
    non_fraud_rows = y==0

    fraud_count = int(fraud_rows.sum())
    non_fraud_count = int(non_fraud_rows.sum())
    if fraud_count==0:
        raise ValueError("No are fraud cases found in y_train")
    class_weight = non_fraud_count/ fraud_count

    return class_weight

def safe_pr_score(y_true, scores):
    y_true = np.asarray(y_true).astype(int)
    scores = np.asarray(scores).astype(float)
    scores = np.nan_to_num(scores, nan=0.0, posinf=1.0, neginf=0.0)
    if len(np.unique(y_true)) < 2:
        return 0.0
    return average_precision_score(y_true, scores)

def check_same_cols(X_train, X_val):
    if list(X_train.columns) != list(X_val.columns):
        raise ValueError("X_train and X_val must have same columns in same order")

def tune_lgbm(X_train, y_train, X_val, y_val, scale=None, n_trials=25, seed=42):
    check_same_cols(X_train, X_val)
    if scale is None:
        scale = get_class_weight(y_train)

    def objective(trial):
        max_depth = trial.suggest_int("max_depth", 4, 10)
        params = {"n_estimators":trial.suggest_int("n_estimators", 200, 800), "reg_alpha": trial.suggest_float("reg_alpha", 1e-8, 10.0 ,log=True), "reg_lambda": trial.suggest_float("reg_lambda", 1e-8, 10.0, log=True), "subsample":trial.suggest_float( "subsample", 0.6, 1.0), "learning_rate": trial.suggest_float("learning_rate",1e-3, 0.1, log=True), "colsample_bytree": trial.suggest_float("colsample_bytree", 0.6, 1.0), "objective": "binary", "min_child_samples": trial.suggest_int("min_child_samples", 10, 80), "num_leaves": trial.suggest_int("num_leaves", 16, min(2 ** max_depth, 256)), "metric": "average_precision", "max_depth": max_depth, "scale_pos_weight": scale, "random_state": seed, "verbose": -1,"n_jobs": -1}
        model = lgb.LGBMClassifier(**params)
        model.fit(X_train, y_train, eval_set=[(X_val,y_val)], eval_metric="average_precision", callbacks=[lgb.early_stopping(30, verbose=False)])
        val_pred = model.predict_proba(X_val)[:, 1]
        return safe_pr_score(y_val, val_pred)

    study = optuna.create_study(direction= "maximize", sampler=optuna.samplers.TPESampler(seed=seed))
    study.optimize(objective, n_trials=n_trials, show_progress_bar=False)

    best_params = {**study.best_params, "scale_pos_weight": scale, "objective":"binary", "metric": "average_precision", "random_state":seed, "n_jobs": -1 , "verbose": -1}
    best_model = lgb.LGBMClassifier(**best_params)
    best_model.fit(X_train, y_train, eval_set=[(X_val, y_val)], eval_metric="average_precision", callbacks=[lgb.early_stopping(30, verbose=False)])
    print("Best LightGBM pr-auc on validation:", round(study.best_value, 6))
    print("scale_pos_weight:", round(scale, 4))
    return study, best_model, best_params

def tune_xgb(X_train, y_train, X_val, y_val, scale=None, n_trials=25, seed=42):
    check_same_cols(X_train, X_val)
    if scale is None:
        scale = get_class_weight(y_train)

    def objective(trial):
        params = {"n_estimators": trial.suggest_int("n_estimators", 200, 800), "subsample": trial.suggest_float("subsample",0.6, 1.0), "learning_rate":trial.suggest_float("learning_rate", 1e-3, 0.1, log=True), "min_child_weight": trial.suggest_int("min_child_weight", 1, 10), "max_depth": trial.suggest_int("max_depth", 3,8) ,"reg_alpha": trial.suggest_float("reg_alpha", 1e-8, 10.0, log=True), "reg_lambda": trial.suggest_float("reg_lambda", 1e-8,10.0, log=True), "gamma": trial.suggest_float("gamma", 1e-8, 5.0, log=True), "objective": "binary:logistic", "colsample_bytree": trial.suggest_float("colsample_bytree",0.60, 1.0), "scale_pos_weight": scale, "random_state": seed, "early_stopping_rounds": 30, "n_jobs": -1, "verbosity": 0, "eval_metric": "aucpr", "tree_method": "hist"}
        model = xgb.XGBClassifier(**params)
        model.fit(X_train, y_train, eval_set=[(X_val, y_val)], verbose=False)
        val_pred = model.predict_proba(X_val)[:, 1]
        return safe_pr_score(y_val, val_pred)

    study = optuna.create_study(direction = "maximize", sampler=optuna.samplers.TPESampler(seed=seed) )
    study.optimize(objective, n_trials=n_trials, show_progress_bar=False)

    best_params ={**study.best_params, "objective": "binary:logistic", "scale_pos_weight": scale, "eval_metric": "aucpr", "random_state": seed, "tree_method": "hist", "n_jobs": -1, "verbosity": 0, "early_stopping_rounds": 30}
    best_model = xgb.XGBClassifier(**best_params)
    best_model.fit(X_train, y_train, eval_set=[(X_val, y_val)], verbose=False)
    print("Best XGboost PR-AUC on validation", round(study.best_value, 6))
    print("scale_pos_weight:", round(scale, 4))
    return study, best_model, best_params

def cost_score(y_true, y_pred, df_subset, fp_cost=3, fn_base=10, amount_weight=0.01):
      # changing these to numpy arrays because sklearn/numpy stuff works better like this
    # also making them ints because labels should just be 0 or 1
    y_true = np.asarray(y_true).astype(int)
    y_pred = np.asarray(y_pred).astype(int)
    if len(y_true) != len(y_pred):
        raise ValueError("y_true and y_pred length mismatch.")
    if len(y_true)!= len(df_subset):
        raise ValueError("df_subset length mismatch.")
    if "amt" not in df_subset.columns:
        raise ValueError("df_subset must contain 'amt'.")
    
    amounts = df_subset["amt"].to_numpy()
    tn, fp, fn,tp = confusion_matrix(y_true,y_pred, labels=[0,1]).ravel()
    false_negative_mask = (y_true == 1) & (y_pred == 0)
    fn_cost_adjusted = (fn_base + amount_weight * amounts[false_negative_mask]).sum()
    total_cost = (fp * fp_cost) + fn_cost_adjusted
    return float(total_cost), int(fp), int(fn), int(tp), int(tn)

def find_threshold(y_true, scores, df_subset, fp_cost=3, fn_base=10, amount_weight=0.01):
    y_true = np.asarray(y_true).astype(int)
    scores = np.asarray(scores).astype(float)
    scores = np.nan_to_num(scores, nan=0.0, posinf=1.0, neginf=0.0)

    unique_scores = np.unique(scores)
    if len(unique_scores) <= 200:
        eps = 1e-9

        min_score = unique_scores.min()
        max_score = unique_scores.max()
        score_list = unique_scores.tolist()
        score_list.append( min_score- eps)
        score_list.append(max_score + eps)
        score_set = set(score_list)
        candidate_thresholds = sorted(score_set)
    else:
        candidate_thresholds = np.linspace(0.01, 0.99, 99)

    rows = []
    for threshold in candidate_thresholds:# if score is bigger than threshold, predict fraud
        # otherwise predict not fraud
        y_pred = (scores >= threshold).astype(int)
        cost, fp, fn, tp, tn = cost_score(y_true, y_pred, df_subset, fp_cost=fp_cost, fn_base=fn_base, amount_weight=amount_weight)
        rows.append({"threshold": float(threshold), "cost": float(cost), "fp": int(fp), "tp": int(tp), "fn": int(fn), "tn": int(tn),"f1": f1_score(y_true, y_pred, zero_division=0), "precision": precision_score(y_true, y_pred, zero_division=0), "recall": recall_score(y_true, y_pred, zero_division=0)})
    results = pd.DataFrame(rows)
    best_row = results.loc[results["cost"].idxmin()]
    return float(best_row["threshold"]), results


def clean_labels(y_true, scores):
    # make labels into normal 0/1 integers
    y_true = np.asarray(y_true).astype(int)
    scores = np.asarray(scores).astype(float)
    scores = np.nan_to_num(scores, nan=0.0, posinf=1.0, neginf=0.0)
    return y_true, scores

def get_auc_safe(y_true, scores):
    y_true, scores = clean_labels(y_true, scores)
    if len(np.unique(y_true)) < 2 or len(np.unique(scores))<= 1:
        return 0.5
    # normal case just use auc
    return roc_auc_score(y_true, scores)


def get_pr_auc_safe(y_true, scores):
    y_true, scores = clean_labels(y_true, scores)
    unique_values = np.unique(y_true)
    # average_precision_score needs both 0 and 1 labels
    if len(unique_values) < 2:
        return 0.0

    result = average_precision_score(y_true, scores)

    return result

def top_k_check(y_true, scores, k_values=None):
    # if no k vals from user just use these defaults
    if k_values is None:
        k_values = [500,1000, 2000]
    ranking_df = pd.DataFrame({"y": np.asarray(y_true).astype(int), "score": np.nan_to_num(np.asarray(scores).astype(float), nan=0.0, posinf=1.0, neginf= 0.0)})
    ranking_df = ranking_df.sort_values("score", ascending=False)
    # this is for entire dt
    total_fraud = ranking_df["y"].sum()
    # keep P and R's
    results = {}
    n = len(ranking_df)
    for k in k_values:
        actual_k = min(k, n)
        top_k = ranking_df.head(actual_k)
        precision_k = top_k["y"].mean() if actual_k > 0 else 0
        fraud_found_in_top_k = top_k["y"].sum()
        if total_fraud > 0:
            recall_k = fraud_found_in_top_k/total_fraud
        else:# when no fraud in the data recall does not really apply
            recall_k = 0
        results[f"P@{k}"] = round(float(precision_k), 4)
        results[f"R@{k}"] = round(float(recall_k), 4)
    return results

def get_model_scores(model, X):
    if hasattr(model, "predict_proba"):
        scores = model.predict_proba(X)[:,1]
    elif hasattr(model, "decision_function"):
        raw_scores = model.decision_function(X)
        min_score = raw_scores.min()
        max_score = raw_scores.max()
        if max_score == min_score:
            scores = np.zeros_like(raw_scores, dtype=float)
        else:
            scores = (raw_scores- min_score)/(max_score - min_score)
    else:
        raise ValueError("Model must have predict_proba() or decision_function().")
    return np.nan_to_num(scores, nan=0.0, posinf=1.0, neginf=0.0)

def check_model(model, X_val, y_val, val_df_for_cost, X_test, y_test, test_df_for_cost, model_name, fp_cost=3, fn_base=10, amount_weight=0.01, k_values=None):
    val_scores = get_model_scores(model, X_val)
    test_scores = get_model_scores(model, X_test)
    # print("val shape:", val_scores.shape)
    # print("test shape:", test_scores.shape)
    best_thd, thd_df = find_threshold(y_val, val_scores, val_df_for_cost, fp_cost=fp_cost, fn_base=fn_base, amount_weight=amount_weight)
    test_pred = (test_scores >= best_thd).astype(int)
    test_cost, fp, fn, tp, tn = cost_score(y_test, test_pred, test_df_for_cost, fp_cost=fp_cost, fn_base=fn_base, amount_weight=amount_weight)
    topk_metrics = top_k_check(y_test, test_scores, k_values=k_values)
    result = {"dataset": "sparkov", "threshold": round(best_thd,6), "model": model_name, "F1": round(f1_score(y_test, test_pred, zero_division=0), 4), "PR-AUC": round(get_pr_auc_safe(y_test, test_scores), 4) , "ROC-AUC": round(get_auc_safe(y_test, test_scores), 4), "Precision": round(precision_score(y_test, test_pred, zero_division=0), 4), "Recall": round(recall_score(y_test, test_pred, zero_division=0), 4), "Business_Cost": round(float(test_cost), 6), "FP":int(fp), "TP": int(tp), "FN": int(fn), "TN": int(tn)}
    result.update(topk_metrics)
    return result, thd_df

def join_rules_to_features(X_train_base, X_val_base, X_test_base, R_train, R_val, R_test, selected_rules):
    # if not selected_rules: needs to be checked earlier
    #     raise ValueError("Needs minimum of one selected rule to build the hybrid features.")
    missing_rules = [rule for rule in selected_rules if rule not in R_train.columns or rule not in R_val.columns or rule not in R_test.columns]
    if missing_rules:
        print(len(missing_rules))
        raise ValueError(f"Missing selected rule columns in rule matrices: {missing_rules}")

    rule_col_map = {rule: f"milp_rule__{rule}" for rule in selected_rules}
    R_train_selected = R_train[selected_rules].rename(columns=rule_col_map).reset_index(drop=True)
    R_val_selected = R_val[selected_rules].rename(columns=rule_col_map).reset_index(drop=True)
    R_test_selected = R_test[selected_rules].rename(columns=rule_col_map).reset_index(drop=True)

    X_train_hybrid = pd.concat([X_train_base.reset_index(drop=True), R_train_selected], axis=1)
    X_val_hybrid = pd.concat([X_val_base.reset_index(drop=True), R_val_selected], axis=1)
    X_test_hybrid = pd.concat([X_test_base.reset_index(drop=True), R_test_selected], axis=1)
    return X_train_hybrid, X_val_hybrid, X_test_hybrid

def make_rule_list(train_df):
    rule_data = []
    def add_rule(feature, threshold, operator, rule):
        rule_data.append({"feature": feature, "threshold": threshold, "operator": operator, "rule": rule})

    add_rule("amt", train_df["amt"].quantile(0.95), ">=", "amt_ge_q95")
    add_rule("amt", train_df["amt"].quantile(0.99), ">=","amt_ge_q99")
    add_rule("merchant_distance_km", train_df["merchant_distance_km"].quantile(0.95), ">=", "distance_ge_q95")
    add_rule("merchant_distance_km", train_df["merchant_distance_km"].quantile(0.99), ">=", "distance_ge_q99")
    add_rule("is_night", 1, ">=", "night_transaction")
    add_rule("hour",22, ">=", "late_hour_transaction")
    add_rule("hour", 6, "<=", "early_morning_transaction")
    add_rule("amount_zscore", train_df["amount_zscore"].quantile(0.95), ">=", "high_amount_zscore")
    add_rule("amount_vs_past_mean", train_df["amount_vs_past_mean"].quantile(0.95), ">=", "high_amount_vs_past_mean")
    add_rule("category_amount_zscore", train_df["category_amount_zscore"].quantile(0.95), ">=", "high_category_zscore")
    add_rule("amount_vs_past_category_mean", train_df[ "amount_vs_past_category_mean"].quantile(0.95), ">=", "high_category_ratio")
    add_rule("txn_count_last_1h", train_df["txn_count_last_1h"].quantile(0.95), ">=", "high_txn_count_1h")
    add_rule("total_amt_last_24h", train_df["total_amt_last_24h"].quantile(0.95), ">=", "high_total_amt_24h")
    add_rule("unique_merchants_last_24h", train_df["unique_merchants_last_24h"].quantile(0.95), ">=", "many_unique_merchants_24h")
    add_rule("travel_speed_kmh", train_df["travel_speed_kmh"].quantile(0.99), ">=", "high_travel_speed")
    add_rule("hours_since_last_txn", train_df["hours_since_last_txn"].quantile(0.15), "<=", "short_time_gap")
    return pd.DataFrame(rule_data)

def apply_rules(df_subset, rule_catalog):
    R = pd.DataFrame(index=df_subset.index)#same index as the data so rows line up
    for _,row in rule_catalog.iterrows():
        feature = row["feature"]
        threshold = row["threshold"]
        rule_name = row["rule"]
        operator = row["operator"]
        if feature not in df_subset.columns:
            raise ValueError(f"Feature '{feature}' not found in dataframe.")
        if operator ==">=":
            R[rule_name] = (df_subset[feature] >= threshold).astype("int8")
        elif operator == "<=":# same idea but for feature <= threshold
            R[rule_name] = (df_subset[feature] <=threshold).astype("int8")
        else:
            raise ValueError(f"Unsupported operator: {operator}")
    return R

def make_combo_thresholds(train_df):
    return {"amt_q85": train_df["amt"].quantile(0.85), "amt_q90": train_df["amt"].quantile(0.90), "amount_vs_past_mean_q85":train_df["amount_vs_past_mean"].quantile(0.85), "distance_q90":train_df["merchant_distance_km"].quantile(0.90), "txn_1h_q85": train_df["txn_count_last_1h"].quantile(0.85), "amount_zscore_q85": train_df["amount_zscore"].quantile(0.85), "distance_q85": train_df["merchant_distance_km"].quantile(0.85), "short_gap_q15": train_df["hours_since_last_txn"].quantile(0.15), "unique_merchants_24h_q85": train_df["unique_merchants_last_24h"].quantile(0.85), "category_amount_zscore_q85": train_df["category_amount_zscore"].quantile(0.85), "amount_vs_past_category_mean_q85": train_df["amount_vs_past_category_mean"].quantile(0.85), "travel_speed_q90": train_df["travel_speed_kmh"].quantile(0.90), "total_amt_24h_q85": train_df["total_amt_last_24h"].quantile(0.85)}

def add_combo_rules(R, df_subset, thresholds):
    R = R.copy()
    R["night_and_high_amt"] = ((df_subset["is_night"] == 1) & (df_subset["amt"] >= thresholds["amt_q85"])).astype("int8")
    R["night_and_extreme_amt"] = ((df_subset["is_night"] == 1) & (df_subset["amt"] >= thresholds["amt_q90"] )).astype("int8")
    R["night_and_high_distance"] = ((df_subset["is_night"] == 1) & (df_subset["merchant_distance_km"] >= thresholds["distance_q85"])) .astype("int8")
    R["night_and_extreme_distance"] = ((df_subset["is_night"] == 1) & (df_subset["merchant_distance_km"] >= thresholds["distance_q90"])) .astype("int8")
    R["night_and_high_amount_zscore"] = ((df_subset["is_night"] == 1) & (df_subset["amount_zscore"] >=thresholds["amount_zscore_q85"])) .astype("int8")
    R["night_and_high_amount_ratio"] = ((df_subset["is_night"] == 1) & (df_subset["amount_vs_past_mean"] >= thresholds["amount_vs_past_mean_q85"])) .astype("int8")
    R["high_amt_and_high_ratio"] = ((df_subset["amt"] >= thresholds["amt_q85"]) & (df_subset["amount_vs_past_mean"] >= thresholds["amount_vs_past_mean_q85"])) .astype("int8")
    R["high_amt_and_high_zscore"] = ((df_subset["amt"] >= thresholds["amt_q85"]) & (df_subset["amount_zscore"]>= thresholds["amount_zscore_q85"])) .astype("int8")
    R["high_distance_and_high_ratio"] = ((df_subset["merchant_distance_km"] >= thresholds["distance_q85"]) & (df_subset["amount_vs_past_mean"] >= thresholds["amount_vs_past_mean_q85"])) .astype("int8")
    R["night_and_high_category_zscore"] = ((df_subset["is_night"] == 1) & (df_subset["category_amount_zscore"] >=thresholds["category_amount_zscore_q85"])).astype("int8")
    R["high_category_ratio_and_far"] = ((df_subset["amount_vs_past_category_mean"] >= thresholds["amount_vs_past_category_mean_q85"])& (df_subset["merchant_distance_km"]>= thresholds["distance_q85" ])) .astype("int8")
    R["velocity_and_high_amt"] = ((df_subset["txn_count_last_1h"] >= thresholds["txn_1h_q85"]) & (df_subset["amt"] >= thresholds["amt_q85"])) .astype("int8")
    R["velocity_and_high_24h_amount"] = ((df_subset["txn_count_last_1h"] >= thresholds["txn_1h_q85"]) & (df_subset["total_amt_last_24h"] >= thresholds["total_amt_24h_q85"])) .astype("int8")
    R["velocity_and_many_merchants"] =(( df_subset["txn_count_last_1h"] >= thresholds["txn_1h_q85"]) & (df_subset["unique_merchants_last_24h"] >= thresholds["unique_merchants_24h_q85"])) .astype("int8")
    R["high_travel_speed_and_short_gap"] = ((df_subset["travel_speed_kmh"] >= thresholds["travel_speed_q90"]) & (df_subset["hours_since_last_txn"] <= thresholds["short_gap_q15"])) .astype("int8")
    R["high_travel_speed_and_high_amt"] = ( (df_subset["travel_speed_kmh"] >= thresholds["travel_speed_q90"]) & (df_subset["amt"] >= thresholds["amt_q85"])) .astype("int8")
    return R

def sample_milp_data(X_rules, y, df_cost, neg_to_pos_ratio=8, max_negatives=None, random_state=42, verbose=True):
    X_rules = X_rules.reset_index(drop=True).copy()
    y = pd.Series(y).reset_index(drop=True).astype(int)
    df_cost = df_cost.reset_index(drop=True).copy()
    if len(X_rules) != len(y) or len(df_cost) != len(y):
        raise ValueError("Sampling inputs must have matching lengths.")
    if "amt" not in df_cost.columns:
        raise ValueError("df_cost must contain 'amt'.")

    pos_idx = np.where(y.values == 1)[0]
    neg_idx = np.where(y.values == 0)[0]
    # print("pos/neg before sampling:", len(pos_idx), len(neg_idx))
    if len(pos_idx) == 0 or len(neg_idx) == 0:
        raise ValueError("Need both positive and negative samples for MILP.")

    rng = np.random.default_rng(random_state)
    n_neg = min(len(neg_idx), len(pos_idx) * neg_to_pos_ratio)
    print("negative rows to sample:", n_neg)
    if max_negatives is not None:
        n_neg = min(n_neg, max_negatives)
    neg_sample = rng.choice(neg_idx, size=n_neg, replace=False)
    keep_idx = np.sort(np.concatenate([pos_idx, neg_sample]))
    # print("total rows kept:", len(keep_idx))
    X_sample = X_rules.iloc[keep_idx].reset_index(drop=True)
    y_sample = y.iloc[keep_idx].reset_index(drop=True)
    df_sample = df_cost.iloc[keep_idx].reset_index(drop=True)
# if verbose:
    #     print("Sampled rows:", len(y_sample))
    #     print("Fraud count:", int(y_sample.sum()))
    #     print("Non-fraud count:", int((y_sample == 0).sum()))
    #     print("Fraud rate:", round(y_sample.mean(), 6))
    return X_sample, y_sample, df_sample

class MILPRuleClassifier:
    def __init__(self, fp_cost=3, fn_base=10, amount_weight=0.01, max_rules=5, lambda_rules=0.1, min_recall=0.0, time_limit=120, solver_msg=False):
            self.fn_base = fn_base
            self.fp_cost = fp_cost
            self.max_rules = max_rules
            self.selected_rules_ = []
            self.status_ = None
            self.amount_weight = amount_weight
            self.min_recall = min_recall
            self.time_limit = time_limit
            self.objective_value_ = None
            self.solver_msg = solver_msg
            self.rule_names_ = None
            self.lambda_rules = lambda_rules

    def fit(self, X_rules, y, df_cost):
        print("Starting MILP fit...")
        X_rules = X_rules.reset_index(drop=True).astype(int)
        y = pd.Series(y).reset_index(drop=True).astype(int)
        df_cost = df_cost.reset_index(drop=True).copy()
        print("X_rules shape:", X_rules.shape)
        print("y length:", len(y))
        print("df_cost shape:", df_cost.shape)
        
        if len(X_rules) != len(y) or len(df_cost) != len(y):
            raise ValueError("MILP fit inputs must have matching lengths.")
        if "amt" not in df_cost.columns:
            raise ValueError("df_cost must contain 'amt'.")

        rule_names = X_rules.columns.tolist()
        self.rule_names_ = rule_names
        A = X_rules.to_numpy(dtype=int)
        n_samples, n_rules = A.shape
        if n_rules == 0:
            raise ValueError("No candidate rules.")

        fn_costs = self.fn_base + self.amount_weight * df_cost["amt"].to_numpy()
        # print("fn cost min:", fn_costs.min())
        # print("fb cost max:", fn_costs.max())
        print("fn cost mean:", fn_costs.mean())
        
        y_values = y.values
        positive_mask = y_values == 1
        negative_mask =y_values == 0
        pos_idx = np.where(positive_mask)[0]
        neg_idx = np.where(negative_mask)[0]
        if len(pos_idx) == 0 or len(neg_idx) == 0:
            raise ValueError("Need both fraud and non-fraud samples for MILP.")

        prob = LpProblem("FraudRuleSelection", LpMinimize)
        z = [LpVariable(f"z_{j}", cat="Binary") for j in range(n_rules)]
        # print("z done")
        p = [LpVariable(f"p_{i}",cat="Binary") for i in range(n_samples)]
        fp = [LpVariable(f"fp_{k}", cat="Binary") for k in range(len(neg_idx))]
        fn = [LpVariable(f"fn_{k}", cat="Binary") for k in range(len(pos_idx))]
        # print("hit z")

        prob += (lpSum(self.fp_cost * fp[k] for k in range(len(neg_idx))) + lpSum(fn_costs[pos_idx[k]] * fn[k] for k in range(len(pos_idx))) + self.lambda_rules * lpSum(z))
        prob += lpSum(z) >= 1
        prob += lpSum(z) <= self.max_rules
        # print(",in recall:", self.min_recall)
        for i in range(n_samples):
            active_rules = np.where(A[i] == 1) [0].tolist()
            if len(active_rules) == 0:
                prob += p[i] == 0
            else:
                prob += p[i] <= lpSum(z[j] for j in active_rules)
                for j in active_rules:
                    prob += p[i] >= z[j]

        for k, i in enumerate(neg_idx):
            prob += fp[k] >= p[i]
        for k,i in enumerate(pos_idx):
            prob += fn[k] >= 1 - p[i]

        if self.min_recall is not None:
            if self.min_recall > 0:
                number_of_positive_cases = len(pos_idx)
                min_true_positives =int(np.ceil(self.min_recall * number_of_positive_cases))
                true_positive_count = lpSum(p[i]for i in pos_idx)
                prob += true_positive_count >= min_true_positives

        solver = PULP_CBC_CMD(msg=self.solver_msg,  timeLimit=self.time_limit)
        status_code = prob.solve(solver)
        self.status_ = LpStatus[status_code]
        self.objective_value_= value(prob.objective)
        self.selected_rules_ = [rule_names[j] for j in range(n_rules) if value(z[j]) is not None and value(z[j]) > 0.5]
        # print("Selected rule count:", len(self.selected_rules_))
        # print("Selected rules:", self.selected_rules_)
        return self

    def decision_function(self, X_rules):
        if not self.selected_rules_:
            return np.zeros(len(X_rules), dtype=float)
        # missing_rules=[rule for rule in self.selected_rules_ if rule not in X_rules.columns]
        # if missing_rules:
            # print("fail-----------------------------------")
        return X_rules[self.selected_rules_].sum(axis=1).astype(float).to_numpy()

    def predict_proba(self, X_rules):
        score = self.decision_function(X_rules)
        n_rules = len(self.selected_rules_)
        if n_rules == 0:
            proba = np.zeros(len(score), dtype=float)
        else:
            proba = np.clip(score/n_rules,0, 1)
        return np.column_stack([1 - proba, proba])

    def predict(self, X_rules):
        return (self.decision_function(X_rules) >= 1).astype(int)

    def explain(self):
        print("MILP status:", self.status_)
        print("Objective value:", self.objective_value_)
        # print("Seected rule count:", len(self.selected_rules_))
        for rule in self.selected_rules_:
            print("-", rule)

def check_milp_val(model, R_val, y_val, val_df, model_name, fp_cost=3, fn_base=10, amount_weight=0.01):
    val_scores = get_model_scores(model, R_val)
    best_threshold, thd_df = find_threshold(y_val, val_scores, val_df, fp_cost=fp_cost, fn_base=fn_base, amount_weight=amount_weight)
    val_pred = (val_scores >= best_threshold).astype(int)
    val_cost, fp, fn, tp, tn = cost_score(y_val, val_pred, val_df, fp_cost=fp_cost, fn_base=fn_base, amount_weight=amount_weight)
    result = {"dataset": "sparkov", "model": model_name, "validation_threshold": round(best_threshold, 6), "Val_ROC_AUC": round(get_auc_safe(y_val, val_scores), 4), "Val_PR_AUC": round(get_pr_auc_safe(y_val, val_scores), 4), "Val_F1": round(f1_score(y_val, val_pred, zero_division=0), 4), "Val_Recall": round(recall_score(y_val, val_pred, zero_division=0), 4), "Val_Precision": round(precision_score(y_val, val_pred, zero_division=0), 4), "Val_Business_Cost": round(float(val_cost), 6), "Val_TN": int(tn), "Val_TP": int(tp), "Val_FP": int(fp), "Val_FN": int(fn)}
    return result,thd_df



def get_inputs():
    parser = argparse.ArgumentParser()
    parser.add_argument("--data-path", default="fraudTrain.csv")
    parser.add_argument("--artifacts-dir", default=str(DEFAULT_ARTIFACTS_DIR))
    return parser.parse_args()

def make_output_folder(path_text):
    artifact_dir = Path(path_text)
    if not artifact_dir.exists():
        artifact_dir.mkdir(parents=True)
    return artifact_dir

def setup_data(data_path):
    # load data, make features, then split by time
    df = load_data(data_path)
    df, feature_cols = make_features(df)
    train_df, val_df, test_df, cv_folds = split_by_time(df, feature_cols)
    return df, feature_cols, train_df, val_df, test_df, cv_folds

def get_candidate_cols(train_df):
    # these text columns get turned into dummy columns
    possible_cat_cols = ["category", "gender", "state"]
    categorical_candidates = []
    for col in possible_cat_cols:
        if col in train_df.columns:
            categorical_candidates.append(col)
    possible_threshold_features =["amt","merchant_distance_km", "amount_vs_past_mean", "amount_zscore", "category_amount_zscore", "txn_count_last_1h","total_amt_last_24h", "unique_merchants_last_24h", "travel_speed_kmh", "hours_since_last_txn"]
    threshold_features = []
    threshold_features = [col for col in possible_threshold_features if col in train_df.columns]
    return categorical_candidates, threshold_features

def make_candidate_data(train_df, val_df, test_df, cv_folds, feature_cols):
    categorical_candidates, threshold_features = get_candidate_cols(train_df)
    candidate_builder = make_candidate_builder(train_df,categorical_candidates, threshold_features)
    X_train = make_candidate_features(train_df, candidate_builder, feature_cols)
    

    X_val = make_candidate_features(val_df, candidate_builder, feature_cols)
    X_test = make_candidate_features(test_df, candidate_builder, feature_cols)

    y_train = train_df[TARGET_COL].astype(int).reset_index(drop=True)
    y_val = val_df[TARGET_COL].astype(int).reset_index(drop=True)
    y_test = test_df[TARGET_COL].astype(int).reset_index(drop=True)
    cv_xy_folds = [ ]
    for fold_train,fold_val in cv_folds:
        fold_builder = make_candidate_builder(fold_train, categorical_candidates, threshold_features)
        X_fold_train = make_candidate_features(fold_train, fold_builder, feature_cols)
        X_fold_val = make_candidate_features(fold_val, fold_builder, feature_cols)
        
        y_fold_train = fold_train[TARGET_COL].astype(int).reset_index(drop=True)
        y_fold_val = fold_val[TARGET_COL].astype(int).reset_index(drop=True)
        cv_xy_folds.append((X_fold_train, y_fold_train, X_fold_val, y_fold_val))

    return {"candidate_builder": candidate_builder, "cv_xy_folds": cv_xy_folds, "X_train": X_train, "X_test": X_test, "y_train": y_train, "X_val": X_val, "y_val": y_val, "y_test":y_test, "categorical_candidates": categorical_candidates}

def try_feature_counts(cv_xy_folds):
    # try a few feature counts and save the CV results
    cv_feature_results = []
   
    for k in K_VALUES:
        cv_feature_results.extend(check_feature_counts(k, cv_xy_folds))
    cv_feature_results_df = pd.DataFrame(cv_feature_results)
    cv_summary_df = cv_feature_results_df.groupby(["feature_set","n_features"], as_index =False)["pr_auc"].mean().sort_values("pr_auc", ascending=False)
    # print("cv coutn result",cv_summary_df)
    cv_feature_results_df.to_csv("cv_feature_count_results.csv", index=False)
    cv_summary_df.to_csv("cv_feature_count_summary.csv", index=False)

def pick_final_features(candidate_data, feature_cols, artifact_dir):
    X_train = candidate_data["X_train"]
    X_val = candidate_data["X_val"]
    X_test = candidate_data["X_test"]
    y_train = candidate_data["y_train"]
    candidate_builder = candidate_data["candidate_builder"]
    categorical_candidates = candidate_data["categorical_candidates"]
    # print("Original engineered feature count:", len(feature_cols))
    # print("Expanded candidate feature count:", X_train.shape[1])
    # print("Categorical one-hot src cols:", categorical_candidates)
    X_train_candidate = X_train.copy()
    X_val_candidate = X_val.copy()
    X_test_candidate = X_test.copy()

    final_selector = pick_features(X_train_candidate, y_train)
    mi_scores = final_selector["mi_scores"]
    selected_feature_names =  mi_scores.head(FINAL_K).index.tolist()
    X_train_selected = use_picked_features(X_train_candidate, final_selector, selected_feature_names)
    X_val_selected = use_picked_features(X_val_candidate, final_selector, selected_feature_names)
    X_test_selected = use_picked_features(X_test_candidate, final_selector, selected_feature_names)
    selected_features_df = pd.DataFrame({"rank": range(1,len(selected_feature_names)+1), "feature": selected_feature_names, "information_gain_score": mi_scores.loc[selected_feature_names].values})

    print("Final picked feature count:", len(selected_feature_names))
    print("X_train_selected:", X_train_selected.shape)
    print("X_val_selected:", X_val_selected.shape )
    print("X_test_selected:", X_test_selected.shape)
    print(selected_features_df.head(10))
    selected_features_df.to_csv("selected_hybrid_features_top50.csv", index=False)
    save_prep_files(artifact_dir=artifact_dir, candidate_builder=candidate_builder, selector=final_selector, selected_feature_names=selected_feature_names, base_feature_cols=feature_cols)
    print(f"Save preproccessing files in {artifact_dir}")

    return {"X_train_ml": X_train_selected.copy().reset_index(drop=True), "X_val_ml": X_val_selected.copy().reset_index(drop=True), "X_test_ml": X_test_selected.copy().reset_index(drop=True), "selected_feature_names": selected_feature_names}

def make_rule_tables(train_df, val_df, test_df, artifact_dir):
    rule_catalog = make_rule_list(train_df)
    save_json_file( artifact_dir/"rule_catalog.json",rule_catalog.to_dict(orient="records"))
    R_train = apply_rules(train_df, rule_catalog)
    R_val = apply_rules(val_df, rule_catalog)
    R_test = apply_rules(test_df, rule_catalog)
    combined_thresholds=make_combo_thresholds(train_df)
    R_train = add_combo_rules (R_train, train_df, combined_thresholds)
    R_val = add_combo_rules(R_val,val_df, combined_thresholds)
    R_test = add_combo_rules(R_test, test_df, combined_thresholds)
    R_val = R_val.reindex(columns=R_train.columns, fill_value=0)
    R_test = R_test.reindex(columns=R_train.columns, fill_value=0)

    print("Matrices rule")
    print("R_train:", R_train.shape)
    print("R_val:", R_val.shape)
    print("R_test:", R_test.shape)
    return rule_catalog,  R_train, R_val, R_test

def get_milp_settings():
    # simple grid of rule settings
    milp_grid = ParameterGrid([{"max_rules": [3], "lambda_rules": [0.10], "min_recall": [0.0]}, {"max_rules": [5], "lambda_rules":[0.10] ,"min_recall": [0.0]}, {"max_rules": [8] , "lambda_rules": [0.15], "min_recall": [0.0]}, {"max_rules": [10], "lambda_rules" : [0.20], "min_recall": [0.0]}])
    return list(milp_grid)

def train_milp(train_df, val_df, test_df, y_train, y_val,y_test, artifact_dir):
    milp_model = None
    milp_selected_rules = []
    final_milp_result = None
    R_test = None
    R_train = None
    R_val = None
    try:
        rule_catalog, R_train, R_val,R_test = make_rule_tables(train_df, val_df, test_df, artifact_dir)
        R_train_sub, y_train_sub, df_train_sub = sample_milp_data(R_train, y_train, train_df, neg_to_pos_ratio=3, max_negatives=3000,random_state=42)
        milp_candidates = []
        for params in get_milp_settings():
            model_name = f"MILP_Rules_m{params['max_rules']}_lambda{params['lambda_rules']}_recall{params['min_recall']}"
            print("Ongoing training:", model_name)

            model= MILPRuleClassifier(fp_cost=3, fn_base=10, amount_weight=0.01, max_rules=params["max_rules"], lambda_rules=params["lambda_rules"], min_recall= params["min_recall"], time_limit=120, solver_msg=False)
            model.fit(R_train_sub, y_train_sub, df_train_sub)
            val_result, val_threshold_df = check_milp_val(model=model, R_val=R_val, y_val=y_val, val_df=val_df, model_name=model_name)
            val_result["selected_rules"] = model.selected_rules_
            val_result["num_selected_rules"] = len(model.selected_rules_)
            val_result["status"] = model.status_
            candidate = {"result":val_result, "model" : model, "threshold_df":val_threshold_df, "params": params}

            milp_candidates.append(candidate)

        milp_val_results_df = pd.DataFrame([x["result"] for x in milp_candidates])
        print(milp_val_results_df.sort_values ("Val_Business_Cost"))

        best_val_idx = milp_val_results_df["Val_Business_Cost"].idxmin()
        best_candidate = milp_candidates[best_val_idx]
        milp_model = best_candidate["model"]
        milp_selected_rules = milp_model.selected_rules_

        pd.DataFrame({"selected_rule": milp_selected_rules}).to_csv("selected_milp_rules.csv", index=False)
        print("MILP selected using validation only")
        print("Best status:", milp_model.status_)
        print("Selected rules:", milp_selected_rules)

        final_milp_result, final_milp_threshold_df = check_model(model=milp_model, X_val=R_val, y_val=y_val, val_df_for_cost=val_df, X_test=R_test, y_test=y_test, test_df_for_cost=test_df, model_name="MILP_Rules_Final")
        final_milp_result["selected_rules"] = milp_model.selected_rules_
        final_milp_result["num_selected_rules"] = len(milp_model.selected_rules_)
        final_milp_result["status"] = milp_model.status_

        pd.DataFrame([final_milp_result]).to_csv("final_milp_result.csv", index=False)
        final_milp_threshold_df.to_csv("final_milp_thresholds.csv", index=False)

        selected_rule_rows = rule_catalog[rule_catalog["rule"].isin(milp_model.selected_rules_)]
        save_json_file(artifact_dir/"milp_selected_rules.json" , {"selected_rules": milp_model.selected_rules_, "threshold": final_milp_result["threshold"], "status": milp_model.status_, "rules": selected_rule_rows.to_dict(orient="records")})
        save_pickle_file(artifact_dir / "milp_rule_model.pkl", milp_model)
    except Exception as exc:
        print("Skipping MILP/rule evaluation due to error:", exc)

    return {"model": milp_model, "selected_rules": milp_selected_rules, "R_train": R_train, "R_val": R_val, "R_test": R_test, "final_result": final_milp_result}


def train_plain_models(X_train_ml, X_val_ml, X_test_ml, y_train, y_val, y_test, val_df_cost, test_df_cost, scale_ml, artifact_dir):
    lgb_raw_study, lgb_raw_model, lgb_raw_params = tune_lgbm(X_train=X_train_ml, y_train=y_train, X_val=X_val_ml, y_val=y_val, scale=scale_ml, n_trials=25, seed=42)
    lgb_raw_result, lgb_raw_thresholds = check_model(model=lgb_raw_model, X_val=X_val_ml, y_val=y_val, val_df_for_cost=val_df_cost, X_test=X_test_ml, y_test=y_test, test_df_for_cost=test_df_cost , model_name="Raw_LightGBM_SelectedFeatures_Optuna")
    xgb_raw_study, xgb_raw_model, xgb_raw_params = tune_xgb(X_train=X_train_ml, y_train=y_train, X_val=X_val_ml, y_val=y_val, scale=scale_ml, n_trials=25, seed=42)
    xgb_raw_result, xgb_raw_thresholds = check_model(model=xgb_raw_model, X_val=X_val_ml, y_val=y_val, val_df_for_cost=val_df_cost, X_test=X_test_ml, y_test=y_test, test_df_for_cost=test_df_cost, model_name="Raw_XGBoost_SelectedFeatures_Optuna")

    raw_model_results_df = pd.DataFrame([lgb_raw_result, xgb_raw_result])
    raw_model_results_df.to_csv("raw_ml_selected_features_results.csv", index=False)
    pd.DataFrame([lgb_raw_params]).to_csv("raw_lightgbm_selected_features_best_params.csv", index=False)
    pd.DataFrame([xgb_raw_params]).to_csv("raw_xgboost_selected_features_best_params.csv", index=False)

    save_model_file(lgb_raw_model,artifact_dir/"raw_lightgbm_selected_features_optuna.txt" )
    save_model_file(xgb_raw_model, artifact_dir /"raw_xgboost_selected_features_optuna.json")
    return {"lgb_result":lgb_raw_result,"xgb_result": xgb_raw_result, "lgb_params": lgb_raw_params, "xgb_params": xgb_raw_params}

def train_hybrid_if_possible(X_train_ml, X_val_ml, X_test_ml, y_train, y_val, y_test, val_df_cost,test_df_cost, scale_ml, milp_info, artifact_dir):
    milp_selected_rules = milp_info["selected_rules"]
    R_train = milp_info["R_train"]
    R_val  = milp_info["R_val"]
    R_test = milp_info["R_test"]
    hybrid_info = {"lgb_result": None,"xgb_result": None, "trained": False}
    if not milp_selected_rules or R_train is None or R_val is None or R_test is None:
        print("Skip hybrid ML model training because MILP did not select any rules or MILP failed....")
        return hybrid_info

    X_train_hybrid, X_val_hybrid, X_test_hybrid= join_rules_to_features(X_train_ml, X_val_ml, X_test_ml, R_train, R_val, R_test, milp_selected_rules)

    print("X_train_hybrid:", X_train_hybrid.shape)
    print("X_val_hybrid:", X_val_hybrid.shape)
    print("X_test_hybrid:", X_test_hybrid.shape)

    lgb_hybrid_study, lgb_hybrid_model, lgb_hybrid_params = tune_lgbm(X_train=X_train_hybrid, y_train=y_train, X_val=X_val_hybrid, y_val=y_val, scale=scale_ml, n_trials=25, seed=42)
    lgb_hybrid_result, lgb_hybrid_thresholds = check_model(model=lgb_hybrid_model, X_val=X_val_hybrid, y_val=y_val, val_df_for_cost=val_df_cost, X_test=X_test_hybrid, y_test=y_test,test_df_for_cost=test_df_cost, model_name="Hybrid_LightGBM_SelectedFeaturesPlusMILPRules")
    xgb_hybrid_study, xgb_hybrid_model, xgb_hybrid_params = tune_xgb(X_train=X_train_hybrid, y_train=y_train, X_val=X_val_hybrid, y_val=y_val,scale=scale_ml, n_trials=25, seed=42)
    xgb_hybrid_result, xgb_hybrid_thresholds = check_model(model=xgb_hybrid_model, X_val=X_val_hybrid, y_val=y_val, val_df_for_cost=val_df_cost, X_test=X_test_hybrid, y_test=y_test, test_df_for_cost=test_df_cost, model_name="Hybrid_XGBoost_SelectedFeaturesPlusMILPRules")

    hybrid_model_results_df = pd.DataFrame([lgb_hybrid_result, xgb_hybrid_result])
    hybrid_model_results_df.to_csv("hybrid_ml_milp_rules_results.csv", index=False)
    pd.DataFrame([lgb_hybrid_params]).to_csv("hybrid_lightgbm_selected_rules_best_params.csv", index=False)
    pd.DataFrame([xgb_hybrid_params]).to_csv("hybrid_xgboost_selected_rules_best_params.csv", index=False)

    save_json_file(artifact_dir/"hybrid_selected_features.json", {"selected_features": X_train_hybrid.columns.tolist(), "selected_rules": milp_selected_rules})
    save_model_file(lgb_hybrid_model, artifact_dir/"hybrid_lightgbm_selected_rules.txt")
    save_model_file(xgb_hybrid_model, artifact_dir/"hybrid_xgboost_selected_rules.json")

    return{"lgb_result": lgb_hybrid_result, "xgb_result": xgb_hybrid_result, "trained": True}

def save_manifest(artifact_dir, raw_info, milp_info, hybrid_info):
    milp_model = milp_info["model"]
    milp_result = milp_info["final_result"]
    lgb_hybrid_result = hybrid_info["lgb_result"]
    xgb_hybrid_result = hybrid_info["xgb_result"]
    hybrid_trained = hybrid_info["trained"]
    save_manifest_json(
        artifact_dir,
        {"raw_lightgbm": {
            "threshold": raw_info["lgb_result"]["threshold"],
            "metrics_csv": "raw_ml_selected_features_results.csv",
            "model_file": "raw_lightgbm_selected_features_optuna.txt",
            "params_csv": "raw_lightgbm_selected_features_best_params.csv"},
        "raw_xgboost": {
            "threshold": raw_info["xgb_result"]["threshold"],
            "model_file": "raw_xgboost_selected_features_optuna.json",
            "metrics_csv": "raw_ml_selected_features_results.csv",
            "params_csv": "raw_xgboost_selected_features_best_params.csv"
        },
        "milp": {
            "threshold": milp_result["threshold"] if milp_model is not None else None,
            "metrics_csv": "final_milp_result.csv" if milp_model is not None else None,
            "rules_file": "milp_selected_rules.json" if milp_model is not None else None,
            "backup_model_file": "milp_rule_model.pkl" if milp_model is not None else None
        },
        "hybrid_lightgbm": {
            "threshold": lgb_hybrid_result["threshold"] if hybrid_trained else None,
            "params_csv": "hybrid_lightgbm_selected_rules_best_params.csv" if hybrid_trained else None,
            "model_file": "hybrid_lightgbm_selected_rules.txt" if hybrid_trained else None,
            "metrics_csv": "hybrid_ml_milp_rules_results.csv" if hybrid_trained else None
        },
        "hybrid_xgboost": {
            "threshold": xgb_hybrid_result["threshold"] if hybrid_trained else None,
            "metrics_csv":"hybrid_ml_milp_rules_results.csv" if hybrid_trained else None,
            "model_file": "hybrid_xgboost_selected_rules.json" if hybrid_trained else None,
            "params_csv": "hybrid_xgboost_selected_rules_best_params.csv" if hybrid_trained else None
        },
        },
    )
    print(f"Saved to: {artifact_dir/'model_manifest.json'}")

def main():
    args = get_inputs()
    artifact_dir = make_output_folder(args.artifacts_dir)
    df,feature_cols, train_df, val_df, test_df, cv_folds = setup_data(args.data_path)
    candidate_data = make_candidate_data(train_df, val_df, test_df, cv_folds, feature_cols)
    try_feature_counts(candidate_data["cv_xy_folds"])
    ml_data =pick_final_features(candidate_data, feature_cols, artifact_dir)

    X_train_ml = ml_data["X_train_ml"]
    X_val_ml =ml_data["X_val_ml"]
    X_test_ml = ml_data["X_test_ml"]

    y_train = candidate_data["y_train"]
    y_val = candidate_data["y_val"]
    y_test = candidate_data["y_test"]
    val_df_cost = val_df.reset_index(drop=True)
    test_df_cost = test_df.reset_index(drop=True)
    # print("hit 1")
    scale_ml = get_class_weight(y_train)
    # print("hit 2")
    print("scale_pos_weight:", round(scale_ml, 4))
    milp_info = train_milp(train_df,val_df, test_df, y_train, y_val, y_test, artifact_dir)
    # print("hit 4")
    raw_info = train_plain_models(X_train_ml, X_val_ml,X_test_ml, y_train, y_val, y_test, val_df_cost, test_df_cost,scale_ml, artifact_dir)
    hybrid_info = train_hybrid_if_possible(X_train_ml, X_val_ml, X_test_ml, y_train, y_val, y_test, val_df_cost, test_df_cost, scale_ml, milp_info, artifact_dir)
    print("Savign started..")
    save_manifest(artifact_dir, raw_info, milp_info, hybrid_info)
    print("Pipeline done!")
