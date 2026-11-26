class ModeloRegresion:
    """Modelo de predicción de otra empresa. NO se puede modificar."""

    def __init__(self):
        self.pesos = [0.15, 0.03, 0.4]   # horas, asistencia, nota previa

    def predict(self, x):
        """x = [horas, asistencia, nota_previa]. Devuelve la nota esperada SOBRE 10."""
        nota = 0
        for peso, valor in zip(self.pesos, x):
            nota += peso * valor
        return min(nota, 10.0)
