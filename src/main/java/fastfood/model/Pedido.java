package fastfood.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Representa uma linha de pedido (um produto dentro de um pedido).
 * Migrado de Pedido.java (POJO) + PedidoDAO para entidade JPA.
 */
@Entity
@Table(name = "pedidos", indexes = {
        @Index(name = "idx_data", columnList = "dataHora"),
        @Index(name = "idx_estado", columnList = "estado")
})
public class Pedido {

    public enum Estado { EM_PREPARO, ENTREGUE, CANCELADO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 60)
    private String cliente = "—";

    @Column(nullable = false, length = 60)
    private String produto;

    @Column(nullable = false)
    private int qtd;

    @Column(nullable = false)
    private int desconto;

    @Column(nullable = false)
    private double total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado = Estado.EM_PREPARO;

    @Column(nullable = false)
    private LocalDateTime dataHora = LocalDateTime.now();

    public Pedido() {}

    public Pedido(String cliente, String produto, int qtd, int desconto, double total) {
        this.cliente = cliente;
        this.produto = produto;
        this.qtd = qtd;
        this.desconto = desconto;
        this.total = total;
        this.estado = Estado.EM_PREPARO;
    }

    public Integer getId()              { return id; }
    public String getCliente()          { return cliente; }
    public String getProduto()          { return produto; }
    public int getQtd()                 { return qtd; }
    public int getDesconto()            { return desconto; }
    public double getTotal()            { return total; }
    public Estado getEstado()           { return estado; }
    public LocalDateTime getDataHora()  { return dataHora; }

    public void setId(Integer id)               { this.id = id; }
    public void setCliente(String cliente)      { this.cliente = cliente; }
    public void setProduto(String produto)      { this.produto = produto; }
    public void setQtd(int qtd)                 { this.qtd = qtd; }
    public void setDesconto(int desconto)       { this.desconto = desconto; }
    public void setTotal(double total)          { this.total = total; }
    public void setEstado(Estado estado)        { this.estado = estado; }
    public void setDataHora(LocalDateTime d)    { this.dataHora = d; }

    public String getEstadoString() {
        switch (estado) {
            case ENTREGUE:  return "Entregue";
            case CANCELADO: return "Cancelado";
            default:        return "Em preparo";
        }
    }

    public static Estado fromString(String s) {
        if (s == null) return Estado.EM_PREPARO;
        switch (s) {
            case "Entregue":  return Estado.ENTREGUE;
            case "Cancelado": return Estado.CANCELADO;
            default:          return Estado.EM_PREPARO;
        }
    }
}
