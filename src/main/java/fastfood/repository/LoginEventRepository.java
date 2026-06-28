package fastfood.repository;

import fastfood.model.LoginEvent;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Substitui LoginDAO (JDBC manual) por Spring Data JPA.
 */
public interface LoginEventRepository extends JpaRepository<LoginEvent, Integer> {

    List<LoginEvent> findAllByOrderByIdDesc(Pageable pageable);
}
