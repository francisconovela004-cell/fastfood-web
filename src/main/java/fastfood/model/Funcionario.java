package fastfood.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/**
 * Representa um membro da equipa / utilizador do sistema.
 * Migrado de Funcionario.java + FuncionarioDAO para entidade JPA.
 */
@Entity
@Table(name = "funcionarios")
public class Funcionario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank
    @Column(nullable = false, length = 60)
    private String nome;

    @NotBlank
    @Column(nullable = false, length = 30, unique = true)
    private String utilizador;

    /** Sempre guardada em formato hash "salt:hash" — ver PasswordUtil. */
    @Column(nullable = false, length = 200)
    private String password;

    @Column(nullable = false, length = 20)
    private String perfil = "operador";

    @Column(nullable = false)
    private boolean activo = true;

    public Funcionario() {}

    public Funcionario(String nome, String utilizador, String perfil) {
        this.nome = nome;
        this.utilizador = utilizador;
        this.perfil = perfil;
        this.activo = true;
    }

    public Integer getId()             { return id; }
    public String getNome()            { return nome; }
    public String getUtilizador()      { return utilizador; }
    public String getPassword()        { return password; }
    public String getPerfil()          { return perfil; }
    public boolean isActivo()          { return activo; }

    public void setId(Integer id)              { this.id = id; }
    public void setNome(String nome)           { this.nome = nome; }
    public void setUtilizador(String u)        { this.utilizador = u; }
    public void setPassword(String password)   { this.password = password; }
    public void setPerfil(String p)            { this.perfil = p; }
    public void setActivo(boolean activo)      { this.activo = activo; }

    public boolean isAdmin() { return "admin".equalsIgnoreCase(perfil); }

    @Override
    public String toString() { return nome + " [" + perfil + "]"; }
}
