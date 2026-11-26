from html import escape


def generar_html(datos):
    """Devuelve el informe como una página HTML con una tabla."""
    filas = ""
    for r in sorted(datos.records, key=lambda r: r.academic_year):
        nota = "-" if r.score is None else r.score
        filas += (f"<tr><td>{escape(r.academic_year)}</td><td>{escape(r.name)}</td>"
                  f"<td>{r.study_hours}</td><td>{nota}</td></tr>\n")
    nombre = escape(datos.student.name)
    return f"""<!DOCTYPE html>
<html><head><meta charset="utf-8"><title>Informe de {nombre}</title></head>
<body>
<h1>Informe de {nombre}</h1>
<table border="1">
<tr><th>Curso</th><th>Asignatura</th><th>Horas</th><th>Nota</th></tr>
{filas}</table>
</body></html>
"""
