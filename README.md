# Java and Spring AI Labs

This repository contains the original JDBC Maven exercise and a separate Spring AI Ollama chat service.

## Spring AI Ollama lab

### Requirements and where they are met

1. **Run an Ollama model independently of Spring:** the `spring-ai-ollama` project uses `qwen2.5:0.5b`. Run `ollama run qwen2.5:0.5b "Reply with the word ready."` before starting the application to exercise Ollama directly.
2. **Create a Spring Boot project with the Spring AI Ollama starter:** `spring-ai-ollama/pom.xml` imports the Spring AI BOM and includes `spring-ai-starter-model-ollama` and Spring MVC.
3. **Explain the Spring AI types:** the concepts are described below.
4. **Build a `ChatClient`-backed service with constructor injection:** `ChatService` receives `ChatClient.Builder` in its constructor and builds the client.
5. **Expose and test an AI interaction over REST:** `ChatController` exposes `POST /api/chat`; MockMvc tests verify the JSON response and blank-message handling, while the curl command below exercises the live Ollama-backed endpoint.

### Concepts

- **`ChatModel`** is Spring AI's provider-neutral interface for sending prompts to a chat model and receiving responses.
- **`OllamaChatModel`** is the Ollama provider implementation of `ChatModel`. The starter configures it from the Ollama connection and model properties.
- **`ChatClient`** is Spring AI's fluent API for building and sending prompts through a `ChatModel`.
- **Spring Boot auto-configuration** uses the Ollama starter and application properties to create configured beans, including the Ollama chat model and `ChatClient.Builder`, for dependency injection.

### Prerequisites

- Java 21 or later
- Apache Maven 3.8 or later
- Ollama running locally at `http://localhost:11434`
- The model pulled locally: `ollama pull qwen2.5:0.5b`

### Run the independent Ollama check

```powershell
ollama run qwen2.5:0.5b "Reply with the word ready."
```

### Build and test

From the repository root:

```powershell
cd spring-ai-ollama
mvn test
```

### Start the Spring Boot application

```powershell
mvn spring-boot:run
```

The default Ollama URL and model are set in `spring-ai-ollama/src/main/resources/application.properties`. Override them with `OLLAMA_BASE_URL` and `OLLAMA_MODEL` environment variables if needed.

### Call the REST endpoint

In another PowerShell window:

```powershell
curl.exe -X POST http://localhost:8080/api/chat `
  -H "Content-Type: application/json" `
  -d '{"message":"Explain dependency injection in one sentence."}'
```

The successful response is JSON with an `answer` field. A missing or blank message returns HTTP 400. In Postman, use the same URL, `POST`, and a raw JSON body.

## JDBC lab

The original Maven project remains under `jdbc_connection/`. It reads optional database settings from environment variables or a local `.env` file. See its `pom.xml` and `src/main/java/com/site/App.java` for the implementation.
