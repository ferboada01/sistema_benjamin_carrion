package ec.edu.benjamincarrion.students.application;

public class DuplicateStudentIdentificationException extends RuntimeException {

    public DuplicateStudentIdentificationException() {
        super("Ya existe un estudiante con esa identificación.");
    }
}
