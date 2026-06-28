package fastfood.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Registo de auditoria de entradas/saídas no sistema.
 * Migrado de LoginEvent.java + LoginDAO para entidade JPA.
 */
@Entity
@Table(name = "logins", indexes = {
        @Index(name = "idx_func", columnList = "funcionarioId"),
        @Index(name = "idx_data", columnList = "dataHora")
})
public class LoginEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "funcionario_id")
    private Integer funcionarioId;

    @Column(name = "funcionario_nome", length = 60)
    private String funcionarioNome;

    @Column(length = 20)
    private String accao;

    @Column(nullable = false)
    private LocalDateTime dataHora = LocalDateTime.now();

    public LoginEvent() {}

    public LoginEvent(Integer funcionarioId, String funcionarioNome, String accao) {
        this.funcionarioId = funcionarioId;
        this.funcionarioNome = funcionarioNome;
        this.accao = accao;
    }

    public Integer getId()                 { return id; }
    public Integer getFuncionarioId()      { return funcionarioId; }
    public String getFuncionarioNome()     { return funcionarioNome; }
    public String getAccao()               { return accao; }
    public LocalDateTime getDataHora()     { return dataHora; }

    public void setId(Integer id)                      { this.id = id; }
    public void setDataHora(LocalDateTime dataHora)     { this.dataHora = dataHora; }
}
