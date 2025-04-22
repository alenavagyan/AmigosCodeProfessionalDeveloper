package com.example.amigoscodeprofessionaldeveloper.customer;

import com.example.amigoscodeprofessionaldeveloper.AbstractTestcontainers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.ApplicationContext;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CustomerRepositoryTest extends AbstractTestcontainers {

    @Autowired
    private CustomerRepository underTest;

    @Autowired
    private ApplicationContext applicationContext;

    @BeforeEach
    void setUp() {
        System.out.println(applicationContext.getBeanDefinitionCount());
    }

    @Test
    void existsByEmail() {
        //Given
        String email = faker.internet().safeEmailAddress() + "_" + UUID.randomUUID();
        Customer customer = new Customer(
                faker.name().firstName(),
                email,
                20,
                "MALE"
        );
        underTest.save(customer);

        //When
        var actualCustomer = underTest.existsByEmail(email);

        //Then
        assertThat(actualCustomer).isTrue();
    }

    @Test
    void existsByEmailFailsWhenEmailDoesNotExist() {
        //Given
        String email = faker.internet().safeEmailAddress() + "_" + UUID.randomUUID();

        //When
        var actualCustomer = underTest.existsByEmail(email);

        //Then
        assertThat(actualCustomer).isFalse();
    }

    @Test
    void existsCustomerById() {
        //Given
        String email = faker.internet().safeEmailAddress() + "_" + UUID.randomUUID();
        Customer customer = new Customer(
                faker.name().firstName(),
                email,
                20,
                "MALE"
        );
        underTest.save(customer);

        Long id = underTest.findAll()
                .stream()
                .filter(c -> c.getEmail().equals(email))
                .map(Customer::getId)
                .findFirst()
                .orElseThrow();

        underTest.existsCustomerById(id);

        //When
        var actualCustomer = underTest.existsCustomerById(id);

        //Then
        assertThat(actualCustomer).isTrue();
    }

    @Test
    void existsCustomerByIdFailsWhenIdDoesNotExist() {
        //Given

        Long id = (long) -1;

        underTest.existsCustomerById(id);

        //When
        var actualCustomer = underTest.existsCustomerById(id);

        //Then
        assertThat(actualCustomer).isFalse();
    }
}