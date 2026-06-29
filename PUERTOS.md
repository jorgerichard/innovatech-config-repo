# 🌐 Mapa de Puertos - Innovatech Solutions

```
╔══════════════════════════════════════════════════════════════════════════════╗
║                    INNOVATECH SOLUTIONS - PUERTOS                           ║
╚══════════════════════════════════════════════════════════════════════════════╝

┌─────────────────────────────────────────────────────────────────────────────┐
│ SERVICIOS DE INFRAESTRUCTURA                                                │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  Puerto 8888  ◄──►  CONFIG SERVER                                          │
│               Lee archivos YAML desde GitHub                                │
│               └─► https://github.com/jorgerichard/innovatech-config-repo  │
│                                                                             │
│  Puerto 8761  ◄──►  EUREKA SERVER (Service Registry)                       │
│               Dashboard: http://localhost:8761                             │
│               ┌─► API-GATEWAY                                              │
│               ├─► BFF-SERVICE                                              │
│               ├─► PROYECTOS-SERVICE                                        │
│               ├─► TAREAS-SERVICE                                           │
│               ├─► EQUIPOS-SERVICE                                          │
│               └─► SPRING-BOOT-ADMIN                                        │
│                                                                             │
│  Puerto 9090  ◄──►  SPRING BOOT ADMIN (Monitoreo)                          │
│               Dashboard: http://localhost:9090                             │
│               Monitorea todos los servicios registrados                     │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────┐
│ GATEWAY Y BFF                                                               │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  Puerto 8080  ◄──►  API GATEWAY                                             │
│               Punto de entrada para clientes                                │
│               ┌─► /api/proyectos    → 8082                                 │
│               ├─► /api/tareas       → 8083                                 │
│               ├─► /api/equipos      → 8084                                 │
│               └─► /api/bff/*        → 8081                                 │
│                                                                             │
│  Puerto 8081  ◄──►  BFF SERVICE (Backend for Frontend)                      │
│               Agregador de datos                                            │
│               ┌─► Dashboard: GET /api/bff/dashboard                        │
│               └─► Llamadas a:                                              │
│                   • proyectos-service (8082)                                │
│                   • tareas-service (8083)                                   │
│                   • equipos-service (8084)                                  │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────┐
│ MICROSERVICIOS DE NEGOCIO                                                   │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  Puerto 8082  ◄──►  PROYECTOS SERVICE                                       │
│               ├─► GET    /api/proyectos                                     │
│               ├─► GET    /api/proyectos/{id}                               │
│               ├─► POST   /api/proyectos                                     │
│               ├─► PUT    /api/proyectos/{id}                               │
│               └─► DELETE /api/proyectos/{id}                               │
│               Base de datos: MySQL (puerto 3307)                            │
│               Usuario: innovatech / innovatech                              │
│                                                                             │
│  Puerto 8083  ◄──►  TAREAS SERVICE                                          │
│               ├─► GET    /api/tareas                                        │
│               ├─► GET    /api/tareas/{id}                                  │
│               ├─► GET    /api/tareas/proyecto/{pid}                        │
│               ├─► POST   /api/tareas                                        │
│               └─► PATCH  /api/tareas/{id}/estado                           │
│               Base de datos: MySQL (puerto 3308)                            │
│               Usuario: innovatech / innovatech                              │
│               ⚙️  Comunicación con proyectos-service vía Feign Client       │
│               🔌 Circuit Breaker: Si proyectos-service falla                │
│                                                                             │
│  Puerto 8084  ◄──►  EQUIPOS SERVICE                                         │
│               ├─► GET    /api/equipos                                       │
│               ├─► GET    /api/equipos/{id}                                 │
│               ├─► GET    /api/equipos/proyecto/{pid}                       │
│               └─► POST   /api/equipos                                       │
│               Base de datos: MySQL (puerto 3309)                            │
│               Usuario: innovatech / innovatech                              │
│               ⚙️  Comunicación con proyectos-service vía Feign Client       │
│               🔌 Circuit Breaker: Si proyectos-service falla                │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────┐
│ BASES DE DATOS MySQL                                                        │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  Puerto 3307  ◄──►  MySQL PROYECTOS                                         │
│               Base de datos: proyecto_db                                    │
│               Tabla: proyectos (id, nombre, descripcion, tipo, estado...)  │
│               Contenedor: mysql-proyectos                                   │
│                                                                             │
│  Puerto 3308  ◄──►  MySQL TAREAS                                            │
│               Base de datos: tarea_db                                       │
│               Tabla: tareas (id, proyectoId, titulo, descripcion...)       │
│               Contenedor: mysql-tareas                                      │
│                                                                             │
│  Puerto 3309  ◄──►  MySQL EQUIPOS                                           │
│               Base de datos: equipo_db                                      │
│               Tabla: miembros (id, proyectoId, nombre, rol, email...)      │
│               Contenedor: mysql-equipos                                     │
│                                                                             │
│  Credenciales (todos):                                                      │
│  ├─► Root: root / root                                                      │
│  └─► Usuario: innovatech / innovatech                                       │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘

╔══════════════════════════════════════════════════════════════════════════════╗
║ FLUJO DE SOLICITUD                                                           ║
╠══════════════════════════════════════════════════════════════════════════════╣
║                                                                              ║
║ 1. Cliente hace solicitud a Puerto 8080 (API Gateway)                        ║
║    └─► GET http://localhost:8080/api/proyectos                              ║
║                                                                              ║
║ 2. API Gateway enruta basado en Path                                         ║
║    └─► Usa Eureka para encontrar proyectos-service                           ║
║                                                                              ║
║ 3. proyectos-service procesa la solicitud (Puerto 8082)                      ║
║    └─► Consulta MySQL en Puerto 3307                                        ║
║                                                                              ║
║ 4. Respuesta regresa al cliente                                              ║
║    └─► A través de API Gateway                                              ║
║                                                                              ║
║ ------- CASO BFF (Agregador) -------                                         ║
║                                                                              ║
║ 1. Cliente: GET http://localhost:8080/api/bff/dashboard                      ║
║                                                                              ║
║ 2. API Gateway → BFF Service (Puerto 8081)                                   ║
║                                                                              ║
║ 3. BFF Service hace 3 llamadas paralelas:                                    ║
║    ├─► Feign: proyectos-service (8082)  ◄─► MySQL 3307                     ║
║    ├─► Feign: tareas-service (8083)     ◄─► MySQL 3308                     ║
║    └─► Feign: equipos-service (8084)    ◄─► MySQL 3309                     ║
║                                                                              ║
║ 4. BFF agrega respuestas y devuelve JSON unificado                           ║
║                                                                              ║
║ ⚠️  Si algún servicio falla:                                                 ║
║    └─► Circuit Breaker se activa → Devuelve valor por defecto (fallback)    ║
║                                                                              ║
╚══════════════════════════════════════════════════════════════════════════════╝

╔══════════════════════════════════════════════════════════════════════════════╗
║ VERIFICACIÓN RÁPIDA                                                          ║
╠══════════════════════════════════════════════════════════════════════════════╣
║                                                                              ║
║ Servicios arriba:                                                            ║
║ ✓ http://localhost:8761                  → Eureka (verde)                   ║
║ ✓ http://localhost:9090                  → Admin (dashboard)                ║
║ ✓ http://localhost:8080/api/proyectos    → Respuesta JSON                   ║
║ ✓ http://localhost:8081/api/bff/dashboard → Dashboard JSON                  ║
║                                                                              ║
║ Servicios registrados en Eureka:                                             ║
║ ├─ API-GATEWAY (verde) → http://localhost:8761                              ║
║ ├─ BFF-SERVICE (verde)                                                       ║
║ ├─ PROYECTOS-SERVICE (verde)                                                │
║ ├─ TAREAS-SERVICE (verde)                                                   │
║ ├─ EQUIPOS-SERVICE (verde)                                                  │
║ └─ SPRING-BOOT-ADMIN (verde)                                                │
║                                                                              ║
║ MySQL Bases de datos (Docker):                                              ║
║ ├─ docker ps | grep mysql  → 3 contenedores UP                              ║
║ └─ mysql -h localhost -P 3307 -u innovatech -p proyecto_db                  ║
║                                                                              ║
╚══════════════════════════════════════════════════════════════════════════════╝
```

