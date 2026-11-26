package es.uvigo.markpredictor.service;

import es.uvigo.markpredictor.exception.BadRequestException;
import es.uvigo.markpredictor.exception.ConflictException;
import es.uvigo.markpredictor.exception.NotFoundException;
import es.uvigo.markpredictor.model.Profesor;
import es.uvigo.markpredictor.repository.ProfesorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfesorService {

    private final ProfesorRepository profesorRepository;

    public ProfesorService(ProfesorRepository profesorRepository) {
        this.profesorRepository = profesorRepository;
    }

    public List<Profesor> findAll() {
        return profesorRepository.findAll();
    }

    public Profesor findById(Long id) {
        return profesorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No existe el profesor " + id));
    }

    public Profesor create(Profesor profesor) {
        if (profesor.getNombre() == null || profesor.getNombre().isBlank()) {
            throw new BadRequestException("El nombre del profesor es obligatorio");
        }
        if (profesor.getEmail() == null || !profesor.getEmail().contains("@")) {
            throw new BadRequestException("El email no es válido");
        }
        if (profesorRepository.findByEmail(profesor.getEmail()).isPresent()) {
            throw new ConflictException("Ya existe un profesor con el email " + profesor.getEmail());
        }
        return profesorRepository.save(profesor);
    }

    public void delete(Long id) {
        findById(id);   // 404 si no existe
        profesorRepository.deleteById(id);
    }
}
