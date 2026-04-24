package com.example.crm;

import com.example.crm.gui.CrmGui;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Bean;
import java.awt.*;

@SpringBootApplication
public class CrmApplication {

	public static void main(String[] args) {
		// Налаштовуємо запуск так, щоб вимкнути режим "без монітора"
		SpringApplicationBuilder builder = new SpringApplicationBuilder(CrmApplication.class);
		builder.headless(false).run(args);
	}

	@Bean
	CommandLineRunner runGui(CrmGui gui) {
		return args -> {
			// Запускаємо графічний інтерфейс у спеціальному потоці Java
			EventQueue.invokeLater(() -> {
				gui.showGui();
			});
		};
	}
}