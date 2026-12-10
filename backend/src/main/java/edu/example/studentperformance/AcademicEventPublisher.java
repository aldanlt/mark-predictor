package edu.example.studentperformance;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * PATRÓN OBSERVER: el "sujeto" que avisa a los observadores.
 *
 * Guarda una lista de observadores y, cuando ocurre algo, se lo comunica a todos.
 * Quien publica un evento (EnrollmentService) no sabe qué observadores hay ni qué hacen.
 */
@Component
public class AcademicEventPublisher {

    private final List<AcademicEventObserver> observers = new ArrayList<>();

    /** Spring pasa automáticamente todas las clases que implementan AcademicEventObserver. */
    public AcademicEventPublisher(List<AcademicEventObserver> observers) {
        for (AcademicEventObserver observer : observers) {
            subscribe(observer);
        }
    }

    /** Registrar un observador nuevo. */
    public void subscribe(AcademicEventObserver observer) {
        observers.add(observer);
    }

    /** Avisar a todos los observadores del evento. */
    public void publish(AcademicEvent event) {
        for (AcademicEventObserver observer : observers) {
            observer.onEvent(event);
        }
    }
}
