package com.example.amigoscodeprofessionaldeveloper.customer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomerRowMapperTest {


    @Test
    void mapRow() throws SQLException {
        //Given
        CustomerRowMapper customerRowMapper = new CustomerRowMapper();
        ResultSet rs = mock(ResultSet.class);
        when(rs.getLong("id")).thenReturn(1L);
        when(rs.getString("name")).thenReturn("John");
        when(rs.getString("email")).thenReturn("john@example.com");
        when(rs.getInt("age")).thenReturn(32);
        when(rs.getString("gender")).thenReturn("men");

        //When
        Customer actual = customerRowMapper.mapRow(rs, 1);

        //Then
        Customer expcted = new Customer(
                1L, "John", "john@example.com", 32, "men"
        );
        assertThat(actual).isEqualTo(expcted);
    }
}