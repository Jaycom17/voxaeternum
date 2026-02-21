# Voice Platform

## Descripcion del proyecto

Servicio Spring Boot para gestionar sesiones de llamada y agentes de voz. Incluye persistencia en PostgreSQL y endpoints REST.

## Ejecucion

1. Crea el archivo `.env` a partir de `.env.example` en la raiz del proyecto y ajusta valores si aplica.
2. Levanta la base de datos:

```bash
docker-compose up -d
```

3. Ejecuta la aplicacion:

```bash
./mvnw spring-boot:run
```

La aplicacion queda disponible en `http://localhost:8080`.
