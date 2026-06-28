package fastfood.model;

import java.io.Serializable;

/**
 * Representa uma linha do carrinho de compras, antes de ser persistida como Pedido.
 * Não é uma entidade JPA — vive na sessão HTTP do utilizador (ver PedidoController).
 * Implementa Serializable porque objetos na sessão HTTP podem precisar de
 * ser serializados (replicação de sessão, persistência em disco, etc).
 * Migrado 1:1 de CartItem.java original (lógica de cálculo idêntica).
 */
public class CartItem implements Serializable {

    private final String produto;
    private final int qtd;
    private final double preco;
    private final int desconto;
    private final double subtotal;

    public CartItem(String produto, int qtd, double preco, int desconto) {
        this.produto = produto;
        this.qtd = qtd;
        this.preco = preco;
        this.desconto = desconto;
        this.subtotal = preco * qtd * (1.0 - desconto / 100.0);
    }

    public String getProduto()  { return produto; }
    public int getQtd()         { return qtd; }
    public double getPreco()    { return preco; }
    public int getDesconto()    { return desconto; }
    public double getSubtotal() { return subtotal; }
}
