# StudyBuddy

Plataforma de preguntas y respuestas entre alumnos de un instituto. Trabajo final del curso Desarrollo de Aplicaciones en la Nube: el sistema se construye en local y se despliega en AWS con la arquitectura TO-BE del parcial.

## Qué hace

| Función | Requerimiento |
|---|---|
| Registro e inicio de sesión con JWT, roles ALUMNO y DOCENTE | Base |
| Preguntas y respuestas con bloque de código | RF-01 |
| Etiquetas (1 a 5 por pregunta), filtro por etiqueta y búsqueda por texto | RF-02 |
| Votos y validación: por un docente, por el autor de la pregunta o al llegar a 5 votos | RF-01, RF-03 |
| Portafolio público con las respuestas validadas de cada alumno | RF-03 |
| Imágenes adjuntas PNG, JPG o WEBP de hasta 5 MB (carpeta local o S3) | RF-01 |

## Estructura

```
backend/    Spring Boot 4.1, Java 21, MySQL 8.4, Flyway
frontend/   React 19 con Vite
infra/      script de arranque de EC2, política IAM y colección de Postman
docker-compose.yml   MySQL local
```

El backend es un solo servicio organizado por módulos funcionales (`auth`, `pregunta`, `respuesta`, `adjunto`, `portafolio`...). Cada módulo tiene su controlador, servicio y repositorio, así que separarlo en un servicio propio más adelante no obliga a reescribir el resto.

## Correr en local

Requisitos: JDK 21 o superior, Node 22 o superior y Docker Desktop.

1. Base de datos:

   ```
   docker compose up -d
   ```

2. Backend (en otra terminal). En PowerShell:

   ```
   cd backend
   $env:DATOS_DEMO="true"
   .\mvnw.cmd spring-boot:run
   ```

   Flyway crea las tablas al arrancar. Con `DATOS_DEMO=true` y la base vacía se cargan 5 usuarios y 7 preguntas de prueba. Verifica en http://localhost:8080/actuator/health.

3. Frontend:

   ```
   cd frontend
   npm install
   npm run dev
   ```

   Abre http://localhost:5173. Vite reenvía `/api` al backend en el puerto 8080.

### Apagar y volver a prender

Detén la base con el botón stop del grupo `studybuddy` en Docker Desktop (o `docker compose stop`) y préndela con play (o `docker compose start`). No uses `docker compose down` para el día a día: borra el contenedor, aunque los datos quedan en el volumen. `docker compose down -v` borra también los datos.

### Cuentas de demostración

Todas con la contraseña `demo12345`:

| Correo | Rol |
|---|---|
| docente@demo.pe | DOCENTE |
| ana@demo.pe, luis@demo.pe, carla@demo.pe, diego@demo.pe | ALUMNO |

Para registrar un docente nuevo hace falta el código de docente (`DOCENTE2026` en local, variable `CODIGO_DOCENTE`).

## Pruebas

```
cd backend
.\mvnw.cmd test
```

`RespuestaServiceTest` cubre los tres caminos de validación, el autor que intenta votarse y el voto duplicado.

La colección `infra/StudyBuddy.postman_collection.json` tiene todos los endpoints. El login guarda el token en la variable `token` de la colección.

## Variables de entorno del backend

| Variable | Local (por defecto) | AWS |
|---|---|---|
| DB_URL | jdbc:mysql://localhost:3307/studybuddy | jdbc:mysql://ENDPOINT-RDS:3306/studybuddy |
| DB_USER / DB_PASSWORD | root / root | admin / Parameter Store |
| JWT_SECRET | clave de desarrollo | Parameter Store, 32 caracteres o más |
| CODIGO_DOCENTE | DOCENTE2026 | Parameter Store |
| ALMACENAMIENTO | local | s3 |
| S3_BUCKET | vacío | bucket de adjuntos |
| CORS_ORIGIN | http://localhost:5173 | https://DOMINIO-CLOUDFRONT |
| DATOS_DEMO | false | true solo para la demo |

## Arquitectura en AWS

CloudFront sirve el frontend desde S3 y reenvía `/api/*` al Application Load Balancer. El balanceador reparte entre 1 y 3 instancias EC2 t3.small de un grupo de Auto Scaling que escala al 70 % de CPU. La base es RDS MySQL 8.4 en subred privada. Los adjuntos y el `.jar` viven en un bucket privado de S3. Las contraseñas salen de Parameter Store. Región us-east-2, sin NAT Gateway.

El paso a paso está en la guía de implementación del parcial (sección 11).
