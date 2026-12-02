# MD05_SS13_Practice — Hệ sinh thái giám sát Prometheus từ A–Z

## 1. Tổng quan kiến trúc
Triển khai trọn bộ hệ thống giám sát cho cả **phần cứng máy chủ (Linux/VPS)** và **phần mềm ứng dụng (Spring Boot)** bằng Docker Compose:
- **`backend`** (Spring Boot `3.4.5`, Java `17`, cổng `8080`): bật Spring Boot Actuator + `micrometer-registry-prometheus`, mở endpoint `/actuator/prometheus`, `/actuator/health`, `/actuator/info` và API mẫu `/api/hello`.
- **`node-exporter`** (`prom/node-exporter:latest`, cổng `9100`): thu thập thông số CPU, RAM, Disk I/O, Network từ `/proc`, `/sys`, `/` của máy chủ.
- **`prometheus`** (`prom/prometheus:latest`, cổng `9090`): nạp [`prometheus.yml`](./prometheus.yml), định kỳ thu thập dữ liệu từ cả `node-exporter:9100` và `backend:8080/actuator/prometheus` qua mạng nội bộ Docker Compose.

## 2. Cấu trúc dự án
- [`docker-compose.yml`](./docker-compose.yml) — Khởi chạy đồng thời 3 dịch vụ `backend`, `node-exporter`, `prometheus`
- [`prometheus.yml`](./prometheus.yml) — Cấu hình `scrape_configs` (`node_exporter` & `spring_boot`)
- [`Dockerfile`](./Dockerfile) — Build đa tầng Spring Boot app bằng Gradle (`bootJar`)
- [`build.gradle`](./build.gradle) — Khai báo `spring-boot-starter-web`, `spring-boot-starter-actuator`, `micrometer-registry-prometheus`
- [`src/main/resources/application.yml`](./src/main/resources/application.yml) — Mở khóa `prometheus, health, info`
- [`src/main/java/com/monitoring/demo/MonitoringDemoApplication.java`](./src/main/java/com/monitoring/demo/MonitoringDemoApplication.java) — Ứng dụng Spring Boot mẫu
- [`src/test/java/com/monitoring/demo/ActuatorPrometheusTest.java`](./src/test/java/com/monitoring/demo/ActuatorPrometheusTest.java) — Test tự động xác thực `/actuator/prometheus`, `/actuator/health`, `/actuator/info`

## 3. Hướng dẫn khởi chạy
```bash
# Build và khởi chạy toàn bộ cụm giám sát
docker compose up -d --build

# Kiểm tra trạng thái container
docker compose ps
```
Mở trình duyệt truy cập:
- **Prometheus Targets Dashboard:** `http://localhost:9090/targets`
- **Spring Boot Prometheus Metrics:** `http://localhost:8080/actuator/prometheus`
- **Spring Boot Health & Info:** `http://localhost:8080/actuator/health`, `http://localhost:8080/actuator/info`
- **Node Exporter Metrics:** `http://localhost:9100/metrics`

## 4. Kết quả kiểm chứng thực tế
### Docker Compose Status
```text
NAME                       IMAGE                                                                     STATUS          PORTS
monitoring-backend         sha256:c8f4d5bc9d3f1fc20dc519f0b10de2a6cc4338572fabb894f5f42e171fff67c4   Up 45 seconds   0.0.0.0:8080->8080/tcp
monitoring-node-exporter   prom/node-exporter:latest                                                 Up 24 seconds   0.0.0.0:9100->9100/tcp
monitoring-prometheus      prom/prometheus:latest                                                    Up 24 seconds   0.0.0.0:9090->9090/tcp
```

### Prometheus Targets (`http://localhost:9090/api/v1/targets`)
```text
job           scrapeUrl                               health lastError
---           ---------                               ------ ---------
node_exporter http://node-exporter:9100/metrics       up
spring_boot   http://backend:8080/actuator/prometheus up
```

### Kiểm thử Spring Boot Endpoints & Metrics
- `GET http://localhost:8080/actuator/health`: `{"status":"UP", ...}`
- `GET http://localhost:8080/actuator/info`: `{"app":{"name":"Monitoring Demo Backend",...,"version":"1.0.0"}}`
- `GET http://localhost:8080/actuator/prometheus`: xuất đầy đủ metric JVM và HTTP request (`jvm_memory_used_bytes`, `http_server_requests_seconds_count`, ...).
- `GET http://localhost:9100/metrics`: `HTTP/1.1 200 OK`.
