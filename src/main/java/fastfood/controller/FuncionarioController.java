package fastfood.controller;

import fastfood.model.Funcionario;
import fastfood.model.LoginEvent;
import fastfood.repository.FuncionarioRepository;
import fastfood.service.FuncionarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Substitui FuncionarioPanel (dentro de MainFrame) + funcionarioDialog() /
 * deleteFuncionario(). Restrito a ROLE_ADMIN (ver SecurityConfig).
 *
 * A regra "não podes apagar a tua própria conta" foi preservada em
 * FuncionarioService.deleteById().
 */
@Controller
@RequestMapping("/funcionarios")
public class FuncionarioController {

    private final FuncionarioRepository funcionarioRepository;
    private final FuncionarioService funcionarioService;

    public FuncionarioController(FuncionarioRepository funcionarioRepository,
                                  FuncionarioService funcionarioService) {
        this.funcionarioRepository = funcionarioRepository;
        this.funcionarioService = funcionarioService;
    }

    @GetMapping
    public String listar(Model model) {
        List<Funcionario> funcionarios = funcionarioService.findAll();
        List<LoginEvent> logs = funcionarioService.findRecentLogins(20);
        model.addAttribute("funcionarios", funcionarios);
        model.addAttribute("logs", logs);
        if (!model.containsAttribute("funcionario")) {
            model.addAttribute("funcionario", new Funcionario());
        }
        return "funcionarios";
    }

    @PostMapping
    public String criar(@Valid @ModelAttribute("funcionario") Funcionario funcionario,
                         BindingResult result,
                         @RequestParam String password,
                         Model model) {
        if (result.hasErrors() || password == null || password.isBlank()) {
            model.addAttribute("funcionarios", funcionarioService.findAll());
            model.addAttribute("logs", funcionarioService.findRecentLogins(20));
            model.addAttribute("erroPassword", password == null || password.isBlank());
            return "funcionarios";
        }
        // O campo "password" do formulário é tratado separadamente (hash);
        // qualquer valor que o binding tenha colocado em funcionario.password
        // é ignorado e substituído pelo hash dentro de FuncionarioService.criar().
        funcionarioService.criar(funcionario, password);
        return "redirect:/funcionarios";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Integer id, Model model,
                            @ModelAttribute("utilizadorAtual") Funcionario utilizadorAtual) {
        try {
            funcionarioService.deleteById(id, utilizadorAtual);
        } catch (IllegalStateException e) {
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("funcionarios", funcionarioService.findAll());
            model.addAttribute("logs", funcionarioService.findRecentLogins(20));
            model.addAttribute("funcionario", new Funcionario());
            return "funcionarios";
        }
        return "redirect:/funcionarios";
    }
}
