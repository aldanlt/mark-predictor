package edu.example.studentperformance;

import java.util.List;

public class JsonReport extends AcademicReport {

    public JsonReport(int studentId, String studentName, List<EnrollmentRecord> enrollments) {
        super(studentId, studentName, enrollments);
    }

    @Override
    public String getFormat() {
        return "json";
    }

    @Override
    public String getContentType() {
        return "application/json; charset=UTF-8";
    }
}
