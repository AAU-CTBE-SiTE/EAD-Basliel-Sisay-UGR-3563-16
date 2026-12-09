package com.services.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class DatasetContractTest {
  @Test void requiredQuestionContractIsStable() {
    var result = new OrderController.OrderCount(101, 3);
    assertEquals(101, result.customerId());
    assertEquals(3, result.orderCount());
  }
}
