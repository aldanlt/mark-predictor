from fastapi.testclient import TestClient

from app.main import ESTRATEGIAS, PrediccionBasica, app, limitar

client = TestClient(app)

DATOS = {"study_hours": 4}   # base 6 (4 × 1,5)


def test_basta_con_las_horas_de_estudio():
    # La predicción general (solo horas) usa la estrategia básica
    assert client.post("/predict", json={**DATOS, "strategy": "basica"}).json()["predicted_grade"] == 6


def test_dificultad_sin_dificultad_da_400():
    assert client.post("/predict", json=DATOS).status_code == 400


def test_limitar_a_la_escala():
    assert limitar(12) == 10
    assert limitar(-5) == 0


# --- Estrategia por dificultad (la predeterminada, igual que en la P6/P7) ---

def test_coeficientes_del_enunciado():
    assert client.post("/predict", json={**DATOS, "difficulty": "FACIL"}).json()["predicted_grade"] == 7.2
    assert client.post("/predict", json={**DATOS, "difficulty": "MEDIA"}).json()["predicted_grade"] == 6
    assert client.post("/predict", json={**DATOS, "difficulty": "DIFICIL"}).json()["predicted_grade"] == 4.8


def test_sin_estrategia_se_usa_dificultad():
    respuesta = client.post("/predict", json={**DATOS, "difficulty": "DIFICIL"}).json()
    assert respuesta["strategy"] == "dificultad"


def test_nunca_supera_10():
    datos = {"study_hours": 40, "difficulty": "FACIL"}
    assert client.post("/predict", json=datos).json()["predicted_grade"] == 10


# --- Estrategia básica: solo horas ---

def test_basica_solo_usa_las_horas():
    respuesta = client.post("/predict", json={**DATOS, "difficulty": "DIFICIL", "strategy": "basica"}).json()
    assert respuesta == {"base": 6.0, "coefficient": 1.0, "predicted_grade": 6.0, "strategy": "basica"}


# --- Estrategia por historial ---

def test_historial_tiene_en_cuenta_las_notas():
    datos = {**DATOS, "difficulty": "MEDIA", "strategy": "historial", "grades": [7, 9]}
    # 0.6 * 6 + 0.4 * 8 = 6.8
    assert client.post("/predict", json=datos).json()["predicted_grade"] == 6.8


def test_historial_sin_notas_no_falla():
    datos = {**DATOS, "difficulty": "MEDIA", "strategy": "historial", "grades": []}
    respuesta = client.post("/predict", json=datos)
    assert respuesta.status_code == 200
    assert respuesta.json()["predicted_grade"] == 6


# --- Errores ---

def test_estrategia_inexistente():
    assert client.post("/predict", json={**DATOS, "strategy": "magia"}).status_code == 400


def test_dificultad_no_valida():
    assert client.post("/predict", json={**DATOS, "difficulty": "IMPOSIBLE"}).status_code == 400


def test_todas_las_estrategias_cumplen_el_contrato():
    for estrategia in ESTRATEGIAS.values():
        assert hasattr(estrategia, "calcular")
    assert isinstance(ESTRATEGIAS["basica"], PrediccionBasica)
