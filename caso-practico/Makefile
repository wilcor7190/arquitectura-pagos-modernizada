.PHONY: help build test run docker-build docker-up docker-down docker-logs clean

# Default target
help:
	@echo ""
	@echo "Payments Service - Available targets:"
	@echo ""
	@echo "  make build          Compile the project (skips tests)"
	@echo "  make test           Run unit tests"
	@echo "  make run            Run locally with Maven (requires local DB/Kafka/Redis)"
	@echo "  make docker-build   Build Docker image"
	@echo "  make docker-up      Start all services with Docker Compose"
	@echo "  make docker-down    Stop all Docker Compose services"
	@echo "  make docker-logs    Follow logs from payments-service container"
	@echo "  make clean          Clean build artifacts"
	@echo ""

build:
	mvn -B clean compile -q

test:
	mvn -B test -Dtest='*Test' -DfailIfNoTests=false

run:
	mvn spring-boot:run -Dspring-boot.run.profiles=local

docker-build:
	docker build -t payments-service:latest .

docker-up:
	docker compose up -d
	@echo ""
	@echo "Services started. Waiting for health checks..."
	@echo "Swagger UI: http://localhost:8080/swagger-ui.html"
	@echo "Prometheus: http://localhost:8080/actuator/prometheus"
	@echo "Health:     http://localhost:8080/actuator/health"

docker-down:
	docker compose down

docker-logs:
	docker compose logs -f payments-service

clean:
	mvn -B clean
	docker compose down -v --remove-orphans 2>/dev/null || true
