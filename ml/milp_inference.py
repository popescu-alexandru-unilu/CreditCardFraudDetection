import json
from pathlib import Path

from .schemas import ScoreResponse


MILP_THRESHOLD = 0.6667 #tbc on second train!
MILP_SCORING_PATH = "MILP_FALLBACK"
MILP_MODEL_USED = "MILP_Rules_Final"
MILP_SCORING_VERSION = "milp_rules_final_v1"
# if the score is close to block, we put it in review
REVIEW_MARGIN = 0.05
# iff json file is missing
DEFAULT_RULES = [{"feature": "amt", "threshold": 196.15, "operator":">=", "rule": "amt_ge_q95"},{"feature": "is_night" ,"threshold": 1.0, "operator":">=", "rule": "night_transaction"}, {"feature": "hour", "threshold":22.0, "operator": ">=", "rule": "late_hour_transaction"}]

# main.py needs hard_block so it knows if it stops before xgboost
class MilpScreenResult:
    def __init__(self, risk_score, decision, threshold, hard_block):
        self.threshold = threshold
        self.risk_score = risk_score
        self.hard_block = hard_block
        self.decision = decision

def load_config():
    # find the rules file in the artifacts folder
    current_file = Path(__file__)
    current_folder= current_file.parent
    artifacts_folder = current_folder/"artifacts"
    file_path = artifacts_folder/"milp_selected_rules.json"

    if not file_path.exists():
        return {"threshold": MILP_THRESHOLD, "rules": DEFAULT_RULES}
    file_text = file_path.read_text(encoding="utf-8")
    data = json.loads(file_text)
    threshold = data.get("threshold", MILP_THRESHOLD)
    threshold = float(threshold)

    rules = data.get("rules")

    # print(rules)
    if not rules:
        rules = DEFAULT_RULES
    return { "threshold": threshold, "rules": rules}
def get_val_dict(req):
    hour = req.trans_date_trans_time.hour
    vals = {"amt": req.amount, "hour": hour,"is_night": int(hour < 6)}#only these values are needed for the simple rules
    return vals



def make_decision(score, threshold, review_margin=REVIEW_MARGIN):
    review_boundary= threshold - review_margin
    if score >= threshold:
        return "BLOCK"
    if score >= review_boundary:
        return "REVIEW"

    return "APPROVE"

def rule_passes(rule, vals):
    feature_name = rule["feature"]
    operator = rule["operator"]
    threshold = float(rule["threshold"])
    value = vals.get(feature_name,0.0)
    if operator == ">=":
        return value >= threshold
    
    if operator == "<=":
        return value<= threshold
# if the operator is weird ...or rule did not pass
    return False

def evals_milp_screen(req):
    config = load_config()
    threshold = config["threshold"]
    rules = config["rules"]
    vals = get_val_dict(req)
    hits = 0
    for rule in rules:
        # print("hit")
        if rule_passes(rule, vals):
            hits = hits + 1
  # example: 2 hits out of 3 rules = 0.6666 score
    score = hits/len(rules)
    decision = make_decision(score, threshold)
    if decision == "BLOCK":
        hard_block = True
    else:
        hard_block = False
    return MilpScreenResult(risk_score=score, decision=decision, threshold=threshold, hard_block=hard_block)

def score_with_milp(req):
    screen = evals_milp_screen(req)
    response = ScoreResponse( risk_score=screen.risk_score, decision=screen.decision, model_used=MILP_MODEL_USED, threshold=screen.threshold,
scoring_path=MILP_SCORING_PATH,scoring_version=MILP_SCORING_VERSION )

    return response