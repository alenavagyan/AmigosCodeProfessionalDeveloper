package com.example.amigoscodeprofessionaldeveloper.journey;

import com.example.amigoscodeprofessionaldeveloper.customer.Customer;
import com.example.amigoscodeprofessionaldeveloper.customer.CustomerRegistrationRequest;
import com.example.amigoscodeprofessionaldeveloper.customer.CustomerUpdateRequest;
import com.github.javafaker.Faker;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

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
        String gender = "MALE";

        CustomerRegistrationRequest request = new CustomerRegistrationRequest(name, email, age, gender);

        //send a post request
        String uri = "api/v1";

        webTestClient.post()
                .uri(uri + "/customer")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(request), CustomerRegistrationRequest.class)
                .exchange()
                .expectStatus()
                .isOk();

        //get all customers
        List<Customer> allCustomers = webTestClient.get()
                .uri(uri + "/customers")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus()
                .isOk()
                .expectBodyList(new ParameterizedTypeReference<Customer>() {
                })
                .returnResult()
                .getResponseBody();

        //make sure that customer is present
        Customer expectedCustomer = new Customer(name, email, age, gender);

        assertThat(allCustomers).usingRecursiveFieldByFieldElementComparatorIgnoringFields("id")
                .contains(expectedCustomer);

        //get customer by id
        var id = allCustomers.stream()
                .filter(c -> c.getEmail().equals(expectedCustomer.getEmail()))
                .map(Customer::getId)
                .findFirst()
                .orElseThrow();
        expectedCustomer.setId(id);

        webTestClient.get()
                .uri(uri + "/customer/{id}", id)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(new ParameterizedTypeReference<Customer>() {})
                .isEqualTo(expectedCustomer);

    }

    @Test
    void canDeleteCustomer() {
        //create a registration request
        Faker faker = new Faker();
        String name = faker.name().firstName();
        String email = name + "@ggggggmail.com";
        int age = faker.number().numberBetween(0, 100);
        String gender = "MALE";

        CustomerRegistrationRequest request = new CustomerRegistrationRequest(name, email, age, gender);

        //send a post request
        String uri = "api/v1";

        webTestClient.post()
                .uri(uri + "/customer")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(request), CustomerRegistrationRequest.class)
                .exchange()
                .expectStatus()
                .isOk();

        //get all customers
        List<Customer> allCustomers = webTestClient.get()
                .uri(uri + "/customers")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus()
                .isOk()
                .expectBodyList(new ParameterizedTypeReference<Customer>() {
                })
                .returnResult()
                .getResponseBody();


        var id = allCustomers.stream()
                .filter(c -> c.getEmail().equals(email))
                .map(Customer::getId)
                .findFirst()
                .orElseThrow();

        webTestClient.delete()
                .uri(uri + "/customer/remove/{id}", id)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus()
                .isOk();

        //get customer by id
        webTestClient.get()
                .uri(uri + "/customer/{id}", id)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus()
                .isNotFound();
    }

    @Test
    void canUpdateCustomer() {
        //create a registration request
        Faker faker = new Faker();
        String name = faker.name().firstName();
        String email = name + "@ggggggmail.com";
        String newName = faker.name().firstName();
        String newEmail = newName + "@ggggggmail.com";
        int age = faker.number().numberBetween(0, 100);
        String gender = "MALE";

        CustomerRegistrationRequest request = new CustomerRegistrationRequest(name, email, age, gender);

        //send a post request
        String uri = "api/v1";

        webTestClient.post()
                .uri(uri + "/customer")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(request), CustomerRegistrationRequest.class)
                .exchange()
                .expectStatus()
                .isOk();

        //get all customers
        List<Customer> allCustomers = webTestClient.get()
                .uri(uri + "/customers")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus()
                .isOk()
                .expectBodyList(new ParameterizedTypeReference<Customer>() {
                })
                .returnResult()
                .getResponseBody();

        //get customer by id
        var id = allCustomers.stream()
                .filter(c -> c.getEmail().equals(email))
                .map(Customer::getId)
                .findFirst()
                .orElseThrow();

        //update the customer
        Customer updateRequest = new Customer(newName, newEmail, null, null);

        webTestClient.put()
                .uri(uri + "/customer/{id}", id)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(updateRequest), CustomerUpdateRequest.class)
                .exchange()
                .expectStatus()
                .isOk();


        //make sure that customer was updated correctly
        Customer actualCustomer = webTestClient.get()
                .uri(uri + "/customer/{id}", id)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(Customer.class)
                .returnResult()
                .getResponseBody();


        Customer expected = new Customer(id, newName, newEmail, age, gender);
        assertThat(actualCustomer).isEqualTo(expected);

    }
}
