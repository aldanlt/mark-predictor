"""HT-08 · Informe CSV (generar_csv), interpretado con csv.DictReader."""
from tests.datos_prueba import ESTADISTICAS, PREDICCIONES, RESUMEN, datos, filas_csv, filas_matriculas
from main import generar_csv

CABECERAS = ["id_estudiante", "estudiante", "asignatura", "curso", "horas_estudio", "calificacion"]


def test_csv_report_is_not_null():
    assert generar_csv(datos()) is not None


def test_csv_report_contains_expected_headers():
    primera_fila = filas_csv(generar_csv(datos()))[0]
    assert primera_fila == CABECERAS


def test_csv_report_contains_student_information():
    filas = filas_matriculas(generar_csv(datos()))
    assert all(f["id_estudiante"] == "1" and f["estudiante"] == "Ana" for f in filas)


def test_csv_report_contains_all_enrollments():
    # Act
    filas = filas_matriculas(generar_csv(datos()))
    # Assert
    assert [(f["asignatura"], f["curso"]) for f in filas] == [
        ("Algoritmos", "2024/2025"),
        ("Algoritmos", "2025/2026"),
        ("Ingeniería del Software", "2025/2026"),
    ]


def test_csv_report_handles_empty_enrollments():
    texto = generar_csv(datos(records=[]))
    assert filas_csv(texto) == [CABECERAS]
    assert filas_matriculas(texto) == []


def test_csv_report_handles_missing_grades():
    filas = filas_matriculas(generar_csv(datos()))
    sin_nota = [f for f in filas if f["asignatura"] == "Ingeniería del Software"][0]
    assert sin_nota["calificacion"] == ""


def test_csv_report_preserves_study_hours():
    filas = filas_matriculas(generar_csv(datos()))
    assert [float(f["horas_estudio"]) for f in filas] == [3.0, 6.0, 5.0]


def test_csv_report_handles_special_characters():
    # Arrange: comas, tildes y comillas en el nombre y en la asignatura
    nombre = 'García, "Ana" Núñez'
    asignatura = 'Diseño, "avanzado"'
    entrada = datos(records=[{"name": asignatura, "academic_year": "2025/2026", "study_hours": 2, "score": 7}],
                    nombre=nombre)
    # Act
    filas = filas_matriculas(generar_csv(entrada))
    # Assert: al interpretar el CSV se recuperan los textos exactos
    assert filas[0]["estudiante"] == nombre
    assert filas[0]["asignatura"] == asignatura


def test_csv_report_contains_academic_statistics():
    filas = filas_csv(generar_csv(datos(extras={"statistics": ESTADISTICAS})))
    assert ["Estadísticas académicas"] in filas
    assert ["total_enrollments", "3"] in filas
    assert ["average_grade", "4.85"] in filas


def test_csv_report_contains_all_additional_sections():
    extras = {"statistics": ESTADISTICAS, "predictions": PREDICCIONES, "summary": RESUMEN}
    filas = filas_csv(generar_csv(datos(extras=extras)))
    assert ["Estadísticas académicas"] in filas
    assert ["Predicciones (curso más reciente)"] in filas
    assert ["Resumen de rendimiento"] in filas
    assert ["Algoritmos", "2025/2026", "dificultad", "4.8"] in filas
    assert ["academic_years", "2"] in filas
