
from .xgb_inference import XGB_SCORING_PATH, score_xgboost
from .milp_inference import (evals_milp_screen, score_with_milp, MILP_MODEL_USED, MilpScreenResult)
from fastapi import FastAPI, HTTPException
from .schemas import ScoreResponse, TransactionRequest

app = FastAPI(title="Credit Card Fraud Scoring Service")

PRIMARY_XGB_SYSTEM = "hybrid_primary_xgb_v1"
PRIMARY_BLOCK_MILP_SYSTEM = "hybrid_primary_milp_block_v1"

#---------------------------------------------------------------------------------
def primary_block_response(screen):
    return ScoreResponse(model_used=MILP_MODEL_USED, threshold=screen.threshold, risk_score=screen.risk_score, scoring_version=PRIMARY_BLOCK_MILP_SYSTEM, scoring_path=XGB_SCORING_PATH, decision=screen.decision)

def score_primary_transaction(req):
    try:
        # print("check req: ", req)
        screen = evals_milp_screen(req)
        #  print("screen=", screen)
        if screen.hard_block:
            response = primary_block_response(screen)
            # print(response)
            return primary_block_response(screen)

        response = score_xgboost(req)
        # print("hit..")
        return response.model_copy(update= {"scoring_version": PRIMARY_XGB_SYSTEM})
    except Exception:
        raise HTTPException(status_code=500, detail=f" MainHybridMilpXGBoost system failed")


def run_scorer(scorer, req, label):
    try:
        return scorer(req)
    except Exception:
        raise HTTPException(status_code=503, detail=f"{label} scoring failed")


#endpoints-----------------------------------------------------------------------------
@app.get("/health")
def health():
    return {"status": "ok"}

@app.post("/score-transaction", response_model=ScoreResponse)
def score_transaction(req):
    return score_primary_transaction(req)

@app.post("/score-transaction-fallback", response_model=ScoreResponse)
def score_transaction_fallback(req):
    return run_scorer(score_with_milp, req, "FallbackMILP")
