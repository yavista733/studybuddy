package pe.edu.instituto.studybuddy;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StudybuddyApplication {

	public static void main(String[] args) {
		// Todas las fechas se guardan en UTC, en la PC y en EC2. El frontend las muestra en la hora del navegador.
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		SpringApplication.run(StudybuddyApplication.class, args);
	}

}
