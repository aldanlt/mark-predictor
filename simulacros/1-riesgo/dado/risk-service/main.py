"""Servicio de riesgo de abandono. Es el microservicio que os damos: NO hay que modificarlo.

POST /riesgo
    Petición:  {"alumno": "Ana", "notas": [3.5, 6.2, 8.4], "horas_semanales": 10}
    Respuesta: {"alumno": "Ana", "nivel": "MEDIO", "puntuacion": 42.8, "motivos": []}

puntuacion (0-100) = 100 - 7 × media de las notas - 1,5 × horas semanales (máximo 20 h)
    Sin notas, la media cuenta como 5.
nivel: ALTO si puntuacion >= 60, MEDIO si >= 30 y BAJO en otro caso.
"""
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field

app = FastAPI(title="Servicio de riesgo de abandono")


class DatosRiesgo(BaseModel):
    alumno: str = Field(min_length=1)
    notas: list[float] = []
    horas_semanales: float = Field(ge=0)


def calcular_puntuacion(notas: list[float], horas: float) -> float:
    media = sum(notas) / len(notas) if notas else 5.0
    puntuacion = 100 - 7 * media - 1.5 * min(horas, 20)
    return round(max(0.0, min(100.0, puntuacion)), 1)


def calcular_nivel(puntuacion: float) -> str:
    if puntuacion >= 60:
        return "ALTO"
    if puntuacion >= 30:
        return "MEDIO"
    return "BAJO"


@app.post("/riesgo")
def riesgo(datos: DatosRiesgo):
    if any(nota < 0 or nota > 10 for nota in datos.notas):
        raise HTTPException(status_code=400, detail="Las notas deben estar entre 0 y 10")
    puntuacion = calcular_puntuacion(datos.notas, datos.horas_semanales)
    motivos = []
    if not datos.notas:
        motivos.append("Todavía no tiene notas")
    elif sum(datos.notas) / len(datos.notas) < 5:
        motivos.append("Media de suspenso")
    if datos.horas_semanales < 5:
        motivos.append("Menos de 5 horas de estudio a la semana")
    return {"alumno": datos.alumno, "nivel": calcular_nivel(puntuacion),
            "puntuacion": puntuacion, "motivos": motivos}
