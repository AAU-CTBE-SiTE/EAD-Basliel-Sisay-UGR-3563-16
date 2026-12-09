# Enterprise Order Intelligence

Spring Boot microservices for Git-backed configuration, Eureka discovery, a WebFlux API Gateway, MySQL orders, and Ollama-grounded order Q&A.

## Prerequisites

Java 21, MySQL 8, Git, Maven (or the included wrapper), and Ollama are required. Docker Desktop is not required. Docker is optional and only useful when `docker version` can reach a running daemon.

Run `ollama pull qwen2.5:0.5b` and ensure Ollama is serving at `http://localhost:11434`. This compact model is sufficient because the application retrieves the database facts itself and uses Ollama only to phrase the grounded answer.

## Configure the Git configuration repository

The `config-repo` directory contains the exact YAML files that must live in a separate GitHub repository named `enterprise-lab-config`.

1. Create that empty GitHub repository.
2. From this project root: `git init -b main config-repo`, then add the GitHub remote and push its contents.
3. Set `CONFIG_GIT_URI` to the Git clone URL. The configuration has demo-only MySQL credentials; replace them through environment variables for any non-demo use.

## Local run

If the wrapper cannot write to the default user cache, set a project-local cache first in PowerShell:

```powershell
$env:MAVEN_USER_HOME = "$PWD\.maven-cache"
$env:CONFIG_GIT_URI = "https://github.com/YOUR_USER/enterprise-lab-config.git"
```

Create MySQL database `enterprise_orders` and user `enterprise` with password `enterprise_demo_only`, or run `docker compose up mysql` when Docker is available. For a local MySQL installation, sign in interactively as an administrator (do not paste your administrator password into this project) and run:

```sql
CREATE DATABASE enterprise_orders;
CREATE USER 'enterprise'@'localhost' IDENTIFIED BY 'enterprise_demo_only';
GRANT ALL PRIVILEGES ON enterprise_orders.* TO 'enterprise'@'localhost';
FLUSH PRIVILEGES;
```

You do not need to create tables manually: `order-service` runs the Flyway migration and inserts the assignment dataset when it starts. Start the modules in this order:

```powershell
.\mvnw.cmd -pl config-server spring-boot:run
.\mvnw.cmd -pl discovery-server spring-boot:run
.\mvnw.cmd -pl api-gateway spring-boot:run
.\mvnw.cmd -pl order-service spring-boot:run
.\mvnw.cmd -pl customer-service spring-boot:run
.\mvnw.cmd -pl ai-qa-service spring-boot:run
```

All public calls go through Gateway at port 8080.

```powershell
Invoke-RestMethod http://localhost:8080/api/customers/101
Invoke-RestMethod http://localhost:8080/api/orders/analytics/customer/101/count
Invoke-RestMethod -Method Post http://localhost:8080/api/ai/questions -ContentType 'application/json' -Body '{"question":"How many orders does customer 101 have?"}'
Invoke-RestMethod -Method Post http://localhost:8080/api/ai/questions -ContentType 'application/json' -Body '{"question":"What has customer 102 ordered?"}'
```
