package ec.edu.benjamincarrion.identity.web;

import ec.edu.benjamincarrion.identity.application.AdminPasswordService;
import ec.edu.benjamincarrion.identity.infrastructure.security.DatabaseUserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.nio.charset.StandardCharsets;

@Controller
public class PasswordChangeController {

    private final AdminPasswordService passwords;

    public PasswordChangeController(AdminPasswordService passwords) {
        this.passwords = passwords;
    }

    @GetMapping("/admin/account/password")
    public String form(@AuthenticationPrincipal DatabaseUserPrincipal user, Model model) {
        model.addAttribute("form", new PasswordChangeForm());
        model.addAttribute("mustChange", user.mustChangePassword());
        return "admin/password";
    }

    @PostMapping("/admin/account/password")
    public String change(
            @AuthenticationPrincipal DatabaseUserPrincipal user,
            @Valid @ModelAttribute("form") PasswordChangeForm form,
            BindingResult binding,
            Model model,
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) {
        if (form.getNewPassword() != null && form.getConfirmPassword() != null &&
                !form.getNewPassword().equals(form.getConfirmPassword())) {
            binding.rejectValue("confirmPassword", "password.mismatch", "Las contraseñas nuevas no coinciden.");
        }
        if (form.getNewPassword() != null &&
                form.getNewPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            binding.rejectValue("newPassword", "password.tooLong", "La contraseña no puede superar 72 bytes UTF-8.");
        }
        if (binding.hasErrors()) {
            model.addAttribute("mustChange", user.mustChangePassword());
            return "admin/password";
        }
        if (!passwords.changePassword(user.id(), form.getCurrentPassword(), form.getNewPassword())) {
            binding.rejectValue("currentPassword", "password.invalid", "La contraseña actual no es correcta.");
            model.addAttribute("mustChange", user.mustChangePassword());
            return "admin/password";
        }

        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return "redirect:/login?password-changed";
    }
}
