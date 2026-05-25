import pandas as pd
import numpy as np

# load data
df = pd.read_csv("fraudTrain.csv")

if "Unnamed: 0" in df.columns:
    df = df.drop(columns=["Unnamed: 0"])

df["trans_date_trans_time"] = pd.to_datetime(df["trans_date_trans_time"])
df["hour" ] = df["trans_date_trans_time"].dt.hour
df["dayofweek"] = df["trans_date_trans_time"].dt.dayofweek

numeric_cols = df.select_dtypes(include = [np.number]).columns
cat_cols = df.select_dtypes(include = ["object"]).columns

corr_matrix= df[numeric_cols].corr()

corr_with_fraud = corr_matrix["is_fraud"]
corr_with_fraud = corr_with_fraud.sort_values(ascending = False)
with open("detailed_eda_report.md", "w") as f:
    f.write("#Basic EDA\n\n")
    f.write("Things checked: \n\n")
    f.write("I. How big the dataset is.\n")
    f.write("II. How many fraud cases there are.\n")
    f.write("III. How is fraud changing by amount, time, category or state.\n")
    f.write("IV. Which numeric columns have the largest correlation with fraud.\n\n")
    
    f.write("## Dataset overview\n")
    f.write(f"- Rows: **{df.shape[0]:,}**\n")
    f.write(f"- Columns: **{df.shape[1]}**\n")
    f.write(f"- Fraud rate: **{df['is_fraud'].mean():.2%}**\n\n")
    
    f.write("## Basic feature info \n")
    f.write(f"- Number of numeric columns: {len(numeric_cols)}\n")
    f.write(f"- Number of text/category columns: {len(cat_cols) }\n\n")
    f.write("## Amount comparison\n")
    f.write("Comapre transaction amounts for fraud and non-fraud rows.\n\n")
    f.write(f" Average fraud amount: ${df[df['is_fraud'] == 1]['amt'].mean():.2f} \n")
    f.write(f" Average non fraud amount: ${df[df['is_fraud'] == 0]['amt' ].mean():.2f}\n")
    f.write(f"  Median fraud amount: ${df[df['is_fraud'] == 1] ['amt'].median():.2f}\n")
    f.write(f" Median non fraud amount: ${df [df['is_fraud']== 0]['amt'].median():.2f}\n\n")

    f.write("## Fraud by hour\n")
    f.write("Hour slots with the highest fraud rate.\n\n")
    fraud_rate_by_hour = df.groupby("hour")["is_fraud"].mean()
    hourly = fraud_rate_by_hour.sort_values(ascending=False).head(5)
    # hourly = fraud_rate_by_hour_sorted.head( 5)
    for h, rate in hourly.items():
        f.write(f"  Hour {int(h)}: {rate:.2%}\n")
    f.write("\n")

    f.write("## Fraud rates by category\n")
    f.write("Categories with a highest rate of fraud\n\n")
    cat_fraud = df.groupby("category")["is_fraud" ].mean().sort_values(ascending=False).head(5)
    for cat, rate in cat_fraud.items():
        f.write(f"{cat}: {rate:.2%}\n")
    f.write("\n")

    f.write("## Fraud rates by state \n")
    f.write("The states of highest fraud rate in the dataset.\n\n")
    state_fraud = df.groupby("state")["is_fraud"].mean().sort_values(ascending=False).head(5)
    for state, rate in state_fraud.items():
        f.write(f"{state}: {rate:.2%}\n")
    f.write("\n")

    f.write("## Correlation check\n")
    f.write("This checks numeric columns which are mostly related to the fraud column.\n")
    f.write("A higher number means the column goes up more often at fraud = 1.\n\n")

    for feat, corr_val in corr_with_fraud.head(5).items():
        f.write(f"-{feat}: {corr_val:.4f}\n")
    f.write("\n")

    f.write("##  Main points \n")
    f.write("- fraud is rare.\n")
    f.write("- amount seems important to check\n")
    f.write("- category and state also show different fraud rates sometimes.\n")
    f.write("- the time of day too seems relevant due to some hours having more fraud.\n")
    f.write("- most columns probably need feature engineering because simple correlation may not show everything\n\n")

print("EDA saved to detailed_eda_report.md")