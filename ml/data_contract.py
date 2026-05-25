import pandas as pd
from datetime import datetime

#positive numeric values/coplumns
NON_NEGATIVE_COLUMNS = ["city_pop", "amt"]
REQUIRED_COLUMNS = ["merch_lat","is_fraud", "cc_num", "amt", "long", "lat", "city_pop", "merch_long", "trans_date_trans_time", "category", "dob"]
# these cols don't have missing vals
NO_NULL_COLUMNS = ["cc_num", "category", "merch_long", "trans_date_trans_time", "is_fraud", "amt", "merch_lat", "long", "lat", "dob", "city_pop"]

def validate_data_contract(df: pd.DataFrame, dataset_name="Sparkov", remove_duplicates = True):
    print(f"Validation for {dataset_name}")
    
    # verify if the required columns exist
    print("\nStep1")
    missing_cols = set(REQUIRED_COLUMNS) - set(df.columns)
    # print("missing cols:", missing_cols)
    if missing_cols:
        raise ValueError(f"Missing required columns: {missing_cols}\n"
                        f"Expected: {REQUIRED_COLUMNS}\n"
                        f"Got: {df.columns.tolist()}")
    print(f"All {len(REQUIRED_COLUMNS)} columns exist")
    
    # no missing values check
    print("\nStep2")
    nulls = df[NO_NULL_COLUMNS].isnull().sum()
    null_fields = nulls[nulls>0]
    # print(len(null_fields))
    if len(null_fields) > 0:
        raise ValueError(f"Found null values in fields:\n{null_fields.to_string()}")
    print(f"No missing values in {len(NO_NULL_COLUMNS)} critical fields")
    
    # detect duplicate transaction IDs
    print("\nStep3")
    duplicate_check = df [["cc_num", "trans_date_trans_time"]].duplicated().sum()
    if duplicate_check ==0:
        print("No duplicate transactions found")
    else:
        print(f"Found {duplicate_check} duplicate transactions")

    if remove_duplicates:
        print("Removing duplicates (keeping first occurrence)")
        df = df.drop_duplicates(subset=["cc_num","trans_date_trans_time"],keep="first")
        print(f"  New dataset size: {len(df):,} records")
    else:
        raise ValueError(f"Found {duplicate_check} duplicate transactions (same cc_num + same timestamp)")
    
    # binary fraud label validation
    print("\nStep4")
    unique_labels = df["is_fraud"].unique()
    # print(unique_labels)
    valid_labels = set([0, 1])
    if not set(unique_labels).issubset(valid_labels):
        invalid = set(unique_labels)- valid_labels
        raise ValueError(f"Invalid fraud label values: {invalid}\nExpected: {valid_labels}")
    fraud_counts = df["is_fraud"].value_counts().sort_index()
    fraud_rate = ((df["is_fraud"] == 1).sum() /len(df) * 100 if len(df) > 0 else 0)
    print(f"Valid binary fraud labels")
    print(f"Non-fraud (0): {fraud_counts.get(0, 0):,} ({100-fraud_rate:.2f}%)")
    print(f"Fraud(1): {fraud_counts.get(1, 0):,} ({fraud_rate:.2f}%)")
    
    print("\nStep5")
    for col in NON_NEGATIVE_COLUMNS:
        neg_count = (df[col] < 0).sum()
        if neg_count > 0:
            raise ValueError(f"Column '{col}' has {neg_count} negative values")
    print(f"No negative vals in {len(NON_NEGATIVE_COLUMNS)} numeric fields")
    
    # coordinate ranges
    print("\nStep6")
    lat_invalid = ((df["lat"] < -90) | (df["lat"] > 90)).sum()
    long_invalid = ((df["long"] < -180)| (df["long"] > 180)).sum()
    merch_lat_invalid = ((df["merch_lat"] < -90) | (df["merch_lat"] > 90)).sum()
    merch_long_invalid = ((df["merch_long"] < -180)| (df["merch_long"] > 180)).sum()
    
    if lat_invalid > 0 or long_invalid > 0 or merch_lat_invalid > 0 or merch_long_invalid > 0:
        raise ValueError(f"Invalid coordinate values: lat_invalid={lat_invalid}, long_invalid={long_invalid}, merch_lat_invalid= {merch_lat_invalid}, merch_long_invalid={merch_long_invalid}")
    
    print(f"All coordinates found within valid ranges (lat:[-90, 90] & long:[-180, 180])")
    print("\nStep7")
    # print(df["amt"].mode())
    amt_stats = df["amt"].describe()
    print(f" Min: ${amt_stats['min']:.2f}")
    print(f" Max: ${amt_stats['max']:.2f}")
    print(f" Mean: ${amt_stats['mean']:.2f}")
    print(f" Median:${amt_stats['50%']:.2f}")
    print("\nStep8")
    print(f"  Total records: {len(df):,}")
    print(f" Total columns: {len(df.columns)}")
    print(f"Validation ended: PASSED")
    return df

def load_and_validate(data_path = "./fraudTrain.csv", remove_duplicates=True):
    print(f"Loading dataset from: {data_path}")
    df = pd.read_csv(data_path)
    # delete the index column if present
    if "Unnamed: 0" in df.columns:
        df = df.drop(columns=["Unnamed: 0"])
        # print("hit")
    df = validate_data_contract(df, dataset_name="Sparkov fraudTrain", remove_duplicates=remove_duplicates)
    return df
