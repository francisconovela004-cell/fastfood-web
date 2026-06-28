package fastfood.controller;

import fastfood.repository.PedidoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Página própria de histórico de pedidos de hoje, com filtro por estado.
 * Antes vivia dentro de /pedidos; agora tem o seu próprio item no menu
 * para não sobrecarregar a página de "criar pedido".
 */
@Controller
@RequestMapping("/historico")
public class HistoricoController {

    private final PedidoRepository pedidoRepository;

    public HistoricoController(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @GetMapping
    public String historico(@RequestParam(required = false) String estado, Model model) {
        model.addAttribute("historico", pedidoRepository.findTodayByEstado(estado));
        model.addAttribute("estadoFiltro", estado);
        return "historico";
    }
}