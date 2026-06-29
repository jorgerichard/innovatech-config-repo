# ⚡ Quickstart - Levantar el Sistema

## Requisitos previos

✅ Java 17 instalado
✅ Maven 3.9+ instalado
✅ Docker Desktop instalado
✅ Git instalado
✅ Archivos YAML subidos a GitHub (innovatech-config-repo)

## 1️⃣ Levantar MySQL (una sola vez)

```bash
cd C:\Users\jorge\Documents\innovatech-solutions

docker compose up -d

# Verificar
docker ps
```

Espera a que los 3 contenedores estén en estado "Up".

## 2️⃣ Abrir 8 terminales en VS Code

En VS Code, abre una terminal por cada servicio.

### Terminal 1: Config Server
```bash
cd config-server
mvn spring-boot:run
```
**Espera a que veas:** `Tomcat started on port(s): 8888`

### Terminal 2: Eureka Server  
```bash
cd eureka-server
mvn spring-boot:run
```
**Espera a que veas:** `Tomcat started on port(s): 8761`

Abre: http://localhost:8761

### Terminal 3: Spring Boot Admin
```bash
cd spring-boot-admin
mvn spring-boot:run
```
**Espera a que veas:** `Tomcat started on port(s): 9090`

Abre: http://localhost:9090

### Terminal 4: Proyectos Service
```bash
cd proyectos-service
mvn spring-boot:run
```

### Terminal 5: Tareas Service
```bash
cd tareas-service
mvn spring-boot:run
```

### Terminal 6: Equipos Service
```bash
cd equipos-service
mvn spring-boot:run
```

### Terminal 7: BFF Service
```bash
cd bff-service
mvn spring-boot:run
```

### Terminal 8: API Gateway
```bash
cd api-gateway
mvn spring-boot:run
```
**Espera a que veas:** `Tomcat started on port(s): 8080`

## 3️⃣ Verificar que todo funciona

**Ir a Eureka Dashboard:**
```
http://localhost:8761
```

Deberías ver **7 servicios registrados** (sin config-server que no se registra).

**Ver monitoreo:**
```
http://localhost:9090
```

## 4️⃣ Pruebas rápidas

**Crear proyecto:**
```bash
curl -X POST http://localhost:8080/api/proyectos \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Mi Primer Proyecto",
    "descripcion": "Descripción",
    "tipo": "WEB",
    "estado": "IN_PROGRESS"
  }'
```

**Listar proyectos:**
```bash
curl http://localhost:8080/api/proyectos
```

**Ver dashboard BFF:**
```bash
curl http://localhost:8080/api/bff/dashboard
```

## 🎯 Puertos del sistema

| Servicio | Puerto |
|----------|--------|
| Config Server | 8888 |
| Eureka | 8761 |
| API Gateway | 8080 |
| Spring Boot Admin | 9090 |
| BFF | 8081 |
| Proyectos | 8082 |
| Tareas | 8083 |
| Equipos | 8084 |
| MySQL Proyectos | 3307 |
| MySQL Tareas | 3308 |
| MySQL Equipos | 3309 |

## ⚠️ Si algo falla

**Config no carga:**
- Verifica que los 7 archivos YAML estén en GitHub
- Verifica la URL en `config-server/src/main/resources/application.yml`

**Servicios no aparecen en Eureka:**
- Espera 30 segundos después de iniciar config-server
- Verifica que config-server está corriendo (8888)
- Revisa logs en cada servicio

**MySQL no conecta:**
```bash
docker restart mysql-proyectos mysql-tareas mysql-equipos
```

**Puerto ya en uso:**
```bash
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

## 📚 Documentación

Ver archivos:
- `ARQUITECTURA.md` - Diagrama completo
- `INSTRUCCIONES_COMPLETAS.md` - Guía detallada
- `CONFIG_GITHUB_FILES/` - Archivos YAML para GitHub

## Desarrollo local (nota rápida)

Para desarrollo rápido en tu máquina he dejado dos mecanismos activos:

- El `Config Server` está configurado para usar la carpeta local `CONFIG_GITHUB_FILES` (perfil `native`) y seguirá disponible en `http://localhost:8888`.
- Además los servicios contienen overrides locales en `src/main/resources/application.yml` (datasource + `server.port`) para garantizar arranque independiente si el Config Server no responde.

Arrancar todo (Docker + servicios) desde la raíz:

```powershell
.\start-all-services.ps1
```

O sin abrir ventanas extra:

```powershell
.\start-all-services.ps1 -NoOpenWindows
```

Los overrides son intencionales para desarrollo; si prefieres usar solo el Config Server central más adelante, puedo revertir los overrides y dejar que todas las propiedades vengan exclusivamente del repo de configuración.

¡Listo! Tu sistema de microservicios está levantado 🚀
