"""HT-07 · Predicción básica: solo usa las horas de estudio. Fórmula real: min(10, 1,5 × horas)."""
import pytest

from app.predictor.strategies import PrediccionBasica


def nota_basica(study_hours, difficulty=None, grades=None):
    return PrediccionBasica().calcular(study_hours, difficulty, grades)["predicted_grade"]


def test_basic_prediction_with_zero_study_hours():
    # Arrange
    horas = 0
    # Act
    nota = nota_basica(horas)
    # Assert
    assert nota == 0


def test_basic_prediction_with_one_study_hour():
    assert nota_basica(1) == pytest.approx(1.5)


def test_basic_prediction_with_decimal_study_hours():
    assert nota_basica(2.5) == pytest.approx(3.75)


@pytest.mark.parametrize("study_hours, expected_grade", [(2, 3.0), (5, 7.5), (6.5, 9.75)])
def test_basic_prediction_with_positive_study_hours(study_hours, expected_grade):
    assert nota_basica(study_hours) == pytest.approx(expected_grade)


def test_basic_prediction_never_exceeds_maximum_grade():
    # 7 h ya dan 10,5 y 40 h darían 60: el máximo es 10
    assert nota_basica(7) == 10
    assert nota_basica(40) == 10


def test_basic_prediction_rejects_negative_study_hours():
    with pytest.raises(ValueError):
        nota_basica(-1)


def test_basic_prediction_ignores_difficulty():
    # Arrange: mismas horas, distinta dificultad
    sin_dificultad = nota_basica(4)
    # Act
    facil = nota_basica(4, "FACIL")
    dificil = nota_basica(4, "DIFICIL")
    # Assert
    assert facil == dificil == sin_dificultad == pytest.approx(6.0)


def test_basic_prediction_ignores_academic_history():
    assert nota_basica(4, grades=[1, 2]) == nota_basica(4, grades=[10, 10]) == pytest.approx(6.0)
