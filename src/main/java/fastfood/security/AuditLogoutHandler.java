package fastfood.security;

import fastfood.service.FuncionarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;

/**
 * Substitui a chamada manual a loginDAO.registar(..., "Saida") que existia
 * em MainFrame.confirmAndExit() do desktop.
 */
@Component
public class AuditLogoutHandler implements LogoutHandler {

    private final FuncionarioService funcionarioService;

    public AuditLogoutHandler(FuncionarioService funcionarioService) {
        this.funcionarioService = funcionarioService;
    }

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        if (authentication == null) return;
        funcionarioService.findAll().stream()
                .filter(f -> f.getUtilizador().equals(authentication.getName()))
                .findFirst()
                .ifPresent(funcionarioService::registarLogout);
    }
}
