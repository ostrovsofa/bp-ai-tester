# BP AI Tester

Веб-приложение на Java 17+ для анализа BPMN 2.0 и OpenAPI 3.x, автогенерации тестовых сценариев и сквозного выполнения цепочек API с визуализацией.

## Стек
- Backend: Spring Boot 3.x (WebFlux), Swagger Parser, Flowable BPMN, Reactor, JSON Schema Validator
- AI (локально): ONNX Runtime for Java
- UI: React + TypeScript + Vite, bpmn-js (BPMN), Mermaid (sequence — позже)
- Ограничения: только локальные/публичные модели; без внешних закрытых API

## Структура
- server — REST API (импорт BPMN/OpenAPI, анализ, запуск)
- ai — генерация тестовых данных (локальные модели ONNX)
- executor — исполнение цепочек, контекст данных, валидации
- connectors — HTTP-клиент, заготовка под GOST
- ui — фронтенд с визуализацией диаграмм, логов и запуском сценариев

## Быстрый старт (dev)
1) Требования: Java 17+, Maven 3.9+, Node 18+
2) Запустить backend:
   ```
   mvn -pl server spring-boot:run
   ```
   Backend будет на http://localhost:8080
3) Запустить frontend:
   ```
   cd ui
   npm i
   npm run dev
   ```
   UI будет на http://localhost:5173

## Импорт артефактов
- UI: кнопки Upload BPMN и Upload OpenAPI
- API:
  - POST /api/import/openapi (multipart file: file)
  - POST /api/import/bpmn (multipart file: file)
  - GET  /api/health

## Дальшие шаги
- Генерация связанного графа шагов (BPMN tasks ↔ OpenAPI endpoints)
- Прототип генерации тестовых данных (ai)
- Выполнение цепочки (executor) с передачей данных между шагами и валидацией контрактов
- Визуализация статусов шагов и логов

## GOST-шлюз
Поддержка будет добавлена в connectors (TLS over HTTPS, внешние инструменты). Для интеграции потребуются:
- openssl и curl с поддержкой GOST
- доверенный сертификат КриптоПРО
- параметры окружения и endpoint для https://api.gost.bankingapi.ru:8443/

## Лицензия
Apache-2.0 (предлагается)