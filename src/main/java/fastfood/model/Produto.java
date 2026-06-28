package fastfood.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Representa um produto vendável.
 * Migrado de ProdutoDAO (JDBC manual) para entidade JPA.
 */
@Entity
@Table(name = "produtos")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank
    @Column(nullable = false, length = 60, unique = true)
    private String nome;

    @Column(length = 40)
    private String categoria = "Geral";

    @PositiveOrZero
    @Column(nullable = false)
    private double preco;

    @PositiveOrZero
    @Column(nullable = false)
    private int stock = 10;

    @Column(nullable = false)
    private boolean activo = true;

    public Produto() {}

    public Produto(String nome, String categoria, double preco, int stock) {
        this.nome = nome;
        this.categoria = categoria;
        this.preco = preco;
        this.stock = stock;
        this.activo = true;
    }

    public Integer getId()           { return id; }
    public String getNome()          { return nome; }
    public String getCategoria()     { return categoria; }
    public double getPreco()         { return preco; }
    public int getStock()            { return stock; }
    public boolean isActivo()        { return activo; }

    public void setId(Integer id)            { this.id = id; }
    public void setNome(String nome)         { this.nome = nome; }
    public void setCategoria(String c)       { this.categoria = c; }
    public void setPreco(double preco)       { this.preco = preco; }
    public void setStock(int stock)          { this.stock = stock; }
    public void setActivo(boolean activo)    { this.activo = activo; }

    @Override
    public String toString() { return nome; }
}
