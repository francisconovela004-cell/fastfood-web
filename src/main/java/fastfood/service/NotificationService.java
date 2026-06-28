package fastfood.service;

import fastfood.model.Produto;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Substitui UdpNotifier.java do desktop.
 *
 * Em vez de enviar pacotes UDP em broadcast para a rede local, publica
 * mensagens nos tópicos STOMP/WebSocket. Qualquer página aberta no
 * navegador (dashboard, monitor de cozinha) que esteja inscrita no
 * tópico recebe a notificação em tempo real.
 *
 * As mesmas três notificações da versão desktop foram preservadas:
 *   STOCK_BAIXO, PEDIDO_PRONTO, PEDIDO_ENTREGUE
 */
@Service
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public NotificationService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void notificarStockBaixo(Produto produto) {
        messagingTemplate.convertAndSend("/topic/stock-baixo",
                Map.of("tipo", "STOCK_BAIXO", "produto", produto.getNome(), "stock", produto.getStock()));
    }

    public void notificarPedidoPronto(Integer pedidoId, String cliente) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("tipo", "PEDIDO_PRONTO");
        payload.put("id", pedidoId);
        payload.put("cliente", cliente);
        messagingTemplate.convertAndSend("/topic/pedido-pronto", payload);
    }

    public void notificarPedidoEntregue(Integer pedidoId) {
        messagingTemplate.convertAndSend("/topic/pedido-entregue",
                Map.of("tipo", "PEDIDO_ENTREGUE", "id", pedidoId));
    }

    public void notificarStatus(String mensagem) {
        messagingTemplate.convertAndSend("/topic/status", Map.of("mensagem", mensagem));
    }
}
