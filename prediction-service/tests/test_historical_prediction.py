"""HT-07 · Predicción por historial: 0,6 × predicción por dificultad + 0,4 × media de las notas anteriores."""
import pytest

from app.predictor.strategies import PrediccionPorHistorial


def nota_por_historial(study_hours, difficulty, grades):
    return PrediccionPorHistorial().calcular(study_hours, difficulty, grades)["predicted_grade"]


def test_historical_prediction_with_valid_academic_history():
    # Arrange: 4 h difícil -> 6 × 0,8 = 4,8; media de [8, 9] = 8,5
    horas, dificultad, notas = 4, "DIFICIL", [8, 9]
    # Act
    nota = nota_por_historial(horas, dificultad, notas)
    # Assert: 0,6 × 4,8 + 0,4 × 8,5 = 2,88 + 3,4
    assert nota == pytest.approx(6.28)


def test_historical_prediction_with_empty_academic_history():
    # Sin notas se queda con la predicción por dificultad: 4 h media -> 6
    assert nota_por_historial(4, "MEDIA", []) == pytest.approx(6.0)


def test_historical_prediction_ignores_missing_grades():
    # [None, 8, None, 9] cuenta igual que [8, 9]
    assert nota_por_historial(4, "DIFICIL", [None, 8, None, 9]) == pytest.approx(6.28)


def test_historical_prediction_respects_grade_limits():
    # Arrange: el máximo posible (10 h fácil y todo dieces) y el mínimo (0 h y todo ceros)
    maxima = nota_por_historial(10, "FACIL", [10, 10])
    minima = nota_por_historial(0, "DIFICIL", [0, 0])
    # Assert
    assert maxima == 10
    assert minima == 0
    with pytest.raises(ValueError):          # una nota fuera de 0-10 no se acepta
        nota_por_historial(4, "MEDIA", [11])
