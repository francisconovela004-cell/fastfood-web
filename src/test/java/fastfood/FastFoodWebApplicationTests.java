package fastfood;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/**
 * Teste de fumo: garante que o contexto Spring arranca sem erros de
 * configuração (beans, security, JPA). Usa H2 em memória para não
 * depender de um MySQL real durante o build.
 *
 * Nota: para este teste correr é preciso adicionar a dependência H2
 * (com.h2database:h2, scope test) ao pom.xml, ou apontar para um
 * MySQL de teste via as propriedades abaixo.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class FastFoodWebApplicationTests {

    @Test
    void contextLoads() {
        // Se o contexto arrancar sem excepções, a configuração básica está correta.
    }
}
