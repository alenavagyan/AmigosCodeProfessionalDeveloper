package com.example.amigoscodeprofessionaldeveloper.customer;

import com.example.amigoscodeprofessionaldeveloper.AbstractTestcontainers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CustomerJDBCDataAccessServiceTest extends AbstractTestcontainers {

    private CustomerJDBCDataAccessService underTest;
    private final CustomerRowMapper customerRowMapper = new CustomerRowMapper();

    @BeforeEach
    void setUp() {
        underTest = new CustomerJDBCDataAccessService(
                getJdbcTemplate(),
                customerRowMapper
        );
    }

    @Test
    void selectAllCustomers() {
        //Given
        Customer customer = new Customer(
                faker.name().firstName(),
                faker.internet().safeEmailAddress() + "_" + UUID.randomUUID(),
                20,
                "MALE"
        );
        underTest.insertCustomer(customer);

        //When
        List<Customer> actualCustomers = underTest.selectAllCustomers();

        //Then
        assertThat(actualCustomers).isNotEmpty();
    }

    @Test
    void selectCustomerById() {
        //Given
        String email = faker.internet().safeEmailAddress() + "_" + UUID.randomUUID();
        Customer customer = new Customer(
                faker.name().firstName(),
                email,
                20,
                "MALE"
        );
        underTest.insertCustomer(customer);

        Long id = underTest.selectAllCustomers()
                .stream()
                .filter(c -> c.getEmail().equals(email))
                .map(Customer::getId)
                .findFirst()
                .orElseThrow();

        underTest.selectCustomerById(id);

        //When
        Optional<Customer> actualCustomer = underTest.selectCustomerById(id);

        //Then
        assertThat(actualCustomer).isPresent().hasValueSatisfying(c -> {
            assertThat(c.getId()).isEqualTo(id);
            assertThat(c.getName()).isEqualTo(customer.getName());
            assertThat(c.getEmail()).isEqualTo(customer.getEmail());
            assertThat(c.getAge()).isEqualTo(customer.getAge());
            assertThat(c.getGender()).isEqualTo(customer.getGender());
        });
    }

    @Test
    void willReturnEmptyWhenSelectCustomerById() {
        //Given
        Long id = Long.valueOf(9999999);
        //When
        Optional<Customer> actualCustomer = underTest.selectCustomerById(id);

        //Then
        assertThat(actualCustomer).isEmpty();
    }

    @Test
    void insertCustomer() {
        Customer customer = new Customer(
                faker.name().firstName(),
                faker.internet().safeEmailAddress() + "_" + UUID.randomUUID(),
                20,
                "MALE"
        );
        underTest.insertCustomer(customer);
    }

    @Test
    void existsCustomerByEmail() {
        //Given
        String email = faker.internet().safeEmailAddress() + "_" + UUID.randomUUID();
        Customer customer = new Customer(
                faker.name().firstName(),
                email,
                20,
                "MALE"
        );
        underTest.insertCustomer(customer);

        String existingEmail = underTest.selectAllCustomers()
                .stream()
                .filter(c -> c.getEmail().equals(email))
                .map(Customer::getEmail)
                .findFirst()
                .orElseThrow();

        //When
        boolean actualCustomer = underTest.existsCustomerByEmail(existingEmail);

        //Then
        assertThat(actualCustomer).isTrue();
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
        underTest.insertCustomer(customer);

        Long existingId = underTest.selectAllCustomers()
                .stream()
                .filter(c -> c.getEmail().equals(email))
                .map(Customer::getId)
                .findFirst()
                .orElseThrow();

        //When
        boolean actualCustomer = underTest.existsCustomerById(existingId);

        //Then
        assertThat(actualCustomer).isTrue();
    }

    @Test
    void deleteCustomerById() {
        //Given
        String email = faker.internet().safeEmailAddress() + "_" + UUID.randomUUID();
        Customer customer = new Customer(
                faker.name().firstName(),
                email,
                20,
                "MALE"
        );
        underTest.insertCustomer(customer);

        Long existingId = underTest.selectAllCustomers()
                .stream()
                .filter(c -> c.getEmail().equals(email))
                .map(Customer::getId)
                .findFirst()
                .orElseThrow();

        //When
        underTest.deleteCustomerById(existingId);
        boolean actualCustomer = underTest.existsCustomerById(existingId);

        //Then
        assertThat(actualCustomer).isFalse();
    }

    @Test
    void updateCustomer() {
        //Given
        String email = faker.internet().safeEmailAddress() + "_" + UUID.randomUUID();
        String updatedEmail = faker.internet().safeEmailAddress() + "_" + UUID.randomUUID();
        Customer customer = new Customer(
                faker.name().firstName(),
                email,
                20,
                "MALE"
        );
        underTest.insertCustomer(customer);

        Long existingId = underTest.selectAllCustomers()
                .stream()
                .filter(c -> c.getEmail().equals(email))
                .map(Customer::getId)
                .findFirst()
                .orElseThrow();

        var newName = "foo";

        //When
        Customer updatedCustomer = new Customer();
        updatedCustomer.setId(existingId);
        updatedCustomer.setName(newName);
        updatedCustomer.setEmail(updatedEmail);

        underTest.updateCustomer(updatedCustomer);

        //Then
        Optional<Customer> actualCustomer = underTest.selectCustomerById(existingId);

        assertThat(actualCustomer).isPresent().hasValueSatisfying(c -> {
            assertThat(c.getName()).isEqualTo(newName);
            assertThat(c.getEmail()).isEqualTo(updatedEmail);
            assertThat(c.getAge()).isEqualTo(customer.getAge());
        });
    }
}