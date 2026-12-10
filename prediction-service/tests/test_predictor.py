import pytest

from app.predictor import calculate_predicted_grade


def test_zero_study_hours_returns_zero():
    # Preparación (Arrange)
    study_hours = 0

    # Ejecución (Act)
    predicted_grade = calculate_predicted_grade(study_hours)

    # Verificación (Assert)
    assert predicted_grade == 0


def test_one_study_hour_returns_one_point_five():
    # Preparación (Arrange)
    study_hours = 1

    # Ejecución (Act)
    predicted_grade = calculate_predicted_grade(study_hours)

    # Verificación (Assert)
    assert predicted_grade == pytest.approx(1.5)


def test_grade_is_limited_to_ten():
    # Preparación (Arrange)
    study_hours = 20

    # Ejecución (Act)
    predicted_grade = calculate_predicted_grade(study_hours)

    # Verificación (Assert)
    assert predicted_grade == 10


@pytest.mark.parametrize(
    "study_hours, expected_grade",
    [
        (2.5, 3.75),
        (5, 7.5),
        (6.5, 9.75),
        (7, 10),
    ],
)
def test_prediction_for_several_study_hours(study_hours, expected_grade):
    # Preparación (Arrange): los datos se reciben de la tabla anterior.

    # Ejecución (Act)
    predicted_grade = calculate_predicted_grade(study_hours)

    # Verificación (Assert)
    assert predicted_grade == pytest.approx(expected_grade)
