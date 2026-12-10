def calculate_predicted_grade(study_hours: float) -> float:
    """Fórmula base: 1,5 puntos por hora de estudio, con un máximo de 10."""
    if study_hours < 0:
        raise ValueError("Las horas de estudio no pueden ser negativas")
    return min(10.0, study_hours * 1.5)
