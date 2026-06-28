package fastfood.service;

import fastfood.model.CartItem;
import fastfood.model.Pedido;
import fastfood.model.Produto;
import fastfood.repository.PedidoRepository;
import fastfood.repository.ProdutoRepository;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

/**
 * Substitui PedidoService.java do desktop — mesma arquitetura
 * Producer/Consumer com fila em memória, agora notificando via
 * WebSocket (NotificationService) em vez de callbacks Swing.
 *
 * - O controller chama submitOrder(), que apenas enfileira (não bloqueia).
 * - Uma thread de fundo consome a fila e persiste cada pedido dentro de
 *   uma transação real (inserirPedidoComStock), commitando ou revertendo
 *   tudo de uma vez — exatamente como na versão desktop.
 * - Ao concluir, notifica os browsers ligados via WebSocket.
 */
@Service
public class PedidoService {

    private static final Logger LOG = Logger.getLogger(PedidoService.class.getName());
    private static final AtomicInteger ID_GEN = new AtomicInteger(0);
    private static final int THREAD_POOL_SIZE = 4;
    private static final int QUEUE_CAPACITY = 50;
    private static final int STOCK_MIN_ALERT = 5;

    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;
    private final NotificationService notificationService;

    private final ExecutorService workerPool;
    private final BlockingQueue<OrderRequest> fila;
    private final AtomicInteger totalProcessados = new AtomicInteger(0);
    private final AtomicBoolean running = new AtomicBoolean(true);

    public PedidoService(PedidoRepository pedidoRepository,
                          ProdutoRepository produtoRepository,
                          NotificationService notificationService) {
        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
        this.notificationService = notificationService;
        this.workerPool = Executors.newFixedThreadPool(THREAD_POOL_SIZE, r -> {
            Thread t = new Thread(r, "PedidoWorker");
            t.setDaemon(true);
            return t;
        });
        this.fila = new LinkedBlockingQueue<>(QUEUE_CAPACITY);
        startWorker();
    }

    // ── API pública ──────────────────────────────────────────────────────────

    /**
     * Submete um pedido à fila de processamento. Não bloqueia (retorna em
     * até ~2s no pior caso).
     * @return true se aceite na fila, false se rejeitado (carrinho vazio,
     *         fila cheia ou produto desconhecido).
     */
    public OrderSubmitResult submitOrder(String cliente, List<CartItem> items) {
        if (items == null || items.isEmpty()) {
            return OrderSubmitResult.rejected("Carrinho vazio");
        }

        for (CartItem item : items) {
            if (!produtoRepository.findAllByActivoTrueOrderByNome().stream()
                    .anyMatch(p -> p.getNome().equals(item.getProduto()))) {
                return OrderSubmitResult.rejected("Produto desconhecido ou inactivo: " + item.getProduto());
            }
        }

        OrderRequest req = new OrderRequest(cliente, items);
        try {
            boolean offered = fila.offer(req, 2, TimeUnit.SECONDS);
            if (!offered) {
                return OrderSubmitResult.rejected("Fila cheia — tenta novamente");
            }
            notificationService.notificarStatus("Pedido #" + req.id + " na fila");
            return OrderSubmitResult.accepted(req.id);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return OrderSubmitResult.rejected("Interrompido");
        }
    }

    public int getTotalProcessados() { return totalProcessados.get(); }

    @PreDestroy
    public void shutdown() {
        running.set(false);
        workerPool.shutdown();
        try {
            if (!workerPool.awaitTermination(5, TimeUnit.SECONDS)) {
                workerPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            workerPool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    // ── Worker interno ───────────────────────────────────────────────────────

    private void startWorker() {
        workerPool.submit(() -> {
            Thread.currentThread().setName("Thread-FilaConsumer");
            while (running.get() || !fila.isEmpty()) {
                try {
                    OrderRequest req = fila.poll(500, TimeUnit.MILLISECONDS);
                    if (req != null) processOrder(req);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
    }

    private void processOrder(OrderRequest req) {
        long start = System.currentTimeMillis();
        notificationService.notificarStatus("A processar pedido #" + req.id + "...");
        try {
            List<Integer> newIds = inserirPedidoComStock(req.cliente, req.items);

            int total = totalProcessados.incrementAndGet();
            long ms = System.currentTimeMillis() - start;
            notificationService.notificarStatus("Pedido #" + req.id + " concluído em " + ms + "ms");
            notificationService.notificarPedidoPronto(newIds.isEmpty() ? null : newIds.get(0), req.cliente);

            alertarStockBaixoSeNecessario(req.items);
        } catch (Exception e) {
            LOG.severe("Falha ao processar pedido #" + req.id + ": " + e.getMessage());
            notificationService.notificarStatus("Erro no pedido #" + req.id + ": " + e.getMessage());
        }
    }

    /**
     * Equivalente exato a PedidoDAO.inserirPedidoComStock() do desktop:
     * insere cada linha do carrinho como um Pedido e decrementa o stock,
     * tudo dentro de UMA transação. @Transactional garante commit/rollback
     * automático (o Spring substitui o try/commit/rollback manual do JDBC).
     */
    @Transactional
    public List<Integer> inserirPedidoComStock(String cliente, List<CartItem> items) {
        List<Integer> ids = new ArrayList<>();
        for (CartItem item : items) {
            Pedido pedido = new Pedido(cliente, item.getProduto(), item.getQtd(),
                    item.getDesconto(), item.getSubtotal());
            pedido = pedidoRepository.save(pedido);
            ids.add(pedido.getId());

            Produto produto = produtoRepository.findAllByActivoTrueOrderByNome().stream()
                    .filter(p -> p.getNome().equals(item.getProduto()))
                    .findFirst()
                    .orElse(null);
            if (produto == null) {
                throw new IllegalStateException("Produto desconhecido: " + item.getProduto());
            }
            int affected = produtoRepository.decrementStock(produto.getId(), item.getQtd());
            if (affected == 0) {
                throw new IllegalStateException("Stock insuficiente para o produto: " + item.getProduto());
            }
        }
        return ids;
    }

    private void alertarStockBaixoSeNecessario(List<CartItem> items) {
        for (CartItem item : items) {
            produtoRepository.findAllByStockLessThanEqualAndActivoTrue(STOCK_MIN_ALERT).stream()
                    .filter(p -> p.getNome().equals(item.getProduto()))
                    .findFirst()
                    .ifPresent(notificationService::notificarStockBaixo);
        }
    }

    // ── Tipos internos ───────────────────────────────────────────────────────

    private static class OrderRequest {
        final int id = ID_GEN.incrementAndGet();
        final String cliente;
        final List<CartItem> items;

        OrderRequest(String cliente, List<CartItem> items) {
            this.cliente = cliente;
            this.items = Collections.unmodifiableList(new ArrayList<>(items));
        }
    }

    public static class OrderSubmitResult {
        public final boolean aceito;
        public final String mensagem;
        public final Integer pedidoTempId;

        private OrderSubmitResult(boolean aceito, String mensagem, Integer pedidoTempId) {
            this.aceito = aceito;
            this.mensagem = mensagem;
            this.pedidoTempId = pedidoTempId;
        }

        static OrderSubmitResult accepted(int id) { return new OrderSubmitResult(true, "Pedido aceite na fila", id); }
        static OrderSubmitResult rejected(String msg) { return new OrderSubmitResult(false, msg, null); }
    }
}
