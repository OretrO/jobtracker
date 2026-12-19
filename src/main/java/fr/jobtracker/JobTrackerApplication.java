package fr.jobtracker;

import fr.jobtracker.config.SqliteDirectoryInitializer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class JobTrackerApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(JobTrackerApplication.class);
        application.addListeners(new SqliteDirectoryInitializer());
        application.run(args);
    }
}
