package fastfood.dto;

/**
 * Resposta JSON de POST /api/pedidos — mesmo contrato de
 * {"status":"ok"/"erro","mensagem":"..."} do TcpOrderServer original.
 */
public class PedidoResponseDTO {

    private String status;
    private String mensagem;

    public PedidoResponseDTO() {}

    public PedidoResponseDTO(String status, String mensagem) {
        this.status = status;
        this.mensagem = mensagem;
    }

    public static PedidoResponseDTO ok(String mensagem) { return new PedidoResponseDTO("ok", mensagem); }
    public static PedidoResponseDTO erro(String mensagem) { return new PedidoResponseDTO("erro", mensagem); }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }
}
