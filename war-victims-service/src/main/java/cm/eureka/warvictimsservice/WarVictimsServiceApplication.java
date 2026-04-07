package cm.eureka.warvictimsservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class WarVictimsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(WarVictimsServiceApplication.class, args);
    }

}