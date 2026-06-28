package fastfood.repository;

import fastfood.model.Funcionario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Substitui FuncionarioDAO (JDBC manual) por Spring Data JPA.
 * A lógica de autenticação/migração de password vive agora em
 * FuncionarioService + PasswordUtil (reaproveitado tal qual do desktop).
 */
public interface FuncionarioRepository extends JpaRepository<Funcionario, Integer> {

    Optional<Funcionario> findByUtilizadorAndActivoTrue(String utilizador);

    Optional<Funcionario> findByUtilizador(String utilizador);

    List<Funcionario> findAllByOrderByNome();

    boolean existsByUtilizador(String utilizador);
}
