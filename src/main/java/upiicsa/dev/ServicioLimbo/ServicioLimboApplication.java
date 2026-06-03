package upiicsa.dev.ServicioLimbo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
    "upiicsa.dev.ServicioLimbo.controller",
    "upiicsa.dev.ServicioLimbo.service",
    "upiicsa.dev.ServicioLimbo.client",
    "upiicsa.dev.ServicioLimbo.config",
    "upiicsa.dev.ServicioLimbo.repository"
})
public class ServicioLimboApplication {

	public static void main(String[] args) {
		SpringApplication.run(ServicioLimboApplication.class, args);
	}

}
