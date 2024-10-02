package com.example.amigoscodeprofessionaldeveloper.journey;

import com.example.amigoscodeprofessionaldeveloper.customer.CustomerRegistrationRequest;
import com.github.javafaker.Faker;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CustomerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void canRegisterCustomer() {
        //create a registration request
        Faker faker = new Faker();
        String name = faker.name().firstName();
        String email = name + "@ggggggmail.com";
        int age = faker.number().numberBetween(0, 100);

        CustomerRegistrationRequest request = new CustomerRegistrationRequest(name, email, age);

        //send a post request
        webTestClient.post()
                .uri("api/v1/customer")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(request), CustomerRegistrationRequest.class)
                .exchange()
                .expectStatus()
                .isOk();
        //get all customers
        //make sure that customer is present
        //get customer by id
    }
}
