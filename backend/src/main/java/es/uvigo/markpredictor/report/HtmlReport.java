package es.uvigo.markpredictor.report;

import java.util.List;

public class HtmlReport extends AcademicReport {

    public HtmlReport(Long studentId, String studentName, List<EnrollmentRecord> enrollments) {
        super(studentId, studentName, enrollments);
    }

    @Override
    public String getFormat() {
        return "html";
    }

    @Override
    public String getContentType() {
        return "text/html; charset=UTF-8";
    }
}
