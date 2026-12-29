package ec.edu.benjamincarrion.students.application;

import ec.edu.benjamincarrion.students.domain.Student;
import ec.edu.benjamincarrion.students.domain.StudentIdentification;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentRepository {

    List<Student> search(String term, boolean archived, int page, int pageSize);

    Optional<Student> findById(UUID id);

    boolean existsByIdentification(StudentIdentification identification, UUID exceptStudentId);

    Student save(Student student);
}
