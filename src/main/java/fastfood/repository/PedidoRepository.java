package fastfood.repository;

import fastfood.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Substitui PedidoDAO (JDBC manual) por Spring Data JPA.
 * A transação atómica "inserir pedido + decrementar stock" agora vive
 * em PedidoService (anotada com @Transactional), não no repository.
 */
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findAllByOrderByIdDesc();

    @Query("SELECT p FROM Pedido p WHERE p.dataHora >= :inicio AND p.dataHora < :fim ORDER BY p.id DESC")
    List<Pedido> findByDia(@Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);

    @Query("SELECT p FROM Pedido p WHERE p.dataHora >= :inicio AND p.dataHora < :fim AND p.estado = :estado ORDER BY p.id DESC")
    List<Pedido> findByDiaAndEstado(@Param("inicio") LocalDateTime inicio,
                                     @Param("fim") LocalDateTime fim,
                                     @Param("estado") Pedido.Estado estado);

    default List<Pedido> findToday() {
        LocalDate hoje = LocalDate.now();
        return findByDia(hoje.atStartOfDay(), hoje.plusDays(1).atStartOfDay());
    }

    default List<Pedido> findTodayByEstado(String estado) {
        LocalDate hoje = LocalDate.now();
        if (estado == null || "Todos".equalsIgnoreCase(estado)) return findToday();
        return findByDiaAndEstado(hoje.atStartOfDay(), hoje.plusDays(1).atStartOfDay(), Pedido.fromString(estado));
    }

    @Query("SELECT COUNT(p), COALESCE(SUM(p.total), 0) FROM Pedido p WHERE p.estado <> 'CANCELADO'")
    List<Object[]> getStatsRaw();

    @Query("SELECT p.produto, SUM(p.total) AS receita FROM Pedido p " +
           "WHERE p.estado <> 'CANCELADO' GROUP BY p.produto ORDER BY receita DESC")
    List<Object[]> getReceitaPorProdutoRaw();

    @Query("SELECT HOUR(p.dataHora), SUM(p.total) FROM Pedido p " +
           "WHERE p.estado <> 'CANCELADO' GROUP BY HOUR(p.dataHora)")
    List<Object[]> getVendasPorHoraRaw();
}
