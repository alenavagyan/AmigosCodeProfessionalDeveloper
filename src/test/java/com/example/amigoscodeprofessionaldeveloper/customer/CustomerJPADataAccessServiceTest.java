package com.example.amigoscodeprofessionaldeveloper.customer;

import com.example.amigoscodeprofessionaldeveloper.AbstractTestcontainers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CustomerJPADataAccessServiceTest extends AbstractTestcontainers {

    private CustomerJPADataAccessService underTest;
    AutoCloseable autoCloseable;

    @Mock
    private CustomerRepository customerRepository;

    @BeforeEach void setUp() {
        autoCloseable = MockitoAnnotations.openMocks(this);
        underTest = new CustomerJPADataAccessService(customerRepository);
    }

    @AfterEach
    void tearDown() throws Exception {
        autoCloseable.close();
    }

    @Test
    void selectAllCustomers() {
        //When
        underTest.selectAllCustomers();
        //Then
        Mockito.verify(customerRepository)
                .findAll();

    }

    @Test
    void selectCustomerById() {
        //Given
        Long id = 1L;
        //When
        underTest.selectCustomerById(id);
        //Then
        Mockito.verify(customerRepository).findById(id);
    }

    @Test
    void insertCustomer() {
        //Given
        Customer customer = new Customer(
                faker.name().firstName(),
                faker.internet().safeEmailAddress() + "_" + UUID.randomUUID(),
                20,
                "MALE"
        );

        //When
        underTest.insertCustomer(customer);

        //Then
        Mockito.verify(customerRepository).save(customer);

    }

    @Test
    void existsCustomerByEmail() {
        //Given
        String email = "test@test.com";

        //When
        underTest.existsCustomerByEmail(email);

        //Then
        Mockito.verify(customerRepository).existsByEmail(email);
    }

    @Test
    void existsCustomerById() {
        //Given
        Long id = 1L;

        //When
        underTest.existsCustomerById(id);

        //Then
        Mockito.verify(customerRepository).existsCustomerById(id);
    }

    @Test
    void deleteCustomerById() {
        //Given
        Long id = 1L;

        //When
        underTest.deleteCustomerById(id);

        //Then
        Mockito.verify(customerRepository).deleteById(id);
    }

    @Test
    void updateCustomer() {
        //Given
        Customer customer = new Customer(
                faker.name().firstName(),
                faker.internet().safeEmailAddress() + "_" + UUID.randomUUID(),
                20,
                "MALE"
        );

        //When
        underTest.updateCustomer(customer);

        //Then
        Mockito.verify(customerRepository).save(customer);
    }
}