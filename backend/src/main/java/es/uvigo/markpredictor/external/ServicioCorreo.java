package es.uvigo.markpredictor.external;

/** Servicio de correo que nos dan hecho. Simula el envío escribiendo en la consola. */
public class ServicioCorreo {

    /** Devuelve true si el correo se ha "enviado". */
    public boolean enviarCorreo(String destinatario, String asunto, String cuerpo) {
        System.out.println("CORREO para " + destinatario + " | " + asunto + " | " + cuerpo);
        return true;
    }
}
