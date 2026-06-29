# 🏗️ Arquitectura Innovatech Solutions

```
innovatech-solutions/
├── docker-compose.yml                    # MySQL x 3
├── config-server/                        # Puerto 8888
│   ├── pom.xml
│   └── src/main/java/com/innovatech/configserver/
│       └── ConfigServerApplication.java
│
├── eureka-server/                        # Puerto 8761
│   ├── pom.xml
│   └── src/main/java/com/innovatech/eurekaserver/
│       └── EurekaServerApplication.java
│
├── api-gateway/                          # Puerto 8080
│   ├── pom.xml
│   └── src/main/java/com/innovatech/apigateway/
│       └── ApiGatewayApplication.java
│
├── spring-boot-admin/                    # Puerto 9090
│   ├── pom.xml
│   └── src/main/java/com/innovatech/admin/
│       └── SpringBootAdminApplication.java
│
├── bff-service/                          # Puerto 8081 - Backend for Frontend
│   ├── pom.xml
│   └── src/main/java/com/innovatech/bff/
│       ├── BffServiceApplication.java
│       ├── client/
│       │   ├── ProyectoClient.java       # Feign Client
│       │   ├── TareaClient.java          # Feign Client
│       │   └── EquipoClient.java         # Feign Client
│       ├── service/
│       │   └── DashboardAggregatorService.java  # Con Circuit Breaker
│       └── controller/
│           └── DashboardController.java
│
├── proyectos-service/                    # Puerto 8082
│   ├── pom.xml
│   └── src/main/java/com/innovatech/proyectos/
│       ├── ProyectosServiceApplication.java
│       ├── model/
│       │   └── Proyecto.java
│       ├── dto/
│       │   └── ProyectoRequest.java
│       ├── repository/
│       │   └── ProyectoRepository.java
│       ├── factory/
│       │   └── ProyectoFactory.java      # Factory Pattern
│       ├── service/
│       │   └── ProyectoService.java
│       └── controller/
│           └── ProyectoController.java
│
├── tareas-service/                       # Puerto 8083
│   ├── pom.xml
│   └── src/main/java/com/innovatech/tareas/
│       ├── TareasServiceApplication.java
│       ├── model/
│       │   └── Tarea.java
│       ├── dto/
│       │   └── TareaRequest.java
│       ├── repository/
│       │   └── TareaRepository.java
│       ├── client/
│       │   └── ProyectoClient.java       # Feign Client
│       ├── facade/
│       │   └── ProyectoClientFacade.java # Facade + Circuit Breaker
│       ├── service/
│       │   └── TareaService.java
│       └── controller/
│           └── TareaController.java
│
├── equipos-service/                      # Puerto 8084
│   ├── pom.xml
│   └── src/main/java/com/innovatech/equipos/
│       ├── EquiposServiceApplication.java
│       ├── model/
│       │   └── Miembro.java
│       ├── dto/
│       │   └── MiembroRequest.java
│       ├── repository/
│       │   └── MiembroRepository.java
│       ├── client/
│       │   └── ProyectoClient.java       # Feign Client
│       ├── adapter/
│       │   └── ProyectoServiceAdapter.java # Adapter + Circuit Breaker
│       ├── service/
│       │   └── MiembroService.java
│       └── controller/
│           └── MiembroController.java
│
└── CONFIG_GITHUB_FILES/                  # Archivos para subir a GitHub
    ├── eureka-server.yml
    ├── api-gateway.yml
    ├── spring-boot-admin.yml
    ├── proyectos-service.yml
    ├── tareas-service.yml
    ├── equipos-service.yml
    └── bff-service.yml
```

## 📊 Diagrama de flujo

