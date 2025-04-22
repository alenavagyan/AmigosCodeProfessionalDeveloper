package com.example.amigoscodeprofessionaldeveloper.customer;

import com.example.amigoscodeprofessionaldeveloper.exception.DuplicateResourceException;
import com.example.amigoscodeprofessionaldeveloper.exception.ResourceNotFoundException;
import com.example.amigoscodeprofessionaldeveloper.exception.UpdateValidationRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerDAO customerDAO;


    public CustomerService(@Qualifier("jpa") CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    public List<Customer> getAllCustomers() {
        return customerDAO.selectAllCustomers();
    }

    public Customer getCustomerById(Long id){
        return customerDAO.selectCustomerById(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException("customer with id [%s] does not exist".formatted(id)
                        ));
    }

    public void addCustomer(CustomerRegistrationRequest customerRegistrationRequest) {
        //check if email exists
        String email = customerRegistrationRequest.email();
        if (customerDAO.existsCustomerByEmail(email)){
            throw new DuplicateResourceException("customer with email [%s] already exists".formatted(email));
        }
        Customer customer = new Customer(
                customerRegistrationRequest.name(),
                customerRegistrationRequest.email(),
                customerRegistrationRequest.age(),
                customerRegistrationRequest.gender()
        );
        customerDAO.insertCustomer(
                customer
        );
    }

    public void deleteCustomer(Long id) {
        customerDAO.selectCustomerById(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException("customer with id [%s] does not exist".formatted(id))
                );
        customerDAO.deleteCustomerById(id);
    }

    public void updateCustomer(Long id, CustomerUpdateRequest customerUpdateRequest) {

        Customer customer = getCustomerById(id);

        boolean changed = false;

        if (customerUpdateRequest.name() != null && !customerUpdateRequest.name().equals(customer.getName())) {
            customer.setName(customerUpdateRequest.name());
            changed = true;
        }
        if (customerUpdateRequest.email() != null && !customerUpdateRequest.email().equals(customer.getEmail())) {
            if (customerDAO.existsCustomerByEmail(customerUpdateRequest.email())){
                throw new DuplicateResourceException("email already taken");
            }
            customer.setEmail(customerUpdateRequest.email());
            changed = true;
        }
        if (customerUpdateRequest.age() != null && !customerUpdateRequest.age().equals(customer.getAge())) {
            customer.setAge(customerUpdateRequest.age());
            changed = true;
        }
        if (customerUpdateRequest.gender() != null && !customerUpdateRequest.gender().equals(customer.getGender())) {
            customer.setGender(customerUpdateRequest.gender());
            changed = true;
        }
        if (!changed) {
            throw new UpdateValidationRequest("no changes were found");
        }
        customerDAO.updateCustomer(customer);
    }
}
