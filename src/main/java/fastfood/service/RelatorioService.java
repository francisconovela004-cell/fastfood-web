package fastfood.service;

import fastfood.repository.PedidoRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Substitui RelatorioService.java do desktop.
 *
 * A exportação para .txt local não faz sentido numa app web (o utilizador
 * não tem acesso ao disco do servidor) — em vez disso, RelatorioController
 * gera o download diretamente na resposta HTTP. As consultas analíticas
 * em si são idênticas às do desktop.
 */
@Service
public class RelatorioService {

    private final PedidoRepository pedidoRepository;

    public RelatorioService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    public Map<String, Double> getReceitaPorProduto() {
        Map<String, Double> map = new LinkedHashMap<>();
        int limit = 8;
        for (Object[] row : pedidoRepository.getReceitaPorProdutoRaw()) {
            if (map.size() >= limit) break;
            map.put((String) row[0], ((Number) row[1]).doubleValue());
        }
        return map;
    }

    public Map<String, Double> getVendasPorHora() {
        Map<String, Double> map = new LinkedHashMap<>();
        for (int i = 0; i < 24; i++) map.put(String.format("%02d", i), 0.0);
        for (Object[] row : pedidoRepository.getVendasPorHoraRaw()) {
            int hora = ((Number) row[0]).intValue();
            double receita = ((Number) row[1]).doubleValue();
            map.put(String.format("%02d", hora), receita);
        }
        return map;
    }

    /** @return [contagem, receitaTotal] de pedidos não cancelados. */
    public double[] getStats() {
        var rows = pedidoRepository.getStatsRaw();
        if (rows.isEmpty()) return new double[]{0, 0};
        Object[] row = rows.get(0);
        return new double[]{
                ((Number) row[0]).doubleValue(),
                ((Number) row[1]).doubleValue()
        };
    }
}
