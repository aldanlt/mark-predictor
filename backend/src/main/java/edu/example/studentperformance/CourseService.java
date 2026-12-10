package edu.example.studentperformance;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/** Lógica de los cursos académicos: registrar, consultar, modificar y eliminar (P7 · HU-01). */
@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SubjectService subjectService;

    public CourseService(CourseRepository courseRepository, EnrollmentRepository enrollmentRepository,
                         SubjectService subjectService) {
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.subjectService = subjectService;
    }

    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    public Course findById(int id) {
        Course course = courseRepository.findById(id);
        if (course == null) {
            throw new NotFoundException("No existe el curso académico " + id);
        }
        return course;
    }

    public Course create(CourseRequest request) {
        return save(new Course(), request);
    }

    public Course update(int id, CourseRequest request) {
        return save(findById(id), request);
    }

    public void delete(int id) {
        Course course = findById(id);
        if (enrollmentRepository.existsByCourseId(id)) {
            throw new ConflictException("No se puede eliminar el curso " + course.getName()
                    + " porque tiene matrículas asociadas");
        }
        courseRepository.delete(id);
    }

    private Course save(Course course, CourseRequest request) {
        Course.checkData(request.name(), request.startDate(), request.endDate());   // reglas del curso

        // No se permiten dos cursos con el mismo nombre
        String name = request.name().trim();
        Course sameName = courseRepository.findByName(name);
        if (sameName != null && sameName.getId() != course.getId()) {
            throw new ConflictException("Ya existe el curso académico " + name);
        }

        List<Subject> subjects = new ArrayList<>();
        if (request.subjectIds() != null) {
            for (int subjectId : request.subjectIds()) {
                subjects.add(subjectService.findById(subjectId));
            }
        }

        course.setName(name);
        course.setStartDate(request.startDate());
        course.setEndDate(request.endDate());
        course.setSubjects(subjects);
        // Si el curso es nuevo se registra; si ya existía, se actualiza
        return course.getId() == 0 ? courseRepository.create(course) : courseRepository.update(course.getId(), course);
    }
}
