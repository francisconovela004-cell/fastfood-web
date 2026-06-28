package fastfood.config;

import fastfood.model.Funcionario;
import fastfood.model.Produto;
import fastfood.repository.FuncionarioRepository;
import fastfood.repository.ProdutoRepository;
import fastfood.security.PasswordUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Substitui ProdutoDAO.seedIfEmpty() + FuncionarioDAO.seedAdminIfEmpty()
 * do desktop. Roda uma vez no arranque da aplicação (equivalente ao
 * MainFrame.initDatabase()).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final ProdutoRepository produtoRepository;
    private final FuncionarioRepository funcionarioRepository;

    public DataSeeder(ProdutoRepository produtoRepository, FuncionarioRepository funcionarioRepository) {
        this.produtoRepository = produtoRepository;
        this.funcionarioRepository = funcionarioRepository;
    }

    @Override
    public void run(String... args) {
        seedProdutosIfEmpty();
        seedAdminIfEmpty();
    }

    private void seedProdutosIfEmpty() {
        if (produtoRepository.count() > 0) return;
        produtoRepository.save(new Produto("Hambúrguer", "Lanche", 250.0, 20));
        produtoRepository.save(new Produto("X-Frango", "Lanche", 220.0, 20));
        produtoRepository.save(new Produto("Batata Frita", "Acomp.", 80.0, 30));
        produtoRepository.save(new Produto("Coca-Cola", "Bebida", 60.0, 50));
        produtoRepository.save(new Produto("Sumo Natural", "Bebida", 70.0, 25));
        produtoRepository.save(new Produto("Hot-Dog", "Lanche", 150.0, 15));
        produtoRepository.save(new Produto("Nuggets", "Acomp.", 100.0, 20));
        produtoRepository.save(new Produto("Milk-Shake", "Sobremesa", 130.0, 10));
    }

    private void seedAdminIfEmpty() {
        if (funcionarioRepository.count() > 0) return;
        Funcionario admin = new Funcionario("Administrador", "admin", "admin");
        admin.setPassword(PasswordUtil.hashPassword("admin"));
        funcionarioRepository.save(admin);
    }
}
