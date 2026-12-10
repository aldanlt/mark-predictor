package edu.example.studentperformance;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.LocalDateTime;

/** Notificación académica que se muestra al usuario (P8 · HU-03). */
@Entity
public class Notification extends BaseEntity {

    @Enumerated(EnumType.STRING)
    private EventType type;

    private int studentId;
    private String studentName;
    private String description;
    private String subject;
    private String course;
    private Double grade;
    private LocalDateTime createdAt;

    public EventType getType() { return type; }
    public void setType(EventType type) { this.type = type; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public Double getGrade() { return grade; }
    public void setGrade(Double grade) { this.grade = grade; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
