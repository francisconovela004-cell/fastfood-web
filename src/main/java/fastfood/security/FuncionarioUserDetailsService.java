package fastfood.security;

import fastfood.model.Funcionario;
import fastfood.repository.FuncionarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Liga o Spring Security ao FuncionarioRepository.
 *
 * Substitui FuncionarioDAO.authenticate() do desktop. A verificação da
 * password é feita por LegacyPasswordEncoder (via PasswordUtil); a
 * migração de hashes legados em texto plano acontece depois, em
 * AuthenticationEventListener, reagindo ao evento de login bem-sucedido.
 */
@Service
public class FuncionarioUserDetailsService implements UserDetailsService {

    private final FuncionarioRepository funcionarioRepository;

    public FuncionarioUserDetailsService(FuncionarioRepository funcionarioRepository) {
        this.funcionarioRepository = funcionarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String utilizador) throws UsernameNotFoundException {
        Funcionario f = funcionarioRepository.findByUtilizadorAndActivoTrue(utilizador)
                .orElseThrow(() -> new UsernameNotFoundException("Utilizador não encontrado: " + utilizador));

        return new User(
                f.getUtilizador(),
                f.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + f.getPerfil().toUpperCase()))
        );
    }
}
