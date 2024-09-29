package com.example.amigoscodeprofessionaldeveloper;

import com.example.amigoscodeprofessionaldeveloper.customer.Customer;
import com.example.amigoscodeprofessionaldeveloper.customer.CustomerRepository;
import com.github.javafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

@SpringBootApplication
public class AmigosCodeProfessionalDeveloperApplication {

    public static void main(String[] args) {
        SpringApplication.run(AmigosCodeProfessionalDeveloperApplication.class, args);
    }

    @Bean
    CommandLineRunner runner(CustomerRepository customerRepository){
        return args -> {
            Faker faker = new Faker();
            Random random = new Random();
            String name1 = faker.name().firstName();
            String name2 = faker.name().lastName();

            Customer kevin = new Customer(
                    name1,
                    name1.toLowerCase() + "@gmail.com",
                    random.nextInt(16, 99)
            );

            Customer jamila = new Customer(
                    name2,
                    name2.toLowerCase() + "@gmail.com",
                    random.nextInt(16, 99)
            );

            List<Customer> customers = List.of(kevin, jamila);
            //customerRepository.saveAll(customers);
        };
    }


}
