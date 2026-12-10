"""HT-08 · Informe JSON (generar_json), sin servidor ni Java."""
import json

from tests.datos_prueba import ESTADISTICAS, PREDICCIONES, RESUMEN, datos
from main import generar_json


def test_json_report_is_not_null():
    assert generar_json(datos()) is not None


def test_json_report_is_valid_json():
    informe = json.loads(generar_json(datos()))
    assert isinstance(informe, dict)


def test_json_report_contains_student_information():
    # Arrange
    entrada = datos(records=[])
    # Act
    informe = json.loads(generar_json(entrada))
    # Assert
    assert informe["student"]["id"] == 1
    assert informe["student"]["name"] == "Ana"


def test_json_report_contains_all_enrollments():
    informe = json.loads(generar_json(datos()))
    asignaturas = [(r["name"], r["academic_year"]) for r in informe["records"]]
    assert len(asignaturas) == 3
    assert ("Algoritmos", "2024/2025") in asignaturas
    assert ("Algoritmos", "2025/2026") in asignaturas
    assert ("Ingeniería del Software", "2025/2026") in asignaturas


def test_json_report_handles_empty_enrollments():
    informe = json.loads(generar_json(datos(records=[])))
    assert informe["records"] == []
    assert informe["student"]["name"] == "Ana"


def test_json_report_preserves_null_grades():
    informe = json.loads(generar_json(datos()))
    sin_nota = [r for r in informe["records"] if r["name"] == "Ingeniería del Software"][0]
    assert sin_nota["score"] is None


def test_json_report_preserves_study_hours():
    informe = json.loads(generar_json(datos()))
    horas = {(r["name"], r["academic_year"]): r["study_hours"] for r in informe["records"]}
    assert horas[("Algoritmos", "2024/2025")] == 3
    assert horas[("Algoritmos", "2025/2026")] == 6
    assert horas[("Ingeniería del Software", "2025/2026")] == 5


def test_json_report_contains_academic_statistics():
    informe = json.loads(generar_json(datos(extras={"statistics": ESTADISTICAS})))
    assert informe["statistics"] == ESTADISTICAS


def test_json_report_contains_academic_predictions():
    informe = json.loads(generar_json(datos(extras={"predictions": PREDICCIONES})))
    assert informe["predictions"] == PREDICCIONES


def test_json_report_contains_performance_summary():
    informe = json.loads(generar_json(datos(extras={"summary": RESUMEN})))
    assert informe["summary"] == RESUMEN
