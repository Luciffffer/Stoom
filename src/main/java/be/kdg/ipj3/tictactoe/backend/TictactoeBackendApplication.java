package be.kdg.ipj3.tictactoe.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableFeignClients
@EnableScheduling
public class TictactoeBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(TictactoeBackendApplication.class, args);
    }

}
