# Stack

## Backend
- Java 21 + Spring Boot 3.5.16 (Web, Data JPA, Validation)
- Base de datos: MySQL 8.4 (servicio de Railway)
- Build: Maven; imagen Docker en dos etapas (Maven → JRE)
- Pruebas: JUnit 5 + Mockito + AssertJ (spring-boot-starter-test)

## Worker de correos (serverless)
- Cloudflare Workers (JavaScript, módulos ES) + Wrangler 4
- Envío de correos con la API de Resend (plan gratis, remitente onboarding@resend.dev)
- Pruebas: node:test (incluido en Node)

## Agente de IA
- Python 3.12 + CrewAI ≥ 1.12 con el conector nativo de Gemini (modelo gemini-3.5-flash-lite)
- API web: FastAPI + Uvicorn
- Llamadas al backend: requests
- Pruebas: unittest (incluido en Python) con unittest.mock

## Frontend
- HTML + CSS + JavaScript sin frameworks
- Publicado como archivos estáticos en Cloudflare Workers (Wrangler)
- Pruebas: node:test sobre las funciones de utilidades.js

## Despliegue
- Railway CLI 5: backend, MySQL y agente
- Wrangler CLI 4: Worker de correos y frontend
