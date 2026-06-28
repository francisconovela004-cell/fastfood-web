package fastfood.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Substitui LoginDialog.java do desktop. A autenticação real é tratada
 * pelo Spring Security (ver SecurityConfig) — este controller só serve
 * a página do formulário.
 */
@Controller
public class LoginController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
