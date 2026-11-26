"""Microservicio de informes académicos (FastAPI).

Recibe los datos con SU formato (student, records, name, academic_year, score)
y devuelve el contenido final del informe en CSV o JSON.

P8 · HU-04: también recibe "extras", las secciones que añaden los decoradores del backend
(statistics, predictions, summary). Si no llegan, el informe es el básico de la P7.
"""
import csv
import io
import json
from typing import Any

from fastapi import FastAPI, HTTPException, Response
from pydantic import BaseModel

from informe_html import generar_html   # el fichero que nos dan

app = FastAPI(title="Servicio de informes")

TITULOS = {
    "statistics": "Estadísticas académicas",
    "predictions": "Predicciones (curso más reciente)",
    "summary": "Resumen de rendimiento",
    "risk": "Riesgo de abandono",
}


class Estudiante(BaseModel):
    id: int
    name: str


class Registro(BaseModel):
    name: str            # asignatura
    academic_year: str   # curso académico
    study_hours: float
    score: float | None = None  # calificación (puede no existir)


class DatosInforme(BaseModel):
    student: Estudiante
    records: list[Registro]
    extras: dict[str, Any] = {}   # secciones opcionales


def generar_csv(datos: DatosInforme) -> str:
    salida = io.StringIO()
    writer = csv.writer(salida)
    writer.writerow(["id_estudiante", "estudiante", "asignatura", "curso", "horas_estudio", "calificacion"])
    for r in sorted(datos.records, key=lambda r: r.academic_year):
        writer.writerow([datos.student.id, datos.student.name, r.name, r.academic_year,
                         r.study_hours, "" if r.score is None else r.score])

    # Cada sección extra va después, separada por una línea en blanco
    for nombre, contenido in datos.extras.items():
        writer.writerow([])
        writer.writerow([TITULOS.get(nombre, nombre)])
        if isinstance(contenido, dict):              # pares clave, valor
            for clave, valor in contenido.items():
                writer.writerow([clave, valor])
        elif isinstance(contenido, list) and contenido:   # tabla: cabecera + filas
            writer.writerow(list(contenido[0].keys()))
            for fila in contenido:
                writer.writerow(list(fila.values()))
        else:
            writer.writerow(["Sin datos suficientes"])
    return salida.getvalue()


def generar_json(datos: DatosInforme) -> str:
    registros = sorted(datos.records, key=lambda r: r.academic_year)
    informe = {
        "student": datos.student.model_dump(),
        "records": [r.model_dump() for r in registros],
    }
    informe.update(datos.extras)   # añade statistics / predictions / summary si existen
    return json.dumps(informe, ensure_ascii=False, indent=2)


@app.post("/reports/{formato}")
def generar_informe(formato: str, datos: DatosInforme):
    if formato == "csv":
        return Response(generar_csv(datos), media_type="text/csv; charset=utf-8")
    if formato == "json":
        return Response(generar_json(datos), media_type="application/json; charset=utf-8")
    if formato == "html":
        return Response(generar_html(datos), media_type="text/html; charset=utf-8")
    raise HTTPException(status_code=400, detail="Formato no admitido: usa csv, json o html")
