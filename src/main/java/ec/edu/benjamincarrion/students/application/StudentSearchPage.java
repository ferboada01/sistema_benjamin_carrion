package ec.edu.benjamincarrion.students.application;

import ec.edu.benjamincarrion.students.domain.Student;

import java.util.List;

public record StudentSearchPage(List<Student> students, int page, int pageSize, boolean hasNext) {

    public StudentSearchPage {
        students = List.copyOf(students);
    }
}
