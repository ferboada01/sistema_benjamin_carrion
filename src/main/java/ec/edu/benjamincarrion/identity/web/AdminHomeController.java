package ec.edu.benjamincarrion.identity.web;

import ec.edu.benjamincarrion.identity.infrastructure.security.DatabaseUserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminHomeController {

    @GetMapping("/")
    public String root() {
        return "redirect:/admin";
    }

    @GetMapping("/admin")
    public String dashboard(@AuthenticationPrincipal DatabaseUserPrincipal user, Model model) {
        if (user.mustChangePassword()) {
            return "redirect:/admin/account/password";
        }
        model.addAttribute("username", user.getUsername());
        return "admin/index";
    }
}