```
┌─────────────┐
│   Usuario   │
│  Frontend   │
└──────┬──────┘
       │
       v
┌──────────────────┐
│  API Gateway     │ (Puerto 8080)
│ (LoadBalancer)   │
└──────┬───────────┘
       │
       v
┌──────────────────────────────────────┐
│     BFF Service                      │ (Puerto 8081)
│  (Backend for Frontend)              │
│  + Dashboard Aggregator              │
│  + Circuit Breakers x3               │
└──┬────────────┬──────────┬───────────┘
   │            │          │
   v            v          v
┌──────────────┐ ┌─────────────────┐ ┌──────────────┐
│ Proyectos    │ │  Tareas Service │ │ Equipos      │
│ Service      │ │  (Puerto 8083)  │ │ Service      │
│ (Puerto 8082)│ │                 │ │ (Puerto 8084)│
└──────┬───────┘ │ + Facade        │ └──────┬───────┘
       │         │ + Circuit Breaker │      │
       │         │                 │      │
       │         └────────┬────────┘      │
       v                  v               v
┌──────────────┐ ┌──────────────────┐ ┌──────────────┐
│ MySQL        │ │ MySQL Tareas DB  │ │ MySQL        │
│ Proyectos DB │ │ (Puerto 3308)    │ │ Equipos DB   │
│ (Puerto 3307)│ │                  │ │ (Puerto 3309)│
└──────────────┘ └──────────────────┘ └──────────────┘

                  Infraestructura:
                  
┌──────────────────┐  ┌───────────────┐  ┌──────────────────┐
│ Eureka Server    │  │ Config Server │  │ Spring Boot Admin│
│ (Puerto 8761)    │  │ (Puerto 8888) │  │ (Puerto 9090)    │
│ Service Registry │  │ GitHub        │  │ Monitoring       │
└──────────────────┘  └───────────────┘  └──────────────────┘
```

## 🔐 Patrones de Diseño Implementados

### 1. **Factory Pattern**
- `ProyectoFactory`: Crea instancias de `Proyecto` con valores por defecto

### 2. **Facade Pattern**
- `ProyectoClientFacade`: Encapsula la lógica de Circuit Breaker para tareas-service

### 3. **Adapter Pattern**
- `ProyectoServiceAdapter`: Adapta la comunicación con proyectos-service en equipos-service

### 4. **Circuit Breaker Pattern**
- `@CircuitBreaker` de Resilience4j en:
  - `tareas-service`: Valida disponibilidad de proyectos
  - `equipos-service`: Valida disponibilidad de proyectos
  - `bff-service`: Agregador con 3 circuit breakers

### 5. **Repository Pattern**
- Todos los microservicios usan `JpaRepository` para persistencia

### 6. **Microservices Pattern**
- Cada servicio tiene su propia base de datos MySQL
- Comunicación vía HTTP/REST con Feign Client
- Descubrimiento de servicios con Eureka

## 🚀 Stack Tecnológico

| Componente | Versión |
|-----------|---------|
| Spring Boot | 3.2.5 |
| Spring Cloud | 2023.0.2 |
| Java | 17 |
| Maven | 3.9.x |
| MySQL | 8.0 |
| Docker | Latest |

## 📦 Dependencias principales

- **spring-cloud-starter-config-server**: Config centralizada
- **spring-cloud-netflix-eureka-server**: Descubrimiento de servicios
- **spring-cloud-starter-gateway**: API Gateway
- **spring-cloud-starter-openfeign**: HTTP client declarativo
- **spring-cloud-starter-circuitbreaker-resilience4j**: Resiliencia
- **spring-boot-starter-data-jpa**: ORM Hibernate
- **mysql-connector-j**: Driver MySQL
- **lombok**: Reducción de boilerplate

## 🔄 Flujo de Comunicación

```
1. Cliente → API Gateway (puerto 8080)
   ↓
2. Gateway enruta a servicios según Path:
   - /api/proyectos → proyectos-service:8082
   - /api/tareas → tareas-service:8083
   - /api/equipos → equipos-service:8084
   - /api/bff/* → bff-service:8081
   ↓
3. Servicios se descubren mutuamente vía Eureka
   ↓
4. BFF agrega datos de los 3 microservicios
   ↓
5. Circuit Breaker protege llamadas remotas
   ↓
6. Cada servicio persiste en su propia BD MySQL
```

## ✅ Checklist de Implementación

- [x] docker-compose.yml con 3 MySQL
- [x] Config Server conectado a GitHub
- [x] Eureka Server para service discovery
- [x] API Gateway con rutas
- [x] Spring Boot Admin para monitoreo
- [x] proyectos-service con CRUD
- [x] tareas-service con Facade + Circuit Breaker
- [x] equipos-service con Adapter + Circuit Breaker
- [x] bff-service con Dashboard Aggregator
- [x] 7 archivos YAML en CONFIG_GITHUB_FILES/
- [x] Documentación completa

¡El proyecto está listo para ejecutarse! 🎉
