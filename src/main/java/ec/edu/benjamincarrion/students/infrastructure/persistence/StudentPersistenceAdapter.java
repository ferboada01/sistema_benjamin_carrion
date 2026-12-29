package ec.edu.benjamincarrion.students.infrastructure.persistence;

import ec.edu.benjamincarrion.students.application.StudentRepository;
import ec.edu.benjamincarrion.students.application.DuplicateStudentIdentificationException;
import ec.edu.benjamincarrion.students.domain.Student;
import ec.edu.benjamincarrion.students.domain.StudentIdentification;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class StudentPersistenceAdapter implements StudentRepository {

    private final StudentJpaRepository repository;

    public StudentPersistenceAdapter(StudentJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Student> search(String term, boolean archived, int page, int pageSize) {
        return repository.search("%" + term + "%", archived,
                        PageRequest.of(page, pageSize, Sort.by("lastName").ascending().and(Sort.by("firstName").ascending())))
                .stream()
                .map(StudentEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<Student> findById(UUID id) {
        return repository.findById(id).map(StudentEntity::toDomain);
    }

    @Override
    public boolean existsByIdentification(StudentIdentification identification, UUID exceptStudentId) {
        return repository.findByIdentificationTypeAndIdentificationCountryAndIdentificationValue(
                        identification.type(), identification.country(), identification.value())
                .map(existing -> !existing.getId().equals(exceptStudentId))
                .orElse(false);
    }

    @Override
    public Student save(Student student) {
        StudentEntity entity = repository.findById(student.id()).orElseGet(() -> new StudentEntity(student));
        entity.apply(student);
        try {
            return repository.saveAndFlush(entity).toDomain();
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateStudentIdentificationException();
        }
    }
}
