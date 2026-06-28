package fastfood;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Substitui MainFrame.java (que era ao mesmo tempo o ponto de entrada e a
 * UI principal Swing). Aqui o ponto de entrada só arranca o servidor web;
 * a UI passa a ser servida pelos Controllers + templates Thymeleaf.
 *
 * @EnableScheduling liga o StockService.checkLowStock() (substitui o
 * ScheduledExecutorService manual do desktop).
 */
@SpringBootApplication
@EnableScheduling
public class FastFoodWebApplication {

	public static void main(String[] args) {
		SpringApplication.run(FastFoodWebApplication.class, args);
	}

}
