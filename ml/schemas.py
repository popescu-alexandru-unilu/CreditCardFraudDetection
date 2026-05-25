from datetime import date, datetime
from pydantic import BaseModel, ConfigDict, field_validator
from typing import Literal

def to_camel(value):
    head, *tail = value.split("_")
    return head +"".join(part.title() for part in tail)

class TransactionRequest(BaseModel):
    model_config = ConfigDict(alias_generator=to_camel, populate_by_name=True, str_strip_whitespace=True)
    merchant: str = ""
    job: str = ""
    city: str = ""
    amount: float
    trans_date_trans_time: datetime
    longitude: float
    zip: str
    category: str
    lat: float
    gender: str
    state: str
    city_pop: int
    # Java serialization issue needs investigated... next iteration!
    #keep defaults
    unix_time: int
    trans_num: str
    merch_long: float
    merch_lat: float
    dob: date = date(1990,1, 1)
    street: str | None = None
    last_name: str |None = None
    first_name: str | None = None
    credit_card_num: str | None = None

    @field_validator("trans_date_trans_time", mode="before")
    @classmethod
    def parse_trans_date_trans_time(cls, value):
        if isinstance(value, (int, float)):
            seconds = value/ 1000 if abs(value) > 10**10 else value
            return datetime.fromtimestamp(seconds)
        return value
    @field_validator("zip", "credit_card_num" , "trans_num", mode="before")
    @classmethod
    def stringify_ids(cls ,value):
        if value is None:
            return value
        return str(value)

    @field_validator("merchant", "city", "job", mode="before")
    @classmethod
    def default_optional_text(cls, value):
        if value is None:
            return ""
        return value
    @field_validator("dob", mode="before")
    @classmethod
    def default_dob(cls, value):
        if value in (None, ""):
            return date(1990,1, 1)
        return value

class ScoreResponse(BaseModel):
    model_config = ConfigDict(protected_namespaces=())
    decision: Literal["APPROVE", "REVIEW", "BLOCK"]
    scoring_path: str
    threshold:float
    risk_score: float
    scoring_version: str
    model_used: str
