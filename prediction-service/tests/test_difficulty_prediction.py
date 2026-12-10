"""HT-07 · Predicción ajustada por dificultad: min(10, 1,5 × horas) × coeficiente, con máximo 10."""
import pytest

from app.predictor.strategies import PrediccionPorDificultad


def nota_por_dificultad(study_hours, difficulty):
    return PrediccionPorDificultad().calcular(study_hours, difficulty)["predicted_grade"]


def test_difficulty_prediction_with_easy_subject():
    # Arrange: 4 h -> base 6
    horas, dificultad = 4, "FACIL"
    # Act
    nota = nota_por_dificultad(horas, dificultad)
    # Assert: 6 × 1,2
    assert nota == pytest.approx(7.2)


def test_difficulty_prediction_with_medium_subject():
    assert nota_por_dificultad(4, "MEDIA") == pytest.approx(6.0)


def test_difficulty_prediction_with_hard_subject():
    assert nota_por_dificultad(4, "DIFICIL") == pytest.approx(4.8)


def test_difficulty_prediction_with_zero_study_hours():
    for dificultad in ("FACIL", "MEDIA", "DIFICIL"):
        assert nota_por_dificultad(0, dificultad) == 0


def test_difficulty_prediction_never_exceeds_maximum_grade():
    # 10 h -> base 10; fácil daría 12, pero el máximo es 10
    assert nota_por_dificultad(10, "FACIL") == 10


def test_difficulty_prediction_rejects_invalid_difficulty():
    with pytest.raises(ValueError):
        nota_por_dificultad(4, "IMPOSIBLE")


def test_difficulty_prediction_rejects_null_difficulty():
    with pytest.raises(ValueError):
        nota_por_dificultad(4, None)


def test_difficulty_prediction_rejects_negative_study_hours():
    with pytest.raises(ValueError):
        nota_por_dificultad(-2, "MEDIA")
