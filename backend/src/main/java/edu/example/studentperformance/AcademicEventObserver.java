package edu.example.studentperformance;

/**
 * PATRÓN OBSERVER (P8 · HU-03): contrato común de los observadores.
 * Cualquier clase que quiera enterarse de los eventos académicos implementa esta interfaz.
 */
public interface AcademicEventObserver {

    void onEvent(AcademicEvent event);
}
