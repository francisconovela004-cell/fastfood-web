package fastfood.repository;

import fastfood.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Substitui ProdutoDAO (JDBC manual) por Spring Data JPA.
 * Spring Data gera o CRUD básico automaticamente; só as queries
 * específicas do domínio são declaradas abaixo.
 */
public interface ProdutoRepository extends JpaRepository<Produto, Integer> {

    List<Produto> findAllByActivoTrueOrderByNome();

    List<Produto> findAllByOrderByNome();

    List<Produto> findAllByStockLessThanEqualAndActivoTrue(int stockMinimo);

    /**
     * Decrementa stock de forma atómica, só se houver stock suficiente.
     * Equivalente a ProdutoDAO.decrementStock(), mas via JPQL + condição
     * na própria query (UPDATE ... WHERE stock >= ?), que garante
     * atomicidade ao nível da base de dados mesmo sob concorrência.
     * Retorna o número de linhas afetadas: 0 significa "stock insuficiente".
     */
    @Modifying
    @Query("UPDATE Produto p SET p.stock = p.stock - :qtd WHERE p.id = :id AND p.stock >= :qtd")
    int decrementStock(@Param("id") Integer id, @Param("qtd") int qtd);
}
