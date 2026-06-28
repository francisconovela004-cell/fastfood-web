package fastfood.service;

import fastfood.model.Funcionario;
import fastfood.model.LoginEvent;
import fastfood.repository.FuncionarioRepository;
import fastfood.repository.LoginEventRepository;
import fastfood.security.PasswordUtil;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Substitui FuncionarioDAO.java + LoginDAO.java do desktop.
 *
 * A autenticação em si (comparar password) é feita pelo Spring Security
 * via LegacyPasswordEncoder; este serviço cobre o resto da lógica de
 * negócio que estava no DAO: migração de passwords legadas em texto
 * plano, registo de auditoria de login/logout e a regra "não podes
 * apagar a tua própria conta".
 */
@Service
public class FuncionarioService {

    private final FuncionarioRepository funcionarioRepository;
    private final LoginEventRepository loginEventRepository;

    public FuncionarioService(FuncionarioRepository funcionarioRepository,
                               LoginEventRepository loginEventRepository) {
        this.funcionarioRepository = funcionarioRepository;
        this.loginEventRepository = loginEventRepository;
    }

    /**
     * Chamado após um login bem-sucedido (ver AuthenticationSuccessHandler).
     * Migra a password para o formato com hash se ainda estiver em texto
     * plano — equivalente à migração feita dentro de FuncionarioDAO.authenticate().
     */
    @Transactional
    public void migrarPasswordSeNecessario(String utilizador, String plainPassword) {
        funcionarioRepository.findByUtilizador(utilizador).ifPresent(f -> {
            if (PasswordUtil.isLegacyPlainText(f.getPassword())) {
                f.setPassword(PasswordUtil.hashPassword(plainPassword));
                funcionarioRepository.save(f);
            }
        });
    }

    public void registarLogin(Funcionario f) {
        loginEventRepository.save(new LoginEvent(f.getId(), f.getNome(), "LOGIN"));
    }

    public void registarLogout(Funcionario f) {
        loginEventRepository.save(new LoginEvent(f.getId(), f.getNome(), "LOGOUT"));
    }

    public List<LoginEvent> findRecentLogins(int limit) {
        return loginEventRepository.findAllByOrderByIdDesc(PageRequest.of(0, limit));
    }

    public List<Funcionario> findAll() {
        return funcionarioRepository.findAllByOrderByNome();
    }

    public Optional<Funcionario> findById(int id) {
        return funcionarioRepository.findById(id);
    }

    @Transactional
    public Funcionario criar(Funcionario f, String plainPassword) {
        f.setPassword(PasswordUtil.hashPassword(plainPassword));
        return funcionarioRepository.save(f);
    }

    /**
     * Equivalente a FuncionarioDAO.deleteById(): bloqueia a auto-eliminação
     * do utilizador atualmente autenticado.
     */
    @Transactional
    public void deleteById(int id, Funcionario utilizadorAtual) {
        if (utilizadorAtual != null && utilizadorAtual.getId() != null
                && utilizadorAtual.getId() == id) {
            throw new IllegalStateException("Não podes apagar a tua própria conta enquanto autenticado.");
        }
        funcionarioRepository.deleteById(id);
    }
}
