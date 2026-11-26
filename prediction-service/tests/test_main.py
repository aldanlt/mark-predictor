from fastapi.testclient import TestClient

from main import ESTRATEGIAS, PrediccionBasica, app, formula_base, limitar

client = TestClient(app)

DATOS = {"study_hours": 8, "attendance": 100, "previous_grade": 10}   # base 70 con la fórmula original


def test_formula_base():
    assert formula_base(10, 80, 6) == 59  # 25 + 16 + 18


def test_limitar_a_la_escala():
    assert limitar(120) == 100
    assert limitar(-5) == 0


# --- Estrategia por dificultad (la predeterminada, igual que en la P6/P7) ---

def test_ejemplo_del_enunciado_coeficientes():
    assert client.post("/predict", json={**DATOS, "difficulty": "FACIL"}).json()["score"] == 84
    assert client.post("/predict", json={**DATOS, "difficulty": "MEDIA"}).json()["score"] == 70
    assert client.post("/predict", json={**DATOS, "difficulty": "DIFICIL"}).json()["score"] == 56


def test_sin_estrategia_se_usa_dificultad():
    respuesta = client.post("/predict", json={**DATOS, "difficulty": "DIFICIL"}).json()
    assert respuesta["strategy"] == "dificultad"


def test_nunca_supera_100():
    datos = {"study_hours": 40, "attendance": 100, "previous_grade": 10, "difficulty": "FACIL"}
    assert client.post("/predict", json=datos).json()["score"] == 100


# --- Estrategia básica: solo horas ---

def test_basica_solo_usa_las_horas():
    respuesta = client.post("/predict", json={**DATOS, "difficulty": "DIFICIL", "strategy": "basica"}).json()
    assert respuesta == {"base": 40.0, "coefficient": 1.0, "score": 40.0, "strategy": "basica"}  # 8/20 = 40 %


# --- Estrategia por historial ---

def test_historial_tiene_en_cuenta_las_notas():
    datos = {**DATOS, "difficulty": "MEDIA", "strategy": "historial", "grades": [5, 7]}
    # 0.6 * 70 + 0.4 * 60 = 66
    assert client.post("/predict", json=datos).json()["score"] == 66


def test_historial_sin_notas_no_falla():
    datos = {**DATOS, "difficulty": "MEDIA", "strategy": "historial", "grades": []}
    respuesta = client.post("/predict", json=datos)
    assert respuesta.status_code == 200
    assert respuesta.json()["score"] == 70


# --- Errores ---

def test_estrategia_inexistente():
    assert client.post("/predict", json={**DATOS, "strategy": "magia"}).status_code == 400


def test_dificultad_no_valida():
    assert client.post("/predict", json={**DATOS, "difficulty": "IMPOSIBLE"}).status_code == 400


def test_todas_las_estrategias_cumplen_el_contrato():
    for estrategia in ESTRATEGIAS.values():
        assert hasattr(estrategia, "calcular")
    assert isinstance(ESTRATEGIAS["basica"], PrediccionBasica)


# --- Ejemplos de examen ---

def test_estrategia_por_asistencia():
    datos = {"study_hours": 8, "attendance": 80, "previous_grade": 6, "strategy": "asistencia"}
    assert client.post("/predict", json=datos).json()["score"] == 74   # 80*0.7 + 60*0.3


def test_adaptador_modelo_regresion():
    datos = {**DATOS, "strategy": "modelo"}
    respuesta = client.post("/predict", json=datos).json()
    assert respuesta["score"] == 82   # (8*0.15 + 100*0.03 + 10*0.4) = 8.2 sobre 10 -> 82
    assert respuesta["strategy"] == "modelo"
