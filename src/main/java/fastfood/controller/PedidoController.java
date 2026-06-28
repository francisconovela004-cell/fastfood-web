package fastfood.controller;

import fastfood.model.CartItem;
import fastfood.model.Produto;
import fastfood.repository.ProdutoRepository;
import fastfood.service.PedidoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

/**
 * Substitui PedidoPanel.java do desktop: formulário de novo pedido +
 * carrinho + checkout. O histórico de pedidos passou para
 * HistoricoController/historico.html, como página própria no menu.
 *
 * O carrinho, que no desktop vivia em memória dentro do JPanel enquanto
 * a app estava aberta, passa a viver na sessão HTTP — cada utilizador
 * ligado ao browser tem o seu próprio carrinho independente.
 */
@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private static final String SESSION_CART_KEY = "carrinho";

    private final ProdutoRepository produtoRepository;
    private final PedidoService pedidoService;

    public PedidoController(ProdutoRepository produtoRepository,
                             PedidoService pedidoService) {
        this.produtoRepository = produtoRepository;
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public String novoPedido(Model model, HttpSession session) {
        List<Produto> menu = produtoRepository.findAllByActivoTrueOrderByNome();
        List<CartItem> carrinho = getCarrinho(session);

        model.addAttribute("menu", menu);
        model.addAttribute("carrinho", carrinho);
        model.addAttribute("totalCarrinho", total(carrinho));
        return "pedidos";
    }

    @PostMapping("/carrinho/adicionar")
    public String adicionarAoCarrinho(@RequestParam String produto,
                                       @RequestParam int qtd,
                                       @RequestParam(defaultValue = "0") int desconto,
                                       HttpSession session,
                                       RedirectAttributes redirectAttributes) {
        Produto p = produtoRepository.findAllByActivoTrueOrderByNome().stream()
                .filter(x -> x.getNome().equals(produto))
                .findFirst()
                .orElse(null);

        if (p == null || qtd <= 0) {
            redirectAttributes.addFlashAttribute("erroCarrinho", "Produto inválido.");
            return "redirect:/pedidos";
        }

        List<CartItem> carrinho = getCarrinho(session);
        int jaNoCarrinho = carrinho.stream()
                .filter(item -> item.getProduto().equals(p.getNome()))
                .mapToInt(CartItem::getQtd)
                .sum();

        if (jaNoCarrinho + qtd > p.getStock()) {
            int disponivel = p.getStock() - jaNoCarrinho;
            redirectAttributes.addFlashAttribute("erroCarrinho",
                    "Stock insuficiente para " + p.getNome() + " — só restam " + Math.max(disponivel, 0) + " unidades disponíveis.");
            return "redirect:/pedidos";
        }

        carrinho.add(new CartItem(p.getNome(), qtd, p.getPreco(), desconto));
        session.setAttribute(SESSION_CART_KEY, carrinho);
        return "redirect:/pedidos";
    }

    @PostMapping("/carrinho/remover/{index}")
    public String removerDoCarrinho(@PathVariable int index, HttpSession session) {
        List<CartItem> carrinho = getCarrinho(session);
        if (index >= 0 && index < carrinho.size()) {
            carrinho.remove(index);
            session.setAttribute(SESSION_CART_KEY, carrinho);
        }
        return "redirect:/pedidos";
    }

    @PostMapping("/carrinho/limpar")
    public String limparCarrinho(HttpSession session) {
        session.removeAttribute(SESSION_CART_KEY);
        return "redirect:/pedidos";
    }

    /** Equivalente a PedidoPanel.checkout() — chama PedidoService.submitOrder(). */
    @PostMapping("/checkout")
    public String checkout(@RequestParam(required = false) String cliente, HttpSession session,
                            RedirectAttributes redirectAttributes) {
        if (cliente == null || cliente.isBlank()) {
            redirectAttributes.addFlashAttribute("erroCarrinho", "É obrigatório indicar o nome do cliente.");
            return "redirect:/pedidos";
        }

        List<CartItem> carrinho = getCarrinho(session);
        PedidoService.OrderSubmitResult resultado = pedidoService.submitOrder(cliente, carrinho);
        if (resultado.aceito) {
            session.removeAttribute(SESSION_CART_KEY);
        }
        return "redirect:/pedidos?checkout=" + (resultado.aceito ? "ok" : "erro");
    }

    // ── Auxiliares ───────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private List<CartItem> getCarrinho(HttpSession session) {
        Object obj = session.getAttribute(SESSION_CART_KEY);
        if (obj instanceof List) return (List<CartItem>) obj;
        List<CartItem> novo = new ArrayList<>();
        session.setAttribute(SESSION_CART_KEY, novo);
        return novo;
    }

    private double total(List<CartItem> carrinho) {
        return carrinho.stream().mapToDouble(CartItem::getSubtotal).sum();
    }
}