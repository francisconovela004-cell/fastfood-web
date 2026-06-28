package fastfood.controller;

import fastfood.dto.PedidoRequestDTO;
import fastfood.dto.PedidoResponseDTO;
import fastfood.model.CartItem;
import fastfood.model.Produto;
import fastfood.repository.ProdutoRepository;
import fastfood.service.PedidoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * Substitui TcpOrderServer.java + TcpOrderClient.java do desktop.
 *
 * Onde antes um terminal de caixa remoto abria uma ligação TCP e enviava
 * uma linha de JSON, agora envia um POST HTTP com o mesmo formato JSON
 * (ver README original):
 *
 *   POST /api/pedidos
 *   Header: X-API-KEY: <chave configurada em fastfood.api.key>
 *   Body:   {"cliente":"João","items":[{"produto":"Hambúrguer","qtd":2,"desconto":0}]}
 *
 * Resposta (sucesso):  {"status":"ok","mensagem":"Pedido aceite na fila"}
 * Resposta (erro):     {"status":"erro","mensagem":"Produto desconhecido: Pizza"}
 *
 * Segurança preservada do original: o preço NUNCA vem do terminal remoto —
 * é sempre lido da base de dados (ProdutoRepository) antes de o pedido
 * ser aceite. Um terminal malicioso não consegue forçar um preço de 0.01 MT.
 *
 * Autenticação: a app não confia apenas na "rede local" como o TCP fazia —
 * ver ApiKeyFilter, que exige o cabeçalho X-API-KEY nesta rota.
 */
@RestController
@RequestMapping("/api/pedidos")
public class PedidoApiController {

    private final ProdutoRepository produtoRepository;
    private final PedidoService pedidoService;

    public PedidoApiController(ProdutoRepository produtoRepository, PedidoService pedidoService) {
        this.produtoRepository = produtoRepository;
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<PedidoResponseDTO> receberPedido(@RequestBody PedidoRequestDTO body) {
        if (body == null || body.getItems() == null || body.getItems().isEmpty()) {
            return ResponseEntity.badRequest().body(PedidoResponseDTO.erro("Pedido sem items"));
        }

        List<Produto> ativos = produtoRepository.findAllByActivoTrueOrderByNome();
        List<CartItem> items = new ArrayList<>();

        for (PedidoRequestDTO.ItemDTO item : body.getItems()) {
            Produto produto = ativos.stream()
                    .filter(p -> p.getNome().equalsIgnoreCase(item.getProduto()))
                    .findFirst()
                    .orElse(null);
            if (produto == null) {
                return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                        .body(PedidoResponseDTO.erro("Produto desconhecido: " + item.getProduto()));
            }
            // O preço vem sempre do produto na base de dados — nunca do JSON recebido.
            items.add(new CartItem(produto.getNome(), item.getQtd(), produto.getPreco(), item.getDesconto()));
        }

        String cliente = (body.getCliente() == null || body.getCliente().isBlank()) ? "—" : body.getCliente();
        PedidoService.OrderSubmitResult resultado = pedidoService.submitOrder(cliente, items);

        if (resultado.aceito) {
            return ResponseEntity.ok(PedidoResponseDTO.ok(resultado.mensagem));
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body(PedidoResponseDTO.erro(resultado.mensagem));
    }
}
