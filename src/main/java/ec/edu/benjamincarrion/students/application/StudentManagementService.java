package ec.edu.benjamincarrion.students.application;

import ec.edu.benjamincarrion.audit.AuditService;
import ec.edu.benjamincarrion.students.domain.Student;
import ec.edu.benjamincarrion.students.domain.StudentIdentification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class StudentManagementService {

    private final StudentRepository students;
    private final AuditService audit;

    public StudentManagementService(StudentRepository students, AuditService audit) {
        this.students = students;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public StudentSearchPage search(String term, boolean archived, int requestedPage) {
        int page = Math.max(0, requestedPage);
        int pageSize = 50;
        List<Student> results = students.search(term == null ? "" : term.strip(), archived, page, pageSize + 1);
        boolean hasNext = results.size() > pageSize;
        if (hasNext) {
            results = results.subList(0, pageSize);
        }
        return new StudentSearchPage(results, page, pageSize, hasNext);
    }

    @Transactional(readOnly = true)
    public Student get(UUID id) {
        return requireStudent(id);
    }

    @Transactional
    public Student register(
            String identificationType, String identificationCountry, String identificationValue,
            String firstName, String lastName, LocalDate birthDate, String email, String phone,
            String address, UUID actorId) {
        StudentIdentification identification = new StudentIdentification(
                identificationType, identificationCountry, identificationValue);
        ensureIdentificationAvailable(identification, null);
        Student student = Student.register(identification, firstName, lastName,
                birthDate, email, phone, address);
        Student saved = students.save(student);
        audit.record(actorId, "STUDENT_CREATED", "STUDENT", saved.id());
        return saved;
    }

    @Transactional
    public Student update(
            UUID id, String identificationType, String identificationCountry, String identificationValue,
            String firstName, String lastName, LocalDate birthDate, String email, String phone,
            String address, UUID actorId) {
        Student current = requireStudent(id);
        if (current.isArchived()) {
            throw new IllegalStateException("Restaure el expediente antes de modificarlo.");
        }
        StudentIdentification identification = new StudentIdentification(
                identificationType, identificationCountry, identificationValue);
        ensureIdentificationAvailable(identification, id);
        Student updated = current.update(identification, firstName, lastName,
                birthDate, email, phone, address);
        Student saved = students.save(updated);
        audit.record(actorId, "STUDENT_UPDATED", "STUDENT", saved.id());
        return saved;
    }

    @Transactional
    public void archive(UUID id, UUID actorId) {
        Student current = requireStudent(id);
        if (!current.isArchived()) {
            students.save(current.archive(actorId, Instant.now()));
            audit.record(actorId, "STUDENT_ARCHIVED", "STUDENT", id);
        }
    }

    @Transactional
    public void restore(UUID id, UUID actorId) {
        Student current = requireStudent(id);
        if (current.isArchived()) {
            students.save(current.restore());
            audit.record(actorId, "STUDENT_RESTORED", "STUDENT", id);
        }
    }

    private Student requireStudent(UUID id) {
        return students.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el expediente solicitado."));
    }

    private void ensureIdentificationAvailable(StudentIdentification identification, UUID exceptStudentId) {
        if (students.existsByIdentification(identification, exceptStudentId)) {
            throw new DuplicateStudentIdentificationException();
        }
    }
}
