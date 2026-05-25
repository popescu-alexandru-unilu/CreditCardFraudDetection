from .schemas import ScoreResponse, TransactionRequest
import json
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import FunctionTransformer
from math import asin, cos, log1p, pi, radians, sin, sqrt
import xgboost as xgb
import pandas as pd
from pathlib import Path

XGB_THRESHOLD = 0.82
XGB_ML_MODEL = "Raw_XGBoost_SelectedFeatures_Optuna"
XGB_MODEL_VERSION = "xgboost_primary_v1"
XGB_SCORING_PATH = "ML_PRIMARY"
REVIEW_MARGIN =0.05
NIGHT_HOURS = {0, 1, 2, 3, 4 , 5}


def ingest_json(file_name):
    this_file =Path(__file__)
    this_folder = this_file.parent
    artifacts_location = this_folder/ "artifacts"
    file_path = artifacts_location / file_name
    file_text = file_path.read_text(encoding="utf-8")
    data = json.loads(file_text)
    return data


asset_cache = None
def load_assets():
    global asset_cache
    if asset_cache is not None:
        return asset_cache
    this_file = Path(__file__)
    this_folder = this_file.parent
    artifacts_location = this_folder/"artifacts"
    model_path = artifacts_location/"raw_xgboost_selected_features_optuna.json"
    model = xgb.XGBClassifier()
    model.load_model(model_path)

    feature_transformer = FunctionTransformer(
         make_feature_frame_for_sklearn,
        validate=False )

    model_pipeline = Pipeline([ ("feature_builder", feature_transformer), ("xgboost_model", model)])

    selector_state = ingest_json("selector_state.json")
    candidate_builder = ingest_json("candidate_builder.json")
    selected_features_file = ingest_json("selected_features.json")

    medians = selector_state["medians"]

    constant_features = selector_state["constant_features"]
    correlated_features = selector_state["correlated_features"]
    drop_cols = constant_features + correlated_features

    selected_cols = selected_features_file["selected_features"]
    assets = {"model":model, "pipeline": model_pipeline, "builder": candidate_builder, "medians": medians, "selected_cols": selected_cols, "drop_cols":drop_cols}
    asset_cache = assets

    return assets


def calc_dist_km(lat1, lon1, lat2, lon2):
     # approximate distances between customer and merchant locations
    lat_diff = lat2 - lat1
    lon_diff = lon2 - lon1
    dlon = radians(lon_diff)
    dlat = radians(lat_diff)

    lat1_radians = radians(lat1)
    lat2_radians = radians(lat2)

    first_part = sin(dlat/2) ** 2
    second_part = cos(lat1_radians) * cos(lat2_radians) * sin(dlon/2) ** 2

    a = first_part + second_part

    earth_radius_km = 6371.0
    fin_dist = earth_radius_km * 2 * asin(sqrt (a))
    return fin_dist




def build_base_features(req):
    assets = load_assets()
    medians = assets["medians"]
    row = dict(medians)
    whenby = req.trans_date_trans_time
    hour = whenby.hour
    dayofweek= whenby.weekday()
    if hour in NIGHT_HOURS:
        is_night = 1
    else:
        is_night = 0

    if dayofweek in {5,6}:
        is_weekend = 1
    else:
        is_weekend = 0
    distance = calc_dist_km(req.lat, req.longitude ,req.merch_lat, req.merch_long)
    age_days = (whenby.date() - req.dob).days
    age_years = age_days/365.25

    if age_years < 0:
        age_years = 0.0
    if age_years > 120:
        age_years = 120.0

    safe_amount = req.amount

    if safe_amount < 0:
        safe_amount = 0.0

    safe_city_pop = req.city_pop

    if safe_city_pop < 0:
        safe_city_pop = 0

    row["amt"] = req.amount
    row["amt_sqrt"] = sqrt(safe_amount)
    row["amount_log"] = log1p(safe_amount)
    row["hour"] = hour
    row["is_night"] = is_night
    row["dayofweek"] = dayofweek
    row["is_weekend"] = is_weekend
    row["customer_age"] = age_years
    row["city_pop_log"] = log1p(safe_city_pop)
    row["merchant_distance_log"] = log1p(max(distance, 0.0))
    row["merchant_distance_km"] = distance
    row["night_far_interaction"] = is_night * distance
    row["category"] = req.category
    row["gender"] = req.gender
    row["state"] = req.state

    travel_speed = row.get("travel_speed_kmh", 0.0)
    travel_speed = float(travel_speed)

    if travel_speed < 0:
        travel_speed = 0.0

    row["travel_speed_log"] = log1p(travel_speed)
    daily_amount_per24h = row.get("total_amt_last_24h", 0.0)
    daily_amount_per24h = float(daily_amount_per24h)

    if daily_amount_per24h < 0:
        daily_amount_per24h = 0.0

    row["total_amt_24h_log"] = log1p(daily_amount_per24h)
    amount_zscore = row.get("amount_zscore", 0.0)
    print("check amount_zscore before fl:", amount_zscore)
    amount_zscore = float(amount_zscore)
    row["abs_amount_zscore"] = abs(amount_zscore)
    category_amount_zscore = row.get("category_amount_zscore", 0.0)
    # print("category_amount_zscore before float:", category_amount_zscore)
    category_amount_zscore = float(category_amount_zscore)
    # print("category_amount_zscore after:", category_amount_zscore)
    row["abs_category_amount_zscore"] = abs(category_amount_zscore)
    row["hour_cos"] = cos(2 * pi * hour/24)
    row["hour_sin"] = sin(2 * pi * hour/24)

    row["dayofweek_sin"]= sin(2 * pi * dayofweek/7)
    row["dayofweek_cos"] = cos(2 * pi * dayofweek/7)
