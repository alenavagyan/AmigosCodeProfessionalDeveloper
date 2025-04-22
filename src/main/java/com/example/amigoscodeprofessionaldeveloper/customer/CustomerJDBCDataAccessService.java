package com.example.amigoscodeprofessionaldeveloper.customer;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository("jdbc")
public class CustomerJDBCDataAccessService implements CustomerDAO {

    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Customer> customerRowMapper;

    public CustomerJDBCDataAccessService(JdbcTemplate jdbcTemplate, RowMapper<Customer> customerRowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.customerRowMapper = customerRowMapper;
    }

    @Override
    public List<Customer> selectAllCustomers() {
        var sql = """
                SELECT id, name, email, age, gender
                FROM customer;
                """ ;

        return jdbcTemplate.query(sql, customerRowMapper);

    }

    @Override
    public Optional<Customer> selectCustomerById(Long id) {
        var sql = """
                SELECT id, name, email, age, gender
                FROM customer
                WHERE id = ?
                """ ;
        return jdbcTemplate
                .query(sql, customerRowMapper, id)
                .stream()
                .findFirst();
    }

    @Override
    public void insertCustomer(Customer customer) {
        var sql = """
                    INSERT INTO customer (name, email, age, gender)
                    VALUES (?, ?, ?, ?)
                    """;
        int result = jdbcTemplate.update(sql, customer.getName(), customer.getEmail(), customer.getAge(), customer.getGender());
        System.out.println("jdbcTemplate.update = " + result);
    }

    @Override
    public boolean existsCustomerByEmail(String email) {
        var sql = """
                SELECT id, name, email, age, gender
                FROM customer
                WHERE email = ?
                """ ;
        Optional<Customer> customer = jdbcTemplate
                .query(sql, customerRowMapper, email)
                .stream()
                .findFirst();
        return customer.isPresent();
    }

    @Override
    public boolean existsCustomerById(Long id) {
        var sql = """
                SELECT id, name, email, age, gender
                FROM customer
                WHERE id = ?
                """ ;
        Optional<Customer> customer = jdbcTemplate
                .query(sql, customerRowMapper, id)
                .stream()
                .findFirst();
        return customer.isPresent();
    }

    @Override
    public void deleteCustomerById(Long id) {
        var sql = """
                SELECT id, name, email, age, gender
                FROM customer
                WHERE id = ?
                """ ;
        Optional<Customer> customer = jdbcTemplate
                .query(sql, customerRowMapper, id)
                .stream()
                .findFirst();
        if (customer.isPresent()){
            jdbcTemplate.update("DELETE FROM customer WHERE id = ?", id);
        }

    }

    @Override
    public void updateCustomer(Customer updatedCustomer) {
        if (updatedCustomer.getName() != null) {
            String sql = "UPDATE customer SET name = ? WHERE id = ?";
            int result = jdbcTemplate.update(sql, updatedCustomer.getName(), updatedCustomer.getId());
            System.out.println("jdbcTemplate.update = " + result);
        }
        if (updatedCustomer.getEmail() != null) {
            String sql = "UPDATE customer SET email = ? WHERE id = ?";
            int result = jdbcTemplate.update(sql, updatedCustomer.getEmail(), updatedCustomer.getId());
            System.out.println("jdbcTemplate.update = " + result);
        }
        if (updatedCustomer.getAge() != null) {
            String sql = "UPDATE customer SET age = ? WHERE id = ?";
            int result = jdbcTemplate.update(sql, updatedCustomer.getAge(), updatedCustomer.getId());
            System.out.println("jdbcTemplate.update = " + result);
        }
        if (updatedCustomer.getGender() != null) {
            String sql = "UPDATE customer SET gender = ? WHERE id = ?";
            int result = jdbcTemplate.update(sql, updatedCustomer.getGender(), updatedCustomer.getId());
            System.out.println("jdbcTemplate.update = " + result);
        }
    }
}
