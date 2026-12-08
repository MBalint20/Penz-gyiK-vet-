package hu.molnarbalint.szakdolgozat.auth;

import hu.molnarbalint.szakdolgozat.user.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
@Controller
public class AuthController {
    private final UserService userService;


    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registerPage(){
        return "redirect:/";
    }

    @PostMapping("/register")
    public String registerSubmit(@ModelAttribute("form") RegisterForm form) {
        try {
            userService.register(form.getName(), form.getUsername(), form.getEmail(), form.getPassword());
            return "redirect:/?registered=true";
        } catch (IllegalArgumentException ex) {
            String msg = ex.getMessage();
            if (msg != null && msg.contains("felhasználónév")) {
                return "redirect:/?regError=username";
            } else if (msg != null && msg.contains("email")) {
                return "redirect:/?regError=email";
            }
            return "redirect:/?regError=true";
        } catch (Exception ex) {
            return "redirect:/?regError=true";
        }
    }
}
