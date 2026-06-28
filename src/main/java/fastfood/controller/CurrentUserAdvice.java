package fastfood.controller;

import fastfood.model.Funcionario;
import fastfood.repository.FuncionarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Substitui SessionManager.java do desktop, que guardava o utilizador
 * autenticado num campo estático global — inadequado para uma app web
 * multi-utilizador, onde cada sessão de browser tem o seu próprio
 * utilizador (gerido pelo Spring Security).
 *
 * Este advice injeta o Funcionario atual em todas as views Thymeleaf
 * como "utilizadorAtual", para mostrar nome/perfil no cabeçalho e
 * controlar visibilidade de menus (ex: "Funcionários" só para admin).
 */
@ControllerAdvice
public class CurrentUserAdvice {

    private final FuncionarioRepository funcionarioRepository;

    public CurrentUserAdvice(FuncionarioRepository funcionarioRepository) {
        this.funcionarioRepository = funcionarioRepository;
    }

    @ModelAttribute("utilizadorAtual")
    public Funcionario utilizadorAtual(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            return null;
        }
        return funcionarioRepository.findByUtilizador(authentication.getName()).orElse(null);
    }
}
