"""PATRÓN STRATEGY (P8 · HU-02): las formas de calcular la predicción, sin depender de FastAPI.

Todas cumplen el mismo contrato (EstrategiaPrediccion.calcular) y se eligen por su nombre:

    basica      -> solo las horas de estudio
    dificultad  -> fórmula base × coeficiente de dificultad (la predeterminada)
    historial   -> 60 % predicción por dificultad + 40 % media de las notas anteriores

Todas las predicciones van de 0 a 10. Los datos no válidos se rechazan con ValueError.
"""
from abc import ABC, abstractmethod

from .predictor_subject import calculate_predicted_grade

NOTA_MAXIMA = 10
COEFICIENTES = {"FACIL": 1.2, "MEDIA": 1.0, "DIFICIL": 0.8}


def limitar(valor: float) -> float:
    """Mantiene el resultado dentro de la escala 0-10."""
    return round(max(0, min(NOTA_MAXIMA, valor)), 2)


class EstrategiaPrediccion(ABC):
    """Contrato común de todas las estrategias."""

    @abstractmethod
    def calcular(self, study_hours, difficulty=None, grades=None) -> dict:
        """Devuelve {"base": ..., "coefficient": ..., "predicted_grade": ...}."""


class PrediccionBasica(EstrategiaPrediccion):
    """Estrategia 1: solo las horas de estudio (no usa la dificultad ni las notas)."""

    def calcular(self, study_hours, difficulty=None, grades=None):
        base = round(calculate_predicted_grade(study_hours), 2)
        return {"base": base, "coefficient": 1.0, "predicted_grade": limitar(base)}


class PrediccionPorDificultad(EstrategiaPrediccion):
    """Estrategia 2: fórmula base × coeficiente de la dificultad (obligatoria)."""

    def calcular(self, study_hours, difficulty=None, grades=None):
        if difficulty is None:
            raise ValueError("La estrategia por dificultad necesita la dificultad de la asignatura")
        if difficulty not in COEFICIENTES:
            raise ValueError("Dificultad no válida: usa FACIL, MEDIA o DIFICIL")
        base = round(calculate_predicted_grade(study_hours), 2)
        coeficiente = COEFICIENTES[difficulty]
        return {"base": base, "coefficient": coeficiente, "predicted_grade": limitar(base * coeficiente)}


class PrediccionPorHistorial(EstrategiaPrediccion):
    """Estrategia 3: 60 % la predicción por dificultad + 40 % la media de las notas anteriores.
    Las notas ausentes (None) no cuentan. Sin notas, se queda con la predicción por dificultad."""

    def calcular(self, study_hours, difficulty=None, grades=None):
        resultado = PrediccionPorDificultad().calcular(study_hours, difficulty)
        notas = [nota for nota in (grades or []) if nota is not None]
        if any(nota < 0 or nota > NOTA_MAXIMA for nota in notas):
            raise ValueError("Las notas deben estar entre 0 y 10")
        if not notas:
            return resultado
        media = sum(notas) / len(notas)
        resultado["predicted_grade"] = limitar(0.6 * resultado["predicted_grade"] + 0.4 * media)
        return resultado


# Selector de estrategias (separado de los algoritmos).
# Para añadir una estrategia nueva basta con crear su clase y añadirla aquí.
ESTRATEGIAS = {
    "basica": PrediccionBasica(),
    "dificultad": PrediccionPorDificultad(),
    "historial": PrediccionPorHistorial(),
}
ESTRATEGIA_POR_DEFECTO = "dificultad"


def elegir_estrategia(nombre=None) -> EstrategiaPrediccion:
    """Devuelve la estrategia pedida; sin nombre, la predeterminada. Si no existe, ValueError."""
    if nombre is None or nombre == "":
        nombre = ESTRATEGIA_POR_DEFECTO
    if nombre not in ESTRATEGIAS:
        raise ValueError("Estrategia no válida: usa " + ", ".join(ESTRATEGIAS))
    return ESTRATEGIAS[nombre]
