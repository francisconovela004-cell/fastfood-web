package fastfood.service;

import fastfood.model.Produto;
import fastfood.repository.ProdutoRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.logging.Logger;

/**
 * Substitui StockService.java do desktop.
 *
 * O ScheduledExecutorService manual foi substituído por @Scheduled do
 * Spring (precisa de @EnableScheduling na classe principal). O Semaphore
 * que evitava verificações sobrepostas foi mantido — mesma proteção.
 *
 * Em vez de chamar listeners Swing, notifica via WebSocket (NotificationService),
 * mantendo o mesmo conteúdo de alerta (uma notificação por produto com stock baixo).
 */
@Service
public class StockService {

    private static final Logger LOG = Logger.getLogger(StockService.class.getName());
    private static final int STOCK_MIN_ALERT = 5;
    private static final int SEMAPHORE_PERMITS = 2;

    private final ProdutoRepository produtoRepository;
    private final NotificationService notificationService;
    private final Semaphore semaphore = new Semaphore(SEMAPHORE_PERMITS);

    public StockService(ProdutoRepository produtoRepository, NotificationService notificationService) {
        this.produtoRepository = produtoRepository;
        this.notificationService = notificationService;
    }

    /** Equivalente ao scheduleAtFixedRate(5s inicial, depois cada 60s). */
    @Scheduled(initialDelay = 5_000, fixedDelay = 60_000)
    public void checkLowStock() {
        if (!semaphore.tryAcquire()) {
            LOG.fine("Stock check skipped — already running.");
            return;
        }
        try {
            List<Produto> lowStock = produtoRepository.findAllByStockLessThanEqualAndActivoTrue(STOCK_MIN_ALERT);
            for (Produto p : lowStock) {
                notificationService.notificarStockBaixo(p);
            }
        } catch (Exception e) {
            LOG.warning("Erro ao verificar stock: " + e.getMessage());
        } finally {
            semaphore.release();
        }
    }
}
