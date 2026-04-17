package uow.voc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class UowVocApp {

    public static void main(String[] args) {
        SpringApplication.run(UowVocApp.class, args);
    }
}
