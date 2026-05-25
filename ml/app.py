import sys
from pathlib import Path

sys_path = Path(__file__).resolve().parents[3]
if str(sys_path) not in sys.path:
    sys.path.insert(0,str(sys_path))
else:
    print("In path")
    pass

try:
    from ml.main import app
except ModuleNotFoundError as exc:  #no cover - supports this flattened checkout
    if exc.name != "ml":
        raise
    from main import app
