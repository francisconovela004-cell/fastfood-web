package fastfood.dto;

import java.util.List;

/**
 * Corpo JSON aceite por POST /api/pedidos — substitui o protocolo de
 * uma-linha-de-JSON do TcpOrderServer original. O formato foi mantido
 * idêntico ao README do desktop:
 *
 * {"cliente":"João","items":[{"produto":"Hambúrguer","qtd":2,"desconto":0}]}
 *
 * Tal como no servidor TCP original, o preço NUNCA vem do cliente —
 * é sempre lido da base de dados (ver PedidoApiController).
 */
public class PedidoRequestDTO {

    private String cliente;
    private List<ItemDTO> items;

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public List<ItemDTO> getItems() { return items; }
    public void setItems(List<ItemDTO> items) { this.items = items; }

    public static class ItemDTO {
        private String produto;
        private int qtd;
        private int desconto;

        public String getProduto() { return produto; }
        public void setProduto(String produto) { this.produto = produto; }

        public int getQtd() { return qtd; }
        public void setQtd(int qtd) { this.qtd = qtd; }

        public int getDesconto() { return desconto; }
        public void setDesconto(int desconto) { this.desconto = desconto; }
    }
}
