package com.projet.DropN.GoSpringAPI;

import com.projet.DropN.GoSpringAPI.service.MQTTService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application {

	@Autowired
	private MQTTService mqttService;

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

}