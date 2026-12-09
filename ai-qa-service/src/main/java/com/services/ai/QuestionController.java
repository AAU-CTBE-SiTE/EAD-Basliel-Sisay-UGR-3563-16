package com.services.ai;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/ai")
public class QuestionController {
  private static final Pattern CUSTOMER = Pattern.compile("(?:customer\\s+)?(\\d+)", Pattern.CASE_INSENSITIVE);
  private static final Pattern PRODUCT = Pattern.compile("(?:product\\s+)?(\\d+)", Pattern.CASE_INSENSITIVE);
  private final RestClient orders;
  private final ChatClient chatClient;

  public QuestionController(@org.springframework.cloud.client.loadbalancer.LoadBalanced RestClient.Builder builder, ChatClient.Builder chatClient) {
    this.orders = builder.baseUrl("http://order-service").build();
    this.chatClient = chatClient.build();
  }
  @PostMapping("/questions") public Answer ask(@RequestBody Question request) {
    if (request == null || request.question() == null || request.question().isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "question is required");
    String text = request.question().toLowerCase(Locale.ROOT);
    Intent intent;
    Object facts;
    if (text.contains("how many") && text.contains("order")) {
      long customerId = requiredId(CUSTOMER, text, "customer id");
      facts = orders.get().uri("/api/orders/analytics/customer/{id}/count", customerId).retrieve().body(Object.class);
      intent = Intent.ORDER_COUNT;
    } else if (text.contains("who") && (text.contains("order") || text.contains("bought"))) {
      long productId = requiredId(PRODUCT, text, "product id");
      facts = orders.get().uri("/api/orders/analytics/product/{id}/customers", productId).retrieve().body(List.class);
      intent = Intent.PRODUCT_CUSTOMERS;
    } else if ((text.contains("what") || text.contains("which")) && (text.contains("order") || text.contains("bought"))) {
      long customerId = requiredId(CUSTOMER, text, "customer id");
      facts = orders.get().uri("/api/orders/analytics/customer/{id}/products", customerId).retrieve().body(List.class);
      intent = Intent.CUSTOMER_PRODUCTS;
    } else throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Supported questions ask order count by customer, products ordered by customer, or customers for a product ID.");
    String prompt = "Answer the question using only these database facts. Do not add facts. Question: " + request.question() + " Facts: " + facts;
    try { return new Answer(chatClient.prompt().user(prompt).call().content(), intent, facts, true); }
    catch (Exception ex) { return new Answer("Ollama is unavailable. Database result: " + facts, intent, facts, false); }
  }
  private long requiredId(Pattern pattern, String input, String label) { Matcher match = pattern.matcher(input); if (!match.find()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please include a " + label); return Long.parseLong(match.group(1)); }
  public record Question(String question) {}
  public record Answer(String answer, Intent intent, Object facts, boolean modelAvailable) {}
  public enum Intent { ORDER_COUNT, CUSTOMER_PRODUCTS, PRODUCT_CUSTOMERS }
}
