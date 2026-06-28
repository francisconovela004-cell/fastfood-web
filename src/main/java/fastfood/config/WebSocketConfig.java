package fastfood.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Substitui UdpNotifier.java + UdpListener.java do desktop.
 *
 * O UDP fazia broadcast fire-and-forget na rede local para monitores de
 * cozinha/stock. O WebSocket (STOMP) faz o equivalente na web: qualquer
 * browser ligado a /ws e inscrito num tópico recebe a notificação em
 * tempo real, sem precisar de fazer polling.
 *
 * Tópicos (equivalentes às mensagens UDP originais):
 *   /topic/stock-baixo    — { produto, stock }
 *   /topic/pedido-pronto  — { id, cliente }
 *   /topic/pedido-entregue — { id }
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").withSockJS();
    }
}
