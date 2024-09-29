package com.example.amigoscodeprofessionaldeveloper.customer;

import java.util.List;
import java.util.Optional;

public interface CustomerDAO {

    List<Customer> selectAllCustomers();
    Optional<Customer> selectCustomerById(Long id);
    void insertCustomer(Customer customer);
    boolean existsCustomerByEmail(String email);
    boolean existsCustomerById(Long id);
    void deleteCustomerById(Long id);
    void updateCustomer(Customer updatedCustomer);
}