# print("base features:" , row)
    return row

def build_feature_frame(req):
    assets = load_assets()
    row = build_base_features(req)
    frame =pd.DataFrame([row])
    builder = assets["builder"]
    thresholds = builder["thresholds"]

    for feature in thresholds:
        quantiles = thresholds[feature]
        val = frame.at[0, feature]
        val = float(val)

        for q in quantiles:
            threshold = quantiles[q]
            q_as_number = float(q)
            q_as_percent = q_as_number * 100
            suffix = int(q_as_percent)

            if feature == "hours_since_last_txn":
                new_column_name =feature + "_le_q" + str(suffix)
                iff_below_threshold = val<=threshold
                frame[new_column_name] = int(iff_below_threshold)
            else:
                new_column_name = feature + "_ge_q" + str(suffix)
                if val>=threshold:
                    frame[new_column_name]= 1
                else: frame[new_column_name]= 0

    categorical_cols = builder["categorical_cols"]

    categorical_frame= frame[categorical_cols]
    categorical_frame = categorical_frame.astype(str)
    # print(categorical_frame.isna().sum()) no longer the case for xgboost
    dummies = pd.get_dummies(categorical_frame,prefix=categorical_cols, dtype="int8" )
    dummy_columns = builder["dummy_columns"]

    dummies = dummies.reindex(columns=dummy_columns,  fill_value=0)

    base =frame.drop(columns=categorical_cols, errors="ignore")
# ..in case any dummy columns already exist in base
    overlapping_columns = dummies.columns.intersection(base.columns)

    base = base.drop(columns =overlapping_columns, errors="ignore" )
    frame = pd.concat([base, dummies], axis=1)

    drop_cols = assets["drop_cols"]
    frame = frame.drop(columns=drop_cols, errors="ignore")
    selected_cols = assets["selected_cols"]
    #match the exact columns/order the model was trained with.
    frame = frame.reindex( columns=selected_cols, fill_value=0.0)
    frame = frame.replace({None: 0.0}).fillna(0.0)
    # print("feature frame shape:", frame.shape)
    # print("feature columns:", list(frame.columns))
    return frame

def make_feature_frame_for_sklearn(requests):
    frames = []
    for req in requests:
        one_frame = build_feature_frame(req)
        frames.append(one_frame)

    final_frame = pd.concat(frames, axis=0)
    final_frame = final_frame.reset_index(drop=True)
    return final_frame

def make_decision(score, threshold, review_margin=REVIEW_MARGIN):
    review_boundary= threshold - review_margin
    return "BLOCK" if score >= threshold else "REVIEW" if score >=review_boundary else "APPROVE"

def score_xgboost(req):
    assets = load_assets()
    model_pipeline = assets["pipeline"]
    # print("running sklearn pipeline + xgboost prediction")
    probabilities = model_pipeline.predict_proba([req])
    fraud_probability = probabilities[0, 1]

    score = float(fraud_probability)
    decision = make_decision(score, XGB_THRESHOLD)
        # print("xgb score:", score)
    # print("xgb decision:", decision)
    response =ScoreResponse(risk_score=score, decision=decision, model_used=XGB_ML_MODEL, threshold=XGB_THRESHOLD, scoring_path=XGB_SCORING_PATH, scoring_version=XGB_MODEL_VERSION)
    return response