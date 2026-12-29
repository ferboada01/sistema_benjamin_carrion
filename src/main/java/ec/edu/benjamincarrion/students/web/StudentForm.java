package ec.edu.benjamincarrion.students.web;

import ec.edu.benjamincarrion.students.domain.Student;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class StudentForm {

    @NotBlank
    @Size(max = 30)
    private String identificationType;

    @NotBlank
    @Size(min = 2, max = 2)
    private String identificationCountry = "EC";

    @NotBlank
    @Size(max = 40)
    private String identificationValue;

    @NotBlank
    @Size(max = 120)
    private String firstName;

    @NotBlank
    @Size(max = 120)
    private String lastName;

    private LocalDate birthDate;

    @Email
    @Size(max = 254)
    private String email;

    @Size(max = 40)
    private String phone;

    @Size(max = 5000)
    private String address;

    public static StudentForm from(Student student) {
        StudentForm form = new StudentForm();
        form.identificationType = student.identification().type();
        form.identificationCountry = student.identification().country();
        form.identificationValue = student.identification().value();
        form.firstName = student.firstName();
        form.lastName = student.lastName();
        form.birthDate = student.birthDate();
        form.email = student.email();
        form.phone = student.phone();
        form.address = student.address();
        return form;
    }

    public String getIdentificationType() { return identificationType; }
    public void setIdentificationType(String value) { identificationType = value; }
    public String getIdentificationCountry() { return identificationCountry; }
    public void setIdentificationCountry(String value) { identificationCountry = value; }
    public String getIdentificationValue() { return identificationValue; }
    public void setIdentificationValue(String value) { identificationValue = value; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String value) { firstName = value; }
    public String getLastName() { return lastName; }
    public void setLastName(String value) { lastName = value; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate value) { birthDate = value; }
    public String getEmail() { return email; }
    public void setEmail(String value) { email = value; }
    public String getPhone() { return phone; }
    public void setPhone(String value) { phone = value; }
    public String getAddress() { return address; }
    public void setAddress(String value) { address = value; }
}
