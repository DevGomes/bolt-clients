package com.brenogomes.boltclients;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class BoltClientsApplication {

	public static void main(String[] args) {
		SpringApplication.run(BoltClientsApplication.class, args);
	}

}
