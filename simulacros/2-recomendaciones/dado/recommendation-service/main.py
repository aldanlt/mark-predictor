"""Servicio de recomendación de horas de estudio. Es el microservicio que os damos: NO hay que modificarlo.

POST /recomendaciones
    Petición:  {"nota_objetivo": 7,
                "asignaturas": [{"nombre": "Algoritmos", "dificultad": "DIFICIL", "horas": 3}]}
    Respuesta: {"nota_objetivo": 7,
                "recomendaciones": [{"nombre": "Algoritmos", "horas_actuales": 3,
                                     "horas_recomendadas": 6.0, "alcanzable": true}]}

Usa la misma fórmula que el predictor: nota = min(10, 1,5 × horas) × coeficiente
(FACIL 1,2 · MEDIA 1,0 · DIFICIL 0,8). Las horas recomendadas son las mínimas para llegar a la
nota objetivo, redondeadas hacia arriba a la media hora. Si ni con la nota máxima se llega
(por ejemplo, un 9 en una asignatura difícil), "alcanzable" es false y "horas_recomendadas" es null.
"""
import math

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field

app = FastAPI(title="Servicio de recomendación de horas")

COEFICIENTES = {"FACIL": 1.2, "MEDIA": 1.0, "DIFICIL": 0.8}


class Asignatura(BaseModel):
    nombre: str
    dificultad: str
    horas: float = Field(ge=0)


class DatosRecomendacion(BaseModel):
    nota_objetivo: float = Field(ge=0, le=10)
    asignaturas: list[Asignatura]


def horas_necesarias(nota_objetivo: float, dificultad: str):
    coeficiente = COEFICIENTES[dificultad]
    if nota_objetivo > 10 * coeficiente:
        return None                                    # ni con 10 de base se llega
    horas = nota_objetivo / (1.5 * coeficiente)
    return math.ceil(horas * 2) / 2                    # hacia arriba, a la media hora


@app.post("/recomendaciones")
def recomendaciones(datos: DatosRecomendacion):
    resultado = []
    for a in datos.asignaturas:
        if a.dificultad not in COEFICIENTES:
            raise HTTPException(status_code=400, detail="Dificultad no válida: " + a.dificultad)
        horas = horas_necesarias(datos.nota_objetivo, a.dificultad)
        resultado.append({"nombre": a.nombre, "horas_actuales": a.horas,
                          "horas_recomendadas": horas, "alcanzable": horas is not None})
    return {"nota_objetivo": datos.nota_objetivo, "recomendaciones": resultado}
