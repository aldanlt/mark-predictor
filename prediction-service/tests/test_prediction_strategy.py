"""HT-07 · Selector de estrategias."""
import pytest

from app.predictor.strategies import (
    PrediccionBasica,
    PrediccionPorDificultad,
    PrediccionPorHistorial,
    elegir_estrategia,
)


def test_strategy_selector_returns_basic_strategy():
    assert isinstance(elegir_estrategia("basica"), PrediccionBasica)


def test_strategy_selector_returns_difficulty_strategy():
    assert isinstance(elegir_estrategia("dificultad"), PrediccionPorDificultad)


def test_strategy_selector_returns_historical_strategy():
    assert isinstance(elegir_estrategia("historial"), PrediccionPorHistorial)


def test_strategy_selector_uses_default_strategy():
    assert isinstance(elegir_estrategia(None), PrediccionPorDificultad)
    assert isinstance(elegir_estrategia(""), PrediccionPorDificultad)


def test_strategy_selector_rejects_unknown_strategy():
    with pytest.raises(ValueError):
        elegir_estrategia("magia")
