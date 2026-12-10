"""Datos de prueba de los informes, definidos a mano (sin Java ni HTTP)."""
import csv
import io

from main import DatosInforme

ESTADISTICAS = {"total_enrollments": 3, "passed": 1, "failed": 1, "average_grade": 4.85}
PREDICCIONES = [{"subject": "Algoritmos", "academic_year": "2025/2026", "strategy": "dificultad",
                 "predicted_grade": 4.8}]
RESUMEN = {"best_subject": "Algoritmos (2025/2026): 6.2", "worst_subject": "Algoritmos (2024/2025): 3.5",
           "academic_years": 2}


def datos(records=None, extras=None, nombre="Ana"):
    """Estudiante 1 con tres matrículas (una sin nota), salvo que se indique otra cosa."""
    if records is None:
        records = [
            {"name": "Algoritmos", "academic_year": "2024/2025", "study_hours": 3, "score": 3.5},
            {"name": "Algoritmos", "academic_year": "2025/2026", "study_hours": 6, "score": 6.2},
            {"name": "Ingeniería del Software", "academic_year": "2025/2026", "study_hours": 5, "score": None},
        ]
    return DatosInforme(student={"id": 1, "name": nombre}, records=records, extras=extras or {})


def filas_matriculas(texto_csv):
    """Lee la tabla de matrículas del CSV (lo que hay antes de la primera línea en blanco)."""
    lineas = []
    for linea in io.StringIO(texto_csv):
        if linea.strip() == "":
            break
        lineas.append(linea)
    return list(csv.DictReader(lineas))


def filas_csv(texto_csv):
    """Todas las filas del CSV como listas (para buscar las secciones extra)."""
    return list(csv.reader(io.StringIO(texto_csv)))
