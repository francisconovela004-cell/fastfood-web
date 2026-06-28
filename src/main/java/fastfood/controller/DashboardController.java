package fastfood.controller;

import fastfood.model.Pedido;
import fastfood.repository.PedidoRepository;
import fastfood.repository.ProdutoRepository;
import fastfood.service.RelatorioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Substitui DashboardPanel.java do desktop: cartões de métricas
 * (total de pedidos hoje, receita, stock baixo) + lista de pedidos de hoje.
 */
@Controller
public class DashboardController {

    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;
    private final RelatorioService relatorioService;

    public DashboardController(PedidoRepository pedidoRepository,
                                ProdutoRepository produtoRepository,
                                RelatorioService relatorioService) {
        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
        this.relatorioService = relatorioService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        List<Pedido> pedidosHoje = pedidoRepository.findToday();
        double[] stats = relatorioService.getStats();

        model.addAttribute("pedidosHoje", pedidosHoje);
        model.addAttribute("totalPedidos", (int) stats[0]);
        model.addAttribute("receitaTotal", stats[1]);
        model.addAttribute("produtosStockBaixo", produtoRepository.findAllByStockLessThanEqualAndActivoTrue(5));
        return "dashboard";
    }
}
