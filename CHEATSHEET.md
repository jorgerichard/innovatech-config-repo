# 🎯 INNOVATECH SOLUTIONS - TARJETA DE REFERENCIA RÁPIDA

## ⚡ Inicio Rápido (30 segundos)

```bash
# 1. Bases de datos
docker compose up -d

# 2. Abre 8 terminales en VS Code y ejecuta:
# Terminal 1: cd config-server && mvn spring-boot:run
# Terminal 2: cd eureka-server && mvn spring-boot:run
# Terminal 3: cd spring-boot-admin && mvn spring-boot:run
# Terminal 4: cd proyectos-service && mvn spring-boot:run
# Terminal 5: cd tareas-service && mvn spring-boot:run
# Terminal 6: cd equipos-service && mvn spring-boot:run
# Terminal 7: cd bff-service && mvn spring-boot:run
# Terminal 8: cd api-gateway && mvn spring-boot:run

# 3. Verifica
curl http://localhost:8761
```

---

## 📍 Puertos

```
8888: Config Server
8761: Eureka Server          ← http://localhost:8761
9090: Admin Console          ← http://localhost:9090
8080: API Gateway            ← http://localhost:8080
8081: BFF Service
8082: Proyectos Service
8083: Tareas Service
8084: Equipos Service
3307: MySQL Proyectos
3308: MySQL Tareas
3309: MySQL Equipos
```

---

## 🔗 Endpoints

```
GET    /api/proyectos                  Lista proyectos
POST   /api/proyectos                  Crear proyecto
GET    /api/proyectos/{id}             Obtener proyecto
PUT    /api/proyectos/{id}             Actualizar proyecto
DELETE /api/proyectos/{id}             Eliminar proyecto

GET    /api/tareas                     Lista tareas
GET    /api/tareas/proyecto/{pid}      Tareas del proyecto
POST   /api/tareas                     Crear tarea
PATCH  /api/tareas/{id}/estado         Cambiar estado

GET    /api/equipos                    Lista miembros
GET    /api/equipos/proyecto/{pid}     Miembros del proyecto
POST   /api/equipos                    Agregar miembro

GET    /api/bff/dashboard              Dashboard agregado
```

---

## 📦 Requisitos

- Java 17+
- Maven 3.9+
- Docker Desktop
- Git

---

## 🏗️ Arquitectura

```
Cliente
  ↓
API Gateway (8080)
  ↓
├─ /api/proyectos    → proyectos-service (8082)
├─ /api/tareas       → tareas-service (8083)
├─ /api/equipos      → equipos-service (8084)
└─ /api/bff/*        → bff-service (8081)

Servicios se descubren vía Eureka (8761)
Config centralizada desde GitHub (Config Server 8888)
Monitoreo en Admin (9090)
```

---

## 🔍 Verificación

```bash
# Eureka: ¿Están los 7 servicios registrados?
http://localhost:8761

# Admin: ¿Está mostrando apps conectadas?
http://localhost:9090

# API: ¿Responde?
curl http://localhost:8080/api/proyectos

# BFF: ¿Agrega datos de 3 servicios?
curl http://localhost:8080/api/bff/dashboard
```

---

## 🆘 Problemas Comunes

| Problema | Solución |
|----------|----------|
| "Error connecting to database" | `docker ps` y `docker restart mysql-*` |
| "No instances available" | Espera 2-3 min, config-server debe estar arriba |
| "Connection refused 8888" | Verifica config-server está corriendo |
| "Port already in use" | `netstat -ano \| findstr :8080` y `taskkill` |
| YAML config no carga | Verifica GitHub tiene los 7 archivos |

---

## 💡 Características

- ✅ 8 servicios Spring Boot
- ✅ 3 MySQL independientes
- ✅ Service Discovery (Eureka)
- ✅ Config centralizada (GitHub)
- ✅ API Gateway
- ✅ Circuit Breaker (Resilience4j)
- ✅ Monitoreo (Admin)
- ✅ Patrones de diseño

---

## 📂 Carpeta Principal

```
C:\Users\jorge\Documents\innovatech-solutions\
```

---

## 📖 Leer Primero

1. **README.md** - Este archivo
2. **QUICKSTART.md** - Guía de 5 minutos
3. **INSTRUCCIONES_COMPLETAS.md** - Detallado
4. **ARQUITECTURA.md** - Diagramas

---

Creado: 2026-06-03 | 62 archivos | 1,827 líneas de código | Listo para ejecutar
