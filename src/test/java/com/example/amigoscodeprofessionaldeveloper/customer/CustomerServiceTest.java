package com.example.amigoscodeprofessionaldeveloper.customer;

import com.example.amigoscodeprofessionaldeveloper.exception.DuplicateResourceException;
import com.example.amigoscodeprofessionaldeveloper.exception.ResourceNotFoundException;
import com.example.amigoscodeprofessionaldeveloper.exception.UpdateValidationRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.postgresql.hostchooser.HostRequirement.any;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerDAO customerDAO;
    private CustomerService underTest;

    @BeforeEach
    void setUp() {
        underTest = new CustomerService(customerDAO);
    }

    @Test
    void getAllCustomers() {
        //When
        underTest.getAllCustomers();

        //Then
        verify(customerDAO).selectAllCustomers();
    }

    @Test
    void canGetCustomerById() {
        //Given
        Long id = 1L;
        Customer customer = new Customer(
                id, "Biri", "biri@gmail.com", 45, "MALE"
        );
        when(customerDAO.selectCustomerById(id)).thenReturn(Optional.of(customer));

        //When
        Customer actualCustomer = underTest.getCustomerById(id);

        //Then
        assertEquals(customer, actualCustomer);
    }

    @Test
    void willThrowWhenGetCustomerByIdReturnsEmptyOptional() {
        //Given
        Long id = 1L;

        when(customerDAO.selectCustomerById(id)).thenReturn(Optional.empty());

        //When
        //Then
        assertThatThrownBy(() -> underTest.getCustomerById(id))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("customer with id [%s] does not exist".formatted(id));
    }

    @Test
    void addCustomer() {
        //Given
        String email = "bob@gmail.com";

        when(customerDAO.existsCustomerByEmail(email)).thenReturn(false);

        CustomerRegistrationRequest request = new CustomerRegistrationRequest(
                "Bob", email, 55, "MALE"
        );

        //When
        underTest.addCustomer(request);

        //Then
        ArgumentCaptor<Customer> customerArgumentCaptor = ArgumentCaptor.forClass(Customer.class);

        verify(customerDAO).insertCustomer(customerArgumentCaptor.capture());

        Customer capturedCustomer = customerArgumentCaptor.getValue();

        assertThat(capturedCustomer.getId()).isNull();
        assertThat(capturedCustomer.getName()).isEqualTo(request.name());
        assertThat(capturedCustomer.getEmail()).isEqualTo(request.email());
        assertThat(capturedCustomer.getAge()).isEqualTo(request.age());
    }

    @Test
    void willThrowWhenEmailExistsWhileAddCustomer() {
        //Given
        String email = "bob@gmail.com";

        when(customerDAO.existsCustomerByEmail(email)).thenReturn(true);

        CustomerRegistrationRequest request = new CustomerRegistrationRequest(
                "Bob", email, 55, "MALE"
        );

        //When
        assertThatThrownBy(() -> underTest.addCustomer(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("customer with email [%s] already exists".formatted(email));

        //Then
        verify(customerDAO, never()).insertCustomer(any());
    }

    @Test
    void deleteCustomer() {
        //Given
        Long id = 1L;
        Customer customer = new Customer(
                id, "Biri", "biri@gmail.com", 45, "MALE"
        );
        when(customerDAO.selectCustomerById(id)).thenReturn(Optional.of(customer));

        //When
        underTest.deleteCustomer(id);

        //Then
        verify(customerDAO).deleteCustomerById(id);
    }

    @Test
    void willThrowWhenCustomerDoesNotExistWhileDeleteCustomer() {
        //Given
        Long id = 1L;

        when(customerDAO.selectCustomerById(id)).thenReturn(Optional.empty());

        //When
        assertThatThrownBy(() -> underTest.deleteCustomer(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("customer with id [%s] does not exist".formatted(id));
        //Then
        verify(customerDAO, never()).deleteCustomerById(any());
    }

    @Test
    void canUpdateCustomerAllProperties() {
        //Given
        Long id = 1L;
        Customer customer = new Customer(
                id, "Biri", "biri@gmail.com", 45, "MALE"
        );
        when(customerDAO.selectCustomerById(id)).thenReturn(Optional.of(customer));

        String newEmail = "july@email.com";
        CustomerUpdateRequest request = new CustomerUpdateRequest(
                "July",
                newEmail,
                20,
                "MALE"
        );

        //This means that email is available to use
        when(customerDAO.existsCustomerByEmail(newEmail)).thenReturn(false);

        //When
        underTest.updateCustomer(id, request);

        //Then
        ArgumentCaptor<Customer> customerArgumentCaptor = ArgumentCaptor.forClass(Customer.class);
        verify(customerDAO).updateCustomer(customerArgumentCaptor.capture());
        Customer capturedCustomer = customerArgumentCaptor.getValue();

        assertThat(capturedCustomer.getName()).isEqualTo(request.name());
        assertThat(capturedCustomer.getEmail()).isEqualTo(request.email());
        assertThat(capturedCustomer.getAge()).isEqualTo(request.age());
    }

    @Test
    void canUpdateCustomerName() {
        //Given
        Long id = 1L;
        Customer customer = new Customer(
                id, "Biri", "biri@gmail.com", 45, "MALE"
        );
        when(customerDAO.selectCustomerById(id)).thenReturn(Optional.of(customer));

        CustomerUpdateRequest request = new CustomerUpdateRequest(
                "July",
                null,
                null,
                null
        );

        //When
        underTest.updateCustomer(id, request);

        //Then
        ArgumentCaptor<Customer> customerArgumentCaptor = ArgumentCaptor.forClass(Customer.class);
        verify(customerDAO).updateCustomer(customerArgumentCaptor.capture());
        Customer capturedCustomer = customerArgumentCaptor.getValue();

        assertThat(capturedCustomer.getName()).isEqualTo(request.name());
        assertThat(capturedCustomer.getEmail()).isEqualTo(customer.getEmail());
        assertThat(capturedCustomer.getAge()).isEqualTo(customer.getAge());
    }

    @Test
    void canUpdateCustomerEmail() {
        //Given
        Long id = 1L;
        Customer customer = new Customer(
                id, "Biri", "biri@gmail.com", 45, "MALE"
        );
        when(customerDAO.selectCustomerById(id)).thenReturn(Optional.of(customer));

        CustomerUpdateRequest request = new CustomerUpdateRequest(
                null,
                "judy@email.com",
                null,
                null
        );

        when(customerDAO.existsCustomerByEmail(request.email())).thenReturn(false);


        //When
        underTest.updateCustomer(id, request);

        //Then
        ArgumentCaptor<Customer> customerArgumentCaptor = ArgumentCaptor.forClass(Customer.class);
        verify(customerDAO).updateCustomer(customerArgumentCaptor.capture());
        Customer capturedCustomer = customerArgumentCaptor.getValue();

        assertThat(capturedCustomer.getName()).isEqualTo(customer.getName());
        assertThat(capturedCustomer.getEmail()).isEqualTo(request.email());
        assertThat(capturedCustomer.getAge()).isEqualTo(customer.getAge());
    }

    @Test
    void canUpdateCustomerAge() {
        //Given
        Long id = 1L;
        Customer customer = new Customer(
                id, "Biri", "biri@gmail.com", 45, "MALE"
        );
        when(customerDAO.selectCustomerById(id)).thenReturn(Optional.of(customer));

        CustomerUpdateRequest request = new CustomerUpdateRequest(
                null,
                null,
                57,
                null
        );

        //When
        underTest.updateCustomer(id, request);

        //Then
        ArgumentCaptor<Customer> customerArgumentCaptor = ArgumentCaptor.forClass(Customer.class);
        verify(customerDAO).updateCustomer(customerArgumentCaptor.capture());
        Customer capturedCustomer = customerArgumentCaptor.getValue();

        assertThat(capturedCustomer.getName()).isEqualTo(customer.getName());
        assertThat(capturedCustomer.getEmail()).isEqualTo(customer.getEmail());
        assertThat(capturedCustomer.getAge()).isEqualTo(request.age());
    }

    @Test
    void willThrowWhenTryingToUpdateCustomerEmailWhileAlreadyTaken() {
        //Given
        Long id = 1L;
        Customer customer = new Customer(
                id, "Biri", "biri@gmail.com", 45, "MALE"
        );
        when(customerDAO.selectCustomerById(id)).thenReturn(Optional.of(customer));

        CustomerUpdateRequest request = new CustomerUpdateRequest(
                null,
                "birisim@gmail.com",
                57,
                null
        );

        when(customerDAO.existsCustomerByEmail(request.email())).thenReturn(true);

        //When
        assertThatThrownBy(() -> underTest.updateCustomer(id, request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("email already taken");

        //Then
        verify(customerDAO, never()).updateCustomer(any());
    }

    @Test
    void willThrowWhenCustomerUpdateHasNoChanges() {
        //Given
        Long id = 1L;
        Customer customer = new Customer(
                id, "Biri", "biri@gmail.com", 45, "MALE"
        );
        when(customerDAO.selectCustomerById(id)).thenReturn(Optional.of(customer));

        CustomerUpdateRequest request = new CustomerUpdateRequest(
                customer.getName(),
                customer.getEmail(),
                customer.getAge(),
                customer.getGender()
        );

        //When
        assertThatThrownBy(() -> underTest.updateCustomer(id, request))
                .isInstanceOf(UpdateValidationRequest.class)
                .hasMessage("no changes were found");

        //Then
        verify(customerDAO, never()).updateCustomer(any());
    }
}