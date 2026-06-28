package fastfood.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Protege /api/pedidos (equivalente ao TcpOrderServer) com uma API key
 * simples, já que terminais remotos não têm sessão de browser/login.
 *
 * Equivalente em espírito ao protocolo TCP original: qualquer terminal
 * na rede podia enviar pedidos sem autenticação de utilizador, mas
 * confiava-se apenas na rede local. Numa API exposta na web isso não é
 * suficiente, por isso adicionamos esta chave partilhada.
 *
 * Define fastfood.api.key em application.properties ou na variável de
 * ambiente API_KEY.
 */
@Component
public class ApiKeyFilter extends OncePerRequestFilter {

    @Value("${fastfood.api.key:}")
    private String apiKey;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {
        if (request.getRequestURI().startsWith("/api/pedidos") && !apiKey.isBlank()) {
            String provided = request.getHeader("X-API-KEY");
            if (provided == null || !provided.equals(apiKey)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"status\":\"erro\",\"mensagem\":\"API key inválida ou ausente\"}");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
