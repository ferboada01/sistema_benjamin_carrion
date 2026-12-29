package ec.edu.benjamincarrion.students.web;

import ec.edu.benjamincarrion.identity.AuthenticatedUser;
import ec.edu.benjamincarrion.students.application.DuplicateStudentIdentificationException;
import ec.edu.benjamincarrion.students.application.StudentManagementService;
import ec.edu.benjamincarrion.students.domain.Student;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/admin/students")
public class StudentController {

    private final StudentManagementService students;

    public StudentController(StudentManagementService students) {
        this.students = students;
    }

    @GetMapping
    public String list(String q, Boolean archived, @RequestParam(defaultValue = "0") int page, Model model) {
        boolean showArchived = Boolean.TRUE.equals(archived);
        var result = students.search(q, showArchived, page);
        model.addAttribute("students", result.students());
        model.addAttribute("studentPage", result);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("archived", showArchived);
        return "admin/students/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new StudentForm());
        model.addAttribute("editing", false);
        return "admin/students/form";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable UUID id, Model model) {
        model.addAttribute("student", students.get(id));
        return "admin/students/detail";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("form") StudentForm form,
            BindingResult binding,
            Model model,
            @AuthenticationPrincipal AuthenticatedUser user,
            RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            model.addAttribute("editing", false);
            return "admin/students/form";
        }
        try {
            students.register(form.getIdentificationType(), form.getIdentificationCountry(),
                    form.getIdentificationValue(), form.getFirstName(), form.getLastName(),
                    form.getBirthDate(), form.getEmail(), form.getPhone(), form.getAddress(), user.id());
        } catch (DuplicateStudentIdentificationException exception) {
            binding.rejectValue("identificationValue", "student.identification.duplicate", exception.getMessage());
            model.addAttribute("editing", false);
            return "admin/students/form";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("formError", exception.getMessage());
            model.addAttribute("editing", false);
            return "admin/students/form";
        }
        redirect.addFlashAttribute("success", "Expediente registrado.");
        return "redirect:/admin/students";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable UUID id, Model model) {
        Student student = students.get(id);
        if (student.isArchived()) {
            throw new IllegalArgumentException("Restaure el expediente antes de editarlo.");
        }
        model.addAttribute("form", StudentForm.from(student));
        model.addAttribute("studentId", id);
        model.addAttribute("editing", true);
        return "admin/students/form";
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable UUID id,
            @Valid @ModelAttribute("form") StudentForm form,
            BindingResult binding,
            Model model,
            @AuthenticationPrincipal AuthenticatedUser user,
            RedirectAttributes redirect) {
        if (binding.hasErrors()) {
            model.addAttribute("studentId", id);
            model.addAttribute("editing", true);
            return "admin/students/form";
        }
        try {
            students.update(id, form.getIdentificationType(), form.getIdentificationCountry(),
                    form.getIdentificationValue(), form.getFirstName(), form.getLastName(),
                    form.getBirthDate(), form.getEmail(), form.getPhone(), form.getAddress(), user.id());
        } catch (DuplicateStudentIdentificationException exception) {
            binding.rejectValue("identificationValue", "student.identification.duplicate", exception.getMessage());
            model.addAttribute("studentId", id);
            model.addAttribute("editing", true);
            return "admin/students/form";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("formError", exception.getMessage());
            model.addAttribute("studentId", id);
            model.addAttribute("editing", true);
            return "admin/students/form";
        } catch (IllegalStateException exception) {
            model.addAttribute("formError", exception.getMessage());
            model.addAttribute("studentId", id);
            model.addAttribute("editing", true);
            return "admin/students/form";
        }
        redirect.addFlashAttribute("success", "Expediente actualizado.");
        return "redirect:/admin/students";
    }

    @PostMapping("/{id}/archive")
    public String archive(@PathVariable UUID id,
                          @AuthenticationPrincipal AuthenticatedUser user,
                          RedirectAttributes redirect) {
        students.archive(id, user.id());
        redirect.addFlashAttribute("success", "Expediente archivado; se conserva su historial.");
        return "redirect:/admin/students";
    }

    @PostMapping("/{id}/restore")
    public String restore(@PathVariable UUID id,
                          @AuthenticationPrincipal AuthenticatedUser user,
                          RedirectAttributes redirect) {
        students.restore(id, user.id());
        redirect.addFlashAttribute("success", "Expediente restaurado.");
        return "redirect:/admin/students?archived=true";
    }
}
