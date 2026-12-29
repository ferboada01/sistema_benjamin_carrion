package ec.edu.benjamincarrion.students.domain;

import java.util.Locale;

public record StudentIdentification(String type, String country, String value) {

    public StudentIdentification {
        type = normalize(type, "El tipo de identificación es obligatorio.");
        country = normalize(country, "El país de identificación es obligatorio.");
        value = normalize(value, "El número de identificación es obligatorio.");
        if (country.length() != 2) {
            throw new IllegalArgumentException("El país de identificación debe ser un código de dos letras.");
        }
    }

    private static String normalize(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.strip().toUpperCase(Locale.ROOT);
    }
}
