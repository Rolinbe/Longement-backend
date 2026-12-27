package mg.association.logement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GestionLogementApplication {

	public static void main(String[] args) {
		SpringApplication.run(GestionLogementApplication.class, args);
	}

}
