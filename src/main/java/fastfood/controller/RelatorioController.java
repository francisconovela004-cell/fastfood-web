package fastfood.controller;

import fastfood.model.Pedido;
import fastfood.repository.PedidoRepository;
import fastfood.service.RelatorioService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Substitui a aba de Relatórios (DashboardPanel + GraficoBarras/GraficoLinhas)
 * e exportRelatorio()/exportHistorico() do MainFrame.
 *
 * Os gráficos custom desenhados em Swing (GraficoBarras.java,
 * GraficoLinhas.java) foram substituídos por Chart.js no navegador —
 * os dados (receita por produto, vendas por hora) são os mesmos.
 *
 * A exportação para ficheiro .txt, que no desktop usava JFileChooser
 * para gravar no disco local, agora devolve o ficheiro diretamente
 * como download HTTP (o "disco" é o computador do utilizador, não o
 * servidor).
 */
@Controller
@RequestMapping("/relatorios")
public class RelatorioController {

    private final RelatorioService relatorioService;
    private final PedidoRepository pedidoRepository;

    public RelatorioController(RelatorioService relatorioService, PedidoRepository pedidoRepository) {
        this.relatorioService = relatorioService;
        this.pedidoRepository = pedidoRepository;
    }

    @GetMapping
    public String relatorios(Model model) {
        double[] stats = relatorioService.getStats();
        model.addAttribute("totalPedidos", (int) stats[0]);
        model.addAttribute("receitaTotal", stats[1]);
        model.addAttribute("receitaPorProduto", relatorioService.getReceitaPorProduto());
        model.addAttribute("vendasPorHora", relatorioService.getVendasPorHora());
        return "relatorios";
    }

    /** Equivalente a MainFrame.exportHistorico() — exporta TODOS os pedidos. */
    @GetMapping("/exportar/historico")
    public ResponseEntity<byte[]> exportarHistorico() {
        List<Pedido> pedidos = pedidoRepository.findAllByOrderByIdDesc();
        String texto = formatarHistoricoTxt(pedidos);
        return download("historico.txt", texto);
    }

    /** Equivalente a MainFrame.exportRelatorio() — relatório analítico completo. */
    @GetMapping("/exportar/completo")
    public ResponseEntity<byte[]> exportarCompleto() {
        StringBuilder sb = new StringBuilder();
        sb.append("FAST FOOD — RELATÓRIO COMPLETO\n");
        sb.append("=".repeat(50)).append("\n");
        sb.append("VENDAS POR PRODUTO:\n");
        relatorioService.getReceitaPorProduto().forEach((produto, receita) ->
                sb.append(String.format(Locale.US, "%-20s %10.2f MT%n", produto, receita)));
        sb.append("\nVENDAS POR HORA:\n");
        relatorioService.getVendasPorHora().forEach((hora, receita) ->
                sb.append(String.format(Locale.US, "Hora %s:00  %10.2f MT%n", hora, receita)));
        return download("relatorio_completo.txt", sb.toString());
    }

    // ── Auxiliares ───────────────────────────────────────────────────────────

    private String formatarHistoricoTxt(List<Pedido> pedidos) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append("FAST FOOD MANAGER — ").append(java.time.LocalDateTime.now().format(fmt)).append("\n");
        sb.append("=".repeat(60)).append("\n");
        double total = 0;
        for (Pedido p : pedidos) {
            sb.append(String.format(Locale.US, "%-4d %-12s %-14s %3d %4d%% %8.2f MT %-12s%n",
                    p.getId(), p.getCliente(), p.getProduto(),
                    p.getQtd(), p.getDesconto(), p.getTotal(), p.getEstadoString()));
            total += p.getTotal();
        }
        sb.append("=".repeat(60)).append("\n");
        sb.append(String.format(Locale.US, "TOTAL: %.2f MT%n", total));
        return sb.toString();
    }

    private ResponseEntity<byte[]> download(String filename, String conteudo) {
        byte[] bytes = conteudo.getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.TEXT_PLAIN)
                .body(bytes);
    }
}
