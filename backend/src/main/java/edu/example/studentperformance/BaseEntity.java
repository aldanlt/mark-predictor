package edu.example.studentperformance;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

/** Lo que tienen en común todas las tablas: un id numérico que pone MySQL. */
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;   // 0 = todavía sin guardar

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
}
