import pytest
from fastapi.testclient import TestClient

from main import ESTRATEGIAS, EstrategiaPrediccion, app

client = TestClient(app)

DATOS = {"study_hours": 8, "attendance": 100, "previous_grade": 10}   # base 70 con la fórmula original


def predecir(notas, **otros):
    respuesta = client.post("/predict", json={**DATOS, "strategy": "tendencia", "grades": notas, **otros})
    assert respuesta.status_code == 200
    return respuesta.json()


def test_es_una_estrategia_mas():
    assert isinstance(ESTRATEGIAS["tendencia"], EstrategiaPrediccion)
    assert "tendencia" in client.get("/strategies").json()["strategies"]


def test_sigue_la_tendencia_de_las_notas():
    assert predecir([4, 6]) == {"base": 80.0, "coefficient": 1.0, "score": 80.0, "strategy": "tendencia"}


def test_el_orden_de_las_notas_importa():
    assert predecir([6, 4])["score"] == 20


@pytest.mark.parametrize("dificultad, coeficiente, score",
                         [("FACIL", 1.2, 96), ("MEDIA", 1.0, 80), ("DIFICIL", 0.8, 64)])
def test_aplica_el_coeficiente_de_dificultad(dificultad, coeficiente, score):
    resultado = predecir([4, 6], difficulty=dificultad)
    assert resultado["coefficient"] == coeficiente
    assert resultado["score"] == score


def test_la_base_se_limita_antes_de_aplicar_el_coeficiente():
    resultado = predecir([5, 9], difficulty="DIFICIL")   # la recta da 130, que se queda en 100
    assert resultado["base"] == 100
    assert resultado["score"] == 80


def test_nunca_baja_de_0():
    assert predecir([8, 5, 2])["score"] == 0


@pytest.mark.parametrize("notas", [[], [6]])
def test_con_menos_de_dos_notas_se_calcula_por_dificultad(notas):
    resultado = predecir(notas, difficulty="FACIL")
    assert resultado == {"base": 70.0, "coefficient": 1.2, "score": 84.0, "strategy": "tendencia"}


def test_las_demas_estrategias_no_cambian():
    assert client.post("/predict", json={**DATOS, "grades": [4, 6]}).json()["score"] == 70
