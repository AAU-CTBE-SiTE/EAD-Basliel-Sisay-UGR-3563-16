package com.services.customer;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
  private final JdbcClient jdbc;
  public CustomerController(JdbcClient jdbc) { this.jdbc = jdbc; }
  @GetMapping public List<Customer> all() { return jdbc.sql("select id, full_name, email from customers order by id").query(Customer.class).list(); }
  @GetMapping("/{id}") public Customer one(@PathVariable long id) {
    return jdbc.sql("select id, full_name, email from customers where id = :id").param("id", id).query(Customer.class).optional().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));
  }
  public record Customer(long id, String fullName, String email) {}
}
