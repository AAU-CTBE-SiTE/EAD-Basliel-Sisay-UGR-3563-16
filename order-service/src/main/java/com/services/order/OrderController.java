package com.services.order;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
  private final JdbcClient jdbc;
  public OrderController(JdbcClient jdbc) { this.jdbc = jdbc; }
  @GetMapping("/customers/{customerId}") public List<OrderSummary> orders(@PathVariable long customerId) {
    return jdbc.sql("select o.id, o.ordered_at, o.status, count(oi.id) item_count from orders o left join order_items oi on oi.order_id=o.id where o.customer_id=:id group by o.id,o.ordered_at,o.status order by o.id")
      .param("id", customerId).query(OrderSummary.class).list();
  }
  @GetMapping("/analytics/customer/{customerId}/count") public OrderCount count(@PathVariable long customerId) {
    Integer count = jdbc.sql("select count(*) from orders where customer_id=:id").param("id", customerId).query(Integer.class).single();
    return new OrderCount(customerId, count);
  }
  @GetMapping("/analytics/customer/{customerId}/products") public List<ProductOrder> customerProducts(@PathVariable long customerId) {
    return jdbc.sql("select c.id customer_id,c.full_name customer_name,p.id product_id,p.brand,p.name product_name,sum(oi.quantity) quantity from customers c join orders o on o.customer_id=c.id join order_items oi on oi.order_id=o.id join products p on p.id=oi.product_id where c.id=:id group by c.id,c.full_name,p.id,p.brand,p.name order by p.id")
      .param("id", customerId).query(ProductOrder.class).list();
  }
  @GetMapping("/analytics/product/{productId}/customers") public List<ProductOrder> productCustomers(@PathVariable long productId) {
    return jdbc.sql("select c.id customer_id,c.full_name customer_name,p.id product_id,p.brand,p.name product_name,sum(oi.quantity) quantity from customers c join orders o on o.customer_id=c.id join order_items oi on oi.order_id=o.id join products p on p.id=oi.product_id where p.id=:id group by c.id,c.full_name,p.id,p.brand,p.name order by c.id")
      .param("id", productId).query(ProductOrder.class).list();
  }
  @GetMapping("/products/{id}") public Product product(@PathVariable long id) {
    return jdbc.sql("select id,name,brand,unit_price from products where id=:id").param("id", id).query(Product.class).optional().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
  }
  public record OrderSummary(long id, java.time.LocalDate orderedAt, String status, int itemCount) {}
  public record OrderCount(long customerId, int orderCount) {}
  public record ProductOrder(long customerId, String customerName, long productId, String brand, String productName, int quantity) {}
  public record Product(long id, String name, String brand, BigDecimal unitPrice) {}
}