## 🚦 Status de Puertos

| Puerto | Servicio | Estado | URL |
|--------|----------|--------|-----|
| 8888 | Config Server | Escuchando | - |
| 8761 | Eureka Server | Escuchando | http://localhost:8761 |
| 8080 | API Gateway | Escuchando | http://localhost:8080 |
| 8081 | BFF Service | Escuchando | http://localhost:8081 |
| 8082 | Proyectos Service | Escuchando | http://localhost:8082 |
| 8083 | Tareas Service | Escuchando | http://localhost:8083 |
| 8084 | Equipos Service | Escuchando | http://localhost:8084 |
| 9090 | Admin Server | Escuchando | http://localhost:9090 |
| 3307 | MySQL Proyectos | Docker | localhost:3307 |
| 3308 | MySQL Tareas | Docker | localhost:3308 |
| 3309 | MySQL Equipos | Docker | localhost:3309 |

## 📡 Verificar con netstat

```bash
netstat -ano | findstr :8080
netstat -ano | findstr :8761
netstat -ano | findstr :3307
```

## 🔍 Troubleshoot de Puertos

**Si un puerto está en uso:**
```bash
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

**Si Docker no conecta a MySQL:**
```bash
docker inspect mysql-proyectos | grep IPAddress
# Intenta conectar a esa IP en lugar de localhost
```

¡Todos los puertos están listos! 🎯
