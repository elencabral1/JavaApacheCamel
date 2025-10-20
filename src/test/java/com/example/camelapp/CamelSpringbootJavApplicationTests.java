package com.example.camelapp;

import com.example.camelapp.repository.CustomerRepository;
import org.apache.camel.ProducerTemplate;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class CamelSpringbootJavApplicationTests {

	@Autowired
	private ProducerTemplate producerTemplate;

	@Autowired
	private CustomerRepository repository;

	@Test
	void testRouteConsumesMockApiAndSavesData() throws InterruptedException {
		// Espera a rota timer rodar pelo menos uma vez
		Thread.sleep(2000);

		// verifica se os clientes da API mock foram salvos
		Assertions.assertTrue(repository.existsByEmail("maria@example.com"));
		Assertions.assertTrue(repository.existsByEmail("joao@example.com"));
	}
}
