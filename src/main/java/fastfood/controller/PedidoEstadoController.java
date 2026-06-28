package fastfood.controller;

import fastfood.model.Pedido;
import fastfood.repository.PedidoRepository;
import fastfood.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Substitui o botão "Marcar como Entregue/Cancelado" do DashboardPanel.java
 * (DashboardPanel.EstadoChangeEvent). Dispara a notificação
 * PEDIDO_ENTREGUE equivalente ao UdpNotifier original.
 */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoEstadoController {

    private final PedidoRepository pedidoRepository;
    private final NotificationService notificationService;

    public PedidoEstadoController(PedidoRepository pedidoRepository, NotificationService notificationService) {
        this.pedidoRepository = pedidoRepository;
        this.notificationService = notificationService;
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<Pedido> atualizarEstado(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        return pedidoRepository.findById(id)
                .map(pedido -> {
                    Pedido.Estado novoEstado = Pedido.fromString(body.get("estado"));
                    pedido.setEstado(novoEstado);
                    pedidoRepository.save(pedido);
                    if (novoEstado == Pedido.Estado.ENTREGUE) {
                        notificationService.notificarPedidoEntregue(pedido.getId());
                    }
                    return ResponseEntity.ok(pedido);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
