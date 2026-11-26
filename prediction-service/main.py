"""Microservicio de predicciones (FastAPI).

PATRÓN STRATEGY (P8 · HU-02): hay varias formas de calcular la predicción.
Todas cumplen el mismo contrato (EstrategiaPrediccion) y se eligen por su nombre:

    basica      -> solo las horas de estudio
    dificultad  -> fórmula original × coeficiente de dificultad (la predeterminada)
    historial   -> como "dificultad", pero teniendo en cuenta las notas anteriores

Todas las predicciones están en la escala 0-100.
"""
from abc import ABC, abstractmethod

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field

from modelo_externo import ModeloRegresion   # el fichero que nos dan

app = FastAPI(title="Servicio de predicciones")

COEFICIENTES = {"FACIL": 1.2, "MEDIA": 1.0, "DIFICIL": 0.8}


class DatosPrediccion(BaseModel):
    study_hours: float = Field(ge=0)
    attendance: float = Field(ge=0, le=100)
    previous_grade: float = Field(ge=0, le=10)
    difficulty: str | None = None   # si no se envía, no se aplica coeficiente
    strategy: str | None = None     # si no se envía, se usa "dificultad"
    grades: list[float] = []        # notas históricas del estudiante (0-10)


def limitar(valor: float) -> float:
    """Mantiene el resultado dentro de la escala 0-100."""
    return round(max(0, min(100, valor)), 2)


def formula_base(horas: float, asistencia: float, nota_previa: float) -> float:
    """Fórmula original: 50 % horas, 20 % asistencia y 30 % nota previa."""
    return min(horas, 20) / 20 * 50 + asistencia / 100 * 20 + nota_previa / 10 * 30


# ---------------------------------------------------------------------
#  Contrato común de todas las estrategias
# ---------------------------------------------------------------------

class EstrategiaPrediccion(ABC):
    @abstractmethod
    def calcular(self, datos: DatosPrediccion) -> dict:
        """Devuelve {"base": ..., "coefficient": ..., "score": ...}."""


# ---------------------------------------------------------------------
#  Las tres estrategias
# ---------------------------------------------------------------------

class PrediccionBasica(EstrategiaPrediccion):
    """Estrategia 1: solo las horas de estudio (20 h/semana o más = 100 puntos)."""

    def calcular(self, datos):
        base = round(min(datos.study_hours, 20) / 20 * 100, 2)
        return {"base": base, "coefficient": 1.0, "score": limitar(base)}


class PrediccionPorDificultad(EstrategiaPrediccion):
    """Estrategia 2: la de siempre. Fórmula original × coeficiente de dificultad."""

    def calcular(self, datos):
        base = round(formula_base(datos.study_hours, datos.attendance, datos.previous_grade), 2)
        coeficiente = 1.0 if datos.difficulty is None else COEFICIENTES[datos.difficulty]
        return {"base": base, "coefficient": coeficiente, "score": limitar(base * coeficiente)}


class PrediccionPorHistorial(EstrategiaPrediccion):
    """Estrategia 3: 60 % la predicción por dificultad + 40 % la media de las notas anteriores.
    Si el estudiante no tiene notas anteriores, se queda solo con la predicción por dificultad."""

    def calcular(self, datos):
        resultado = PrediccionPorDificultad().calcular(datos)
        if not datos.grades:
            return resultado
        media_sobre_100 = sum(datos.grades) / len(datos.grades) * 10
        resultado["score"] = limitar(0.6 * resultado["score"] + 0.4 * media_sobre_100)
        return resultado


def prediccion_por_asistencia(asistencia, nota_previa):
    """Nota esperada (0-100): 70 % asistencia y 30 % nota previa."""
    return asistencia * 0.7 + nota_previa * 10 * 0.3


class PrediccionPorAsistencia(EstrategiaPrediccion):
    """Estrategia 4: usa la función que nos han dado."""

    def calcular(self, datos):
        base = round(prediccion_por_asistencia(datos.attendance, datos.previous_grade), 2)
        return {"base": base, "coefficient": 1.0, "score": limitar(base)}


class AdaptadorModeloRegresion(EstrategiaPrediccion):
    """PATRÓN ADAPTER: ModeloRegresion tiene otra interfaz (predict, lista, nota sobre 10).
    El adaptador la convierte en una estrategia más (calcular, DatosPrediccion, dict sobre 100)."""

    def __init__(self):
        self.modelo = ModeloRegresion()   # la clase adaptada, sin tocarla

    def calcular(self, datos):
        x = [datos.study_hours, datos.attendance, datos.previous_grade]   # 1. traducir la entrada
        nota_sobre_10 = self.modelo.predict(x)                            # 2. llamar a la clase dada
        base = round(nota_sobre_10 * 10, 2)                               # 3. traducir la salida (0-10 -> 0-100)
        return {"base": base, "coefficient": 1.0, "score": limitar(base)}


# ---------------------------------------------------------------------
#  Selector de estrategias (separado de los algoritmos)
#  Para añadir una estrategia nueva basta con crear su clase y añadirla aquí.
# ---------------------------------------------------------------------

ESTRATEGIAS = {
    "basica": PrediccionBasica(),
    "dificultad": PrediccionPorDificultad(),
    "historial": PrediccionPorHistorial(),
    "asistencia": PrediccionPorAsistencia(),
    "modelo": AdaptadorModeloRegresion(),
}
ESTRATEGIA_POR_DEFECTO = "dificultad"


def elegir_estrategia(nombre: str | None) -> EstrategiaPrediccion:
    if nombre is None or nombre == "":
        nombre = ESTRATEGIA_POR_DEFECTO
    if nombre not in ESTRATEGIAS:
        raise HTTPException(status_code=400,
                            detail="Estrategia no válida: usa " + ", ".join(ESTRATEGIAS))
    return ESTRATEGIAS[nombre]


@app.post("/predict")
def predecir(datos: DatosPrediccion):
    if datos.difficulty is not None and datos.difficulty not in COEFICIENTES:
        raise HTTPException(status_code=400, detail="Dificultad no válida: usa FACIL, MEDIA o DIFICIL")
    if any(nota < 0 or nota > 10 for nota in datos.grades):
        raise HTTPException(status_code=400, detail="Las notas deben estar entre 0 y 10")

    estrategia = elegir_estrategia(datos.strategy)
    resultado = estrategia.calcular(datos)
    resultado["strategy"] = datos.strategy or ESTRATEGIA_POR_DEFECTO   # se indica qué estrategia se usó
    return resultado


@app.get("/strategies")
def estrategias():
    return {"strategies": list(ESTRATEGIAS), "default": ESTRATEGIA_POR_DEFECTO}
