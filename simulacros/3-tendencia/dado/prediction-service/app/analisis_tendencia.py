"""Análisis de tendencias de otra empresa. NO SE PUEDE MODIFICAR."""


class AnalizadorTendencia:

    def proyectar(self, porcentajes):
        """Calcula el siguiente valor de una serie con una recta de regresión.

        porcentajes: lista de valores de 0 a 100, del más antiguo al más reciente.
        Lanza ValueError si hay menos de dos. El resultado puede salirse de 0-100.
        """
        n = len(porcentajes)
        if n < 2:
            raise ValueError("Hacen falta al menos dos valores")
        media_x = (n - 1) / 2
        media_y = sum(porcentajes) / n
        arriba = sum((x - media_x) * (y - media_y) for x, y in enumerate(porcentajes))
        abajo = sum((x - media_x) ** 2 for x in range(n))
        return media_y + arriba / abajo * (n - media_x)
