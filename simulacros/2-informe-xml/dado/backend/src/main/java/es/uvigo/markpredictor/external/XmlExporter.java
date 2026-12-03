package es.uvigo.markpredictor.external;

/**
 * Generador de XML de otra empresa. NO SE PUEDE MODIFICAR.
 * Uso: begin(...), después row(...) tantas veces como haga falta y, al final, end().
 */
public final class XmlExporter {

    private final StringBuilder xml = new StringBuilder();

    /** Empieza el documento. */
    public void begin(String owner) {
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<report owner=\"").append(escape(owner)).append("\">\n");
    }

    /**
     * Añade un elemento con atributos: row("a", {"x", "y"}, {"1", "2"}) escribe {@code <a x="1" y="2"/>}.
     * Los dos arrays tienen que medir lo mismo y no pueden contener null.
     */
    public void row(String element, String[] names, String[] values) {
        if (names.length != values.length) {
            throw new IllegalArgumentException("names and values must have the same length");
        }
        xml.append("  <").append(element);
        for (int i = 0; i < names.length; i++) {
            xml.append(' ').append(names[i]).append("=\"").append(escape(values[i])).append('"');
        }
        xml.append("/>\n");
    }

    /** Termina el documento y lo devuelve. */
    public String end() {
        return xml.append("</report>\n").toString();
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace("\"", "&quot;");
    }
}
