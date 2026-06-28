# Fast Food Manager — Web

Versão web (Spring Boot) do sistema desktop Swing original.

## O que mudou

| Desktop (Swing) | Web (Spring Boot) |
|---|---|
| `MainFrame` + painéis Swing | Controllers + templates Thymeleaf |
| DAOs com JDBC manual | Spring Data JPA Repositories |
| `ConnectionPool` manual | HikariCP (incluído no Spring Boot) |
| `SessionManager` estático | Sessão HTTP por utilizador (Spring Security) |
| `LoginDialog` | Formulário de login + Spring Security |
| `TcpOrderServer`/`TcpOrderClient` | `POST /api/pedidos` (REST + API key) |
| `UdpNotifier`/`UdpListener` | WebSocket / STOMP (`/ws`, tópicos `/topic/...`) |
| `GraficoBarras`/`GraficoLinhas` (Swing) | Chart.js no navegador |
| Exportação `.txt` via `JFileChooser` | Download HTTP direto (`/relatorios/exportar/...`) |

A lógica de negócio (regras de stock, fila de pedidos, hashing de password)
foi preservada o mais fielmente possível.

## Correr localmente

1. Tem de ter um MySQL a correr (ou ajustar `application.properties` para outro SGBD).
2. Definir as variáveis de ambiente (ou usar os defaults de dev):
   ```
   DB_USER=fastfood_app
   DB_PASS=a_tua_password
   API_KEY=uma_chave_qualquer_para_terminais_remotos
   ```
3. `mvn spring-boot:run`
4. Abrir `http://localhost:8080` — login inicial: **admin / admin** (a password é migrada para hash automaticamente no primeiro login).

## Endpoint para terminais remotos (substitui o TCP)

```
POST /api/pedidos
Header: X-API-KEY: <valor de fastfood.api.key>
Content-Type: application/json

{"cliente":"João","items":[{"produto":"Hambúrguer","qtd":2,"desconto":0}]}
```

## Notificações em tempo real (substitui o UDP)

Liga a `/ws` via SockJS/STOMP e subscreve:
- `/topic/stock-baixo`
- `/topic/pedido-pronto`
- `/topic/pedido-entregue`
- `/topic/status`

## Notas de produção

- `spring.jpa.hibernate.ddl-auto=update` é conveniente em desenvolvimento;
  em produção considera Flyway/Liquibase e `validate`.
- Define `fastfood.api.key` com um valor forte antes de expor `/api/pedidos`
  publicamente.
- `maximumSessions(1)` limita cada utilizador a uma sessão ativa — ajusta
  em `SecurityConfig` se quiseres permitir múltiplas sessões.
