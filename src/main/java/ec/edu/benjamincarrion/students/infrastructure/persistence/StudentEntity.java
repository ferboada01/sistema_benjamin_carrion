package ec.edu.benjamincarrion.students.infrastructure.persistence;

import ec.edu.benjamincarrion.students.domain.Student;
import ec.edu.benjamincarrion.students.domain.StudentIdentification;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "students")
public class StudentEntity {

    @Id
    private UUID id;

    @Column(name = "identification_type", nullable = false, length = 30)
    private String identificationType;

    @Column(name = "identification_country", nullable = false, length = 2)
    private String identificationCountry;

    @Column(name = "identification_value", nullable = false, length = 40)
    private String identificationValue;

    @Column(name = "first_name", nullable = false, length = 120)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 120)
    private String lastName;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(length = 254)
    private String email;

    @Column(length = 40)
    private String phone;

    private String address;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "archived_at")
    private Instant archivedAt;

    @Column(name = "archived_by_user_id")
    private UUID archivedBy;

    protected StudentEntity() {
    }

    public StudentEntity(Student student) {
        this.id = student.id();
        apply(student);
    }

    public void apply(Student student) {
        this.identificationType = student.identification().type();
        this.identificationCountry = student.identification().country();
        this.identificationValue = student.identification().value();
        this.firstName = student.firstName();
        this.lastName = student.lastName();
        this.birthDate = student.birthDate();
        this.email = student.email();
        this.phone = student.phone();
        this.address = student.address();
        this.archivedAt = student.archivedAt();
        this.archivedBy = student.archivedBy();
    }

    @PrePersist
    void beforeInsert() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void beforeUpdate() {
        updatedAt = Instant.now();
    }

    public Student toDomain() {
        return new Student(id,
                new StudentIdentification(identificationType, identificationCountry, identificationValue),
                firstName, lastName, birthDate, email, phone, address, archivedAt, archivedBy);
    }

    public UUID getId() {
        return id;
    }
}
