import json

from fastapi.testclient import TestClient

from main import app

client = TestClient(app)

DATOS = {
    "student": {"id": 1, "name": "Ana"},
    "records": [
        {"name": "Algoritmos", "academic_year": "2025/2026", "study_hours": 6, "score": 6.2},
        {"name": "Algoritmos", "academic_year": "2024/2025", "study_hours": 3, "score": 3.5},
        {"name": "Ingeniería del Software", "academic_year": "2025/2026", "study_hours": 5},
    ],
}


def test_csv_con_historial_ordenado():
    lineas = client.post("/reports/csv", json=DATOS).text.strip().splitlines()
    assert lineas[0] == "id_estudiante,estudiante,asignatura,curso,horas_estudio,calificacion"
    assert lineas[1] == "1,Ana,Algoritmos,2024/2025,3.0,3.5"
    assert lineas[3] == "1,Ana,Ingeniería del Software,2025/2026,5.0,"


def test_json():
    informe = json.loads(client.post("/reports/json", json=DATOS).text)
    assert informe["student"]["name"] == "Ana"
    assert len(informe["records"]) == 3


def test_formato_no_admitido():
    assert client.post("/reports/pdf", json=DATOS).status_code == 400


# --- P8: secciones extra añadidas por los decoradores ---

EXTRAS = {
    "statistics": {"total_enrollments": 3, "passed": 1, "failed": 1, "average_grade": 4.85},
    "predictions": [{"subject": "Algoritmos", "academic_year": "2025/2026", "strategy": "dificultad",
                     "predicted_score": 41.2}],
}


def test_informe_basico_sin_extras_no_cambia():
    informe = json.loads(client.post("/reports/json", json=DATOS).text)
    assert set(informe) == {"student", "records"}


def test_json_con_extras():
    informe = json.loads(client.post("/reports/json", json={**DATOS, "extras": EXTRAS}).text)
    assert informe["statistics"]["passed"] == 1
    assert informe["predictions"][0]["predicted_score"] == 41.2


def test_csv_con_extras():
    texto = client.post("/reports/csv", json={**DATOS, "extras": EXTRAS}).text
    assert "Estadísticas académicas" in texto
    assert "average_grade,4.85" in texto
    assert "subject,academic_year,strategy,predicted_score" in texto


# --- Ejemplo de examen: formato HTML ---

def test_html():
    respuesta = client.post("/reports/html", json=DATOS)
    assert respuesta.status_code == 200
    assert "text/html" in respuesta.headers["content-type"]
    assert "<h1>Informe de Ana</h1>" in respuesta.text
    assert "<td>Algoritmos</td>" in respuesta.text
