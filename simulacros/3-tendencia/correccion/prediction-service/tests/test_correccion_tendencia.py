import pytest
from fastapi.testclient import TestClient

from app.main import ESTRATEGIAS, EstrategiaPrediccion, app

client = TestClient(app)

DATOS = {"study_hours": 4}   # base 6


def predecir(notas, **otros):
    respuesta = client.post("/predict", json={**DATOS, "strategy": "tendencia", "grades": notas, **otros})
    assert respuesta.status_code == 200
    return respuesta.json()


def test_es_una_estrategia_mas():
    assert isinstance(ESTRATEGIAS["tendencia"], EstrategiaPrediccion)
    assert "tendencia" in client.get("/strategies").json()["strategies"]


def test_sigue_la_tendencia_de_las_notas():
    assert predecir([4, 6]) == {"base": 8.0, "coefficient": 1.0, "predicted_grade": 8.0, "strategy": "tendencia"}


def test_el_orden_de_las_notas_importa():
    assert predecir([6, 4])["predicted_grade"] == 2


@pytest.mark.parametrize("dificultad, coeficiente, nota",
                         [("FACIL", 1.2, 9.6), ("MEDIA", 1.0, 8), ("DIFICIL", 0.8, 6.4)])
def test_aplica_el_coeficiente_de_dificultad(dificultad, coeficiente, nota):
    resultado = predecir([4, 6], difficulty=dificultad)
    assert resultado["coefficient"] == coeficiente
    assert resultado["predicted_grade"] == nota


def test_la_base_se_limita_antes_de_aplicar_el_coeficiente():
    resultado = predecir([5, 9], difficulty="DIFICIL")   # la recta da 13, que se queda en 10
    assert resultado["base"] == 10
    assert resultado["predicted_grade"] == 8


def test_nunca_baja_de_0():
    assert predecir([8, 5, 2])["predicted_grade"] == 0


@pytest.mark.parametrize("notas", [[], [6]])
def test_con_menos_de_dos_notas_se_calcula_por_dificultad(notas):
    resultado = predecir(notas, difficulty="FACIL")
    assert resultado == {"base": 6.0, "coefficient": 1.2, "predicted_grade": 7.2, "strategy": "tendencia"}


def test_las_demas_estrategias_no_cambian():
    assert client.post("/predict", json={**DATOS, "grades": [4, 6]}).json()["predicted_grade"] == 6
