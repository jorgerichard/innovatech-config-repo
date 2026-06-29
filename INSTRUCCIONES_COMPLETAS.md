# 📋 Instrucciones para completar la configuración

## Paso 1: Agregar archivos YAML al repositorio GitHub

Ve a: https://github.com/jorgerichard/innovatech-config-repo

Sube estos 7 archivos en la raíz del repositorio:
- eureka-server.yml
- api-gateway.yml
- spring-boot-admin.yml
- proyectos-service.yml
- tareas-service.yml
- equipos-service.yml
- bff-service.yml

### Método 1: Usando GitHub Web
1. Click en "Add file" → "Create new file"
2. Pega el contenido de cada archivo
3. Click "Commit changes"

### Método 2: Usando Git (Recomendado)
```bash
cd innovatech-config-repo
# Copia los 7 archivos YAML a la carpeta raíz
git add *.yml
git commit -m "Agregar configuración centralizada para microservicios"
git push origin main
```

## Paso 2: Instalar Java 17 y Maven

### En Windows:

**Java 17:**
```powershell
# Ve a: https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html
# Descarga e instala el .exe
# Luego configura las variables de entorno

$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
[Environment]::SetEnvironmentVariable("JAVA_HOME", $env:JAVA_HOME, "Machine")
```

Verifica:
```bash
java -version
```

**Maven 3.9.x:**
```bash
# Ve a: https://maven.apache.org/download.cgi
# Descarga apache-maven-3.9.x-bin.zip
# Descomprime en C:\apache-maven

# Agrega a PATH
[Environment]::SetEnvironmentVariable("PATH", "$env:PATH;C:\apache-maven\bin", "Machine")
```

Verifica:
```bash
mvn -version
```

## Paso 3: Levantar Docker MySQL

Desde la carpeta `C:\Users\jorge\Documents\innovatech-solutions`:

```bash
docker compose up -d
```

Verifica que las 3 instancias estén activas:
```bash
docker ps
```

Deberías ver:
- mysql-proyectos (puerto 3307)
- mysql-tareas (puerto 3308)
- mysql-equipos (puerto 3309)

## Paso 4: Levantar los servicios en orden

**Terminal 1 - Config Server (Puerto 8888):**
```bash
cd C:\Users\jorge\Documents\innovatech-solutions\config-server
mvn spring-boot:run
```

Verifica: http://localhost:8888/eureka-server/default

**Terminal 2 - Eureka Server (Puerto 8761):**
```bash
cd C:\Users\jorge\Documents\innovatech-solutions\eureka-server
mvn spring-boot:run
```

Verifica: http://localhost:8761

**Terminal 3 - Spring Boot Admin (Puerto 9090):**
```bash
cd C:\Users\jorge\Documents\innovatech-solutions\spring-boot-admin
mvn spring-boot:run
```

Verifica: http://localhost:9090

**Terminal 4 - Proyectos Service (Puerto 8082):**
```bash
cd C:\Users\jorge\Documents\innovatech-solutions\proyectos-service
mvn spring-boot:run
```

**Terminal 5 - Tareas Service (Puerto 8083):**
```bash
cd C:\Users\jorge\Documents\innovatech-solutions\tareas-service
mvn spring-boot:run
```

**Terminal 6 - Equipos Service (Puerto 8084):**
```bash
cd C:\Users\jorge\Documents\innovatech-solutions\equipos-service
mvn spring-boot:run
```

**Terminal 7 - BFF Service (Puerto 8081):**
```bash
cd C:\Users\jorge\Documents\innovatech-solutions\bff-service
mvn spring-boot:run
```

**Terminal 8 - API Gateway (Puerto 8080):**
```bash
cd C:\Users\jorge\Documents\innovatech-solutions\api-gateway
mvn spring-boot:run
```

## Paso 5: Verificar que todo está registrado en Eureka

Abre: http://localhost:8761

Deberías ver:
- API-GATEWAY
- BFF-SERVICE
- PROYECTOS-SERVICE
- TAREAS-SERVICE
- EQUIPOS-SERVICE
- SPRING-BOOT-ADMIN

## Paso 6: Probar los endpoints

### Crear Proyecto
```bash
POST http://localhost:8080/api/proyectos
Content-Type: application/json

{
  "nombre": "Portal de Clientes",
  "descripcion": "Plataforma web para gestión de solicitudes",
  "tipo": "WEB",
  "estado": "IN_PROGRESS"
}
```

### Crear Tarea (con Proyecto ID 1)
```bash
POST http://localhost:8080/api/tareas
Content-Type: application/json

{
  "proyectoId": 1,
  "titulo": "Implementar autenticación",
  "descripcion": "JWT y gestión de sesiones",
  "prioridad": "HIGH",
  "estado": "IN_PROGRESS"
}
```

### Crear Miembro de Equipo
```bash
POST http://localhost:8080/api/equipos
Content-Type: application/json

{
  "proyectoId": 1,
  "nombre": "Sofia Martinez",
  "rol": "Tech Lead",
  "email": "sofia@innovatech.io",
  "timezone": "Europe/Madrid"
}
```

### Ver Dashboard BFF
```bash
GET http://localhost:8080/api/bff/dashboard
```

Respuesta esperada:
```json
{
  "totalProjects": 1,
  "activeTasks": 1,
  "teamMembers": 1,
  "recentProjects": [...]
}
```

## Paso 7: Probar Circuit Breaker

Intenta estos pasos:

1. Listar tareas (funciona):
   ```bash
   GET http://localhost:8080/api/tareas
   ```

2. Detén proyectos-service

3. Intenta crear una tarea:
   ```bash
   POST http://localhost:8080/api/tareas
   
   {
     "proyectoId": 1,
     "titulo": "Prueba",
     "descripcion": "Test",
     "prioridad": "HIGH",
     "estado": "PENDING"
   }
   ```

   Deberías recibir: "El proyecto asociado no existe o no está disponible"

4. Ver dashboard:
   ```bash
   GET http://localhost:8080/api/bff/dashboard
   ```

   Deberías recibir vacíos los proyectos (fallback activado).

## URLs principales

| Servicio              | URL                                    |
|----------------------|----------------------------------------|
| Eureka               | http://localhost:8761                  |
| Spring Boot Admin    | http://localhost:9090                  |
| API Gateway          | http://localhost:8080                  |
| BFF Dashboard        | http://localhost:8080/api/bff/dashboard|
| Proyectos            | http://localhost:8080/api/proyectos    |
| Tareas               | http://localhost:8080/api/tareas       |
| Equipos              | http://localhost:8080/api/equipos      |

## Solución de problemas

**Si los servicios no se registran en Eureka:**
1. Verifica que config-server está corriendo (8888)
2. Verifica que los archivos YAML están en GitHub
3. Verifica la conexión a internet

**Si falla la conexión a MySQL:**
1. Verifica: `docker ps`
2. Reinicia: `docker restart mysql-proyectos mysql-tareas mysql-equipos`

**Si falla al compilar:**
```bash
mvn clean install
```

¡Listo! Tu arquitectura de microservicios con Spring Cloud está completa 🚀
