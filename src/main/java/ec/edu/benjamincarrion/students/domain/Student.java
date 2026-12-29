package ec.edu.benjamincarrion.students.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record Student(
        UUID id,
        StudentIdentification identification,
        String firstName,
        String lastName,
        LocalDate birthDate,
        String email,
        String phone,
        String address,
        Instant archivedAt,
        UUID archivedBy) {

    public Student {
        if (id == null) {
            throw new IllegalArgumentException("El identificador interno es obligatorio.");
        }
        if (identification == null) {
            throw new IllegalArgumentException("La identificación es obligatoria.");
        }
        firstName = requiredName(firstName, "Los nombres son obligatorios.");
        lastName = requiredName(lastName, "Los apellidos son obligatorios.");
        email = optionalTrim(email);
        phone = optionalTrim(phone);
        address = optionalTrim(address);
        if ((archivedAt == null) != (archivedBy == null)) {
            throw new IllegalArgumentException("Un expediente archivado debe registrar fecha y usuario.");
        }
        if (birthDate != null && birthDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede estar en el futuro.");
        }
    }

    public static Student register(
            StudentIdentification identification,
            String firstName,
            String lastName,
            LocalDate birthDate,
            String email,
            String phone,
            String address) {
        return new Student(UUID.randomUUID(), identification, firstName, lastName,
                birthDate, email, phone, address, null, null);
    }

    public Student update(
            StudentIdentification newIdentification,
            String newFirstName,
            String newLastName,
            LocalDate newBirthDate,
            String newEmail,
            String newPhone,
            String newAddress) {
        return new Student(id, newIdentification, newFirstName, newLastName,
                newBirthDate, newEmail, newPhone, newAddress, archivedAt, archivedBy);
    }

    public Student archive(UUID actorId, Instant occurredAt) {
        if (archivedAt != null) {
            return this;
        }
        return new Student(id, identification, firstName, lastName, birthDate,
                email, phone, address, occurredAt, actorId);
    }

    public Student restore() {
        if (archivedAt == null) {
            return this;
        }
        return new Student(id, identification, firstName, lastName,
                birthDate, email, phone, address, null, null);
    }

    public boolean isArchived() {
        return archivedAt != null;
    }

    private static String requiredName(String value, String message) {
        String normalized = optionalTrim(value);
        if (normalized == null) {
            throw new IllegalArgumentException(message);
        }
        return normalized;
    }

    private static String optionalTrim(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.strip();
    }
}
