package fastfood.controller;

import fastfood.model.Produto;
import fastfood.repository.ProdutoRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Substitui ProdutoPanel (dentro de MainFrame) + produtoDialog() / deleteProduto().
 * CRUD completo de produtos, reaproveitando ProdutoRepository.
 */
@Controller
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoRepository produtoRepository;

    public ProdutoController(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    @GetMapping
    public String listar(Model model) {
        List<Produto> produtos = produtoRepository.findAllByOrderByNome();
        model.addAttribute("produtos", produtos);
        if (!model.containsAttribute("produto")) {
            model.addAttribute("produto", new Produto());
        }
        return "produtos";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Integer id, Model model) {
        Produto produto = produtoRepository.findById(id).orElseThrow();
        model.addAttribute("produto", produto);
        model.addAttribute("produtos", produtoRepository.findAllByOrderByNome());
        return "produtos";
    }

    @PostMapping
    public String guardar(@Valid @ModelAttribute("produto") Produto produto,
                           BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("produtos", produtoRepository.findAllByOrderByNome());
            return "produtos";
        }
        produtoRepository.save(produto);
        return "redirect:/produtos";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Integer id) {
        produtoRepository.deleteById(id);
        return "redirect:/produtos";
    }
}
