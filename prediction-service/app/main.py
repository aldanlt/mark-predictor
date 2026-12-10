"""Microservicio de predicciones (FastAPI).

Los algoritmos (patrón Strategy) están en predictor/strategies.py; aquí solo está el endpoint.
"""
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field

from .predictor.strategies import (
    COEFICIENTES,
    ESTRATEGIA_POR_DEFECTO,
    ESTRATEGIAS,
    EstrategiaPrediccion,
    PrediccionBasica,
    PrediccionPorDificultad,
    PrediccionPorHistorial,
    elegir_estrategia,
    limitar,
)

app = FastAPI(title="Servicio de predicciones")


class DatosPrediccion(BaseModel):
    study_hours: float = Field(ge=0)
    difficulty: str | None = None       # obligatoria para "dificultad" e "historial"
    strategy: str | None = None         # si no se envía, se usa "dificultad"
    grades: list[float | None] = []     # notas históricas del estudiante (0-10)


@app.post("/predict")
def predecir(datos: DatosPrediccion):
    try:
        estrategia = elegir_estrategia(datos.strategy)
        resultado = estrategia.calcular(datos.study_hours, datos.difficulty, datos.grades)
    except ValueError as error:
        raise HTTPException(status_code=400, detail=str(error))
    resultado["strategy"] = datos.strategy or ESTRATEGIA_POR_DEFECTO   # se indica qué estrategia se usó
    return resultado


@app.get("/strategies")
def estrategias():
    return {"strategies": list(ESTRATEGIAS), "default": ESTRATEGIA_POR_DEFECTO}
