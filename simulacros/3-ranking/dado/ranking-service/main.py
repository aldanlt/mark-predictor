"""Servicio de ranking de estudiantes. Es el microservicio que os damos: NO hay que modificarlo.

POST /ranking/{criterio}      criterio: "media", "aprobadas" o "horas"
    Petición:  {"estudiantes": [{"id": 1, "nombre": "Ana", "notas": [3.5, 6.2, 8.4], "horas": 10}]}
    Respuesta: {"criterio": "media",
                "ranking": [{"posicion": 1, "id": 1, "nombre": "Ana", "valor": 6.03}]}

media     -> media de las notas (2 decimales). Quien no tiene notas va al final con valor null.
aprobadas -> número de notas >= 5.
horas     -> horas de estudio.
Orden de mayor a menor valor; si hay empate, por nombre.
"""
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field

app = FastAPI(title="Servicio de ranking")


class Estudiante(BaseModel):
    id: int
    nombre: str
    notas: list[float] = []
    horas: float = Field(ge=0)


class DatosRanking(BaseModel):
    estudiantes: list[Estudiante]


def valor(estudiante: Estudiante, criterio: str):
    if criterio == "media":
        return round(sum(estudiante.notas) / len(estudiante.notas), 2) if estudiante.notas else None
    if criterio == "aprobadas":
        return sum(1 for nota in estudiante.notas if nota >= 5)
    return estudiante.horas


@app.post("/ranking/{criterio}")
def ranking(criterio: str, datos: DatosRanking):
    if criterio not in ("media", "aprobadas", "horas"):
        raise HTTPException(status_code=400, detail="Criterio no válido: usa media, aprobadas u horas")
    filas = [(valor(e, criterio), e) for e in datos.estudiantes]
    # Primero los que tienen valor (de mayor a menor), después los que no tienen
    filas.sort(key=lambda f: (f[0] is None, -(f[0] or 0), f[1].nombre))
    return {"criterio": criterio,
            "ranking": [{"posicion": i + 1, "id": e.id, "nombre": e.nombre, "valor": v}
                        for i, (v, e) in enumerate(filas)]}
