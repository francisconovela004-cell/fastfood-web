package fastfood.security;

import fastfood.service.FuncionarioService;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

/**
 * Substitui a chamada manual a LoginDAO.registar() que existia em
 * MainFrame após um login bem-sucedido no LoginDialog, e a migração de
 * password legada que estava dentro de FuncionarioDAO.authenticate().
 *
 * Reage a eventos do Spring Security em vez de ser chamado diretamente.
 */
@Component
public class AuthenticationEventListener {

    private final FuncionarioService funcionarioService;

    public AuthenticationEventListener(FuncionarioService funcionarioService) {
        this.funcionarioService = funcionarioService;
    }

    @EventListener
    public void onSuccess(AuthenticationSuccessEvent event) {
        String utilizador = event.getAuthentication().getName();

        // Migra password legada em texto plano, se aplicável.
        Object credentials = event.getAuthentication().getCredentials();
        if (credentials != null) {
            funcionarioService.migrarPasswordSeNecessario(utilizador, credentials.toString());
        }

        funcionarioService.findAll().stream()
                .filter(f -> f.getUtilizador().equals(utilizador))
                .findFirst()
                .ifPresent(funcionarioService::registarLogin);
    }
}
