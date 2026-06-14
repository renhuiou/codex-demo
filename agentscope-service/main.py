from __future__ import annotations

from typing import Any

from fastapi import FastAPI

try:
    import agentscope  # type: ignore

    AGENTSCOPE_AVAILABLE = True
    AGENTSCOPE_VERSION = getattr(agentscope, "__version__", "unknown")
except Exception:
    AGENTSCOPE_AVAILABLE = False
    AGENTSCOPE_VERSION = "unavailable"


app = FastAPI(title="AgentScope Recommendation Signal Service")


@app.get("/health")
def health() -> dict[str, Any]:
    return {
        "status": "UP",
        "agentscopeAvailable": AGENTSCOPE_AVAILABLE,
        "agentscopeVersion": AGENTSCOPE_VERSION,
    }


@app.post("/v1/recommendation/signals")
def recommendation_signals(payload: dict[str, Any]) -> dict[str, Any]:
    user_context = payload.get("userContext") or {}
    candidates = payload.get("candidates") or []
    recent_categories = set(user_context.get("recentCategories") or [])

    exploration_boost = 0.08 if len(candidates) > 5 else 0.03
    affinity = "category-affinity" if recent_categories else "cold-start"

    return {
        "affinity": affinity,
        "explorationBoost": exploration_boost,
        "signals": {
            "agentscopeAvailable": AGENTSCOPE_AVAILABLE,
            "candidateCount": len(candidates),
            "recentCategoryCount": len(recent_categories),
        },
    }
