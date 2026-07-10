package com.huit.G6_ClothesStore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling 
@EnableAsync      
public class G6ClothesStoreApplication {

	public static void main(String[] args) {
		SpringApplication.run(G6ClothesStoreApplication.class, args);
	}
}