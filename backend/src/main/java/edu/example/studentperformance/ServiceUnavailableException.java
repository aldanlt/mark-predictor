package edu.example.studentperformance;

/** Error 503 - un microservicio Python no responde. */
public class ServiceUnavailableException extends RuntimeException {

    public ServiceUnavailableException(String message) {
        super(message);
    }
}
