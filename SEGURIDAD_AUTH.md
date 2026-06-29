# Seguridad y autenticacion JWT

Este proyecto mantiene el modelo original de microservicios:

```text
Frontend
  -> API Gateway
      -> auth-service
      -> bff-service
      -> proyectos-service
      -> tareas-service
      -> equipos-service
```

## Responsabilidades

- `auth-service`: administra usuarios, login, recuperacion de contrasena y emision de JWT.
- `api-gateway`: valida el JWT antes de enrutar solicitudes privadas.
- `bff-service`: mantiene su rol de Backend for Frontend y agregador del dashboard.
- `proyectos-service`, `tareas-service`, `equipos-service`: mantienen solo logica de negocio.

## Rutas publicas

```text
POST /api/auth/login
POST /api/auth/register
POST /api/auth/forgot-password
POST /api/auth/reset-password
POST /api/auth/validate-token
POST /api/auth/logout
```

## Rutas protegidas

Estas rutas deben enviar el header:

```text
Authorization: Bearer <token>
```

Rutas protegidas:

```text
/api/bff/**
/api/proyectos/**
/api/tareas/**
/api/equipos/**
```

## Puertos agregados

```text
8085 auth-service
3310 mysql-auth
```

## Credencial inicial de desarrollo

```text
Usuario: admin@innovatech.cl
Contrasena: Admin123
```

`auth-service` crea este usuario automaticamente si no existe.

## Configuracion centralizada

Se agrego `CONFIG_GITHUB_FILES/auth-service.yml`.

Tambien se agrego `security.jwt.secret` en:

- `CONFIG_GITHUB_FILES/auth-service.yml`
- `CONFIG_GITHUB_FILES/api-gateway.yml`

Ambos deben compartir el mismo secreto para que el token generado por `auth-service` pueda ser validado por `api-gateway`.

## Flujo de login

```text
1. Frontend envia email/password a /api/auth/login.
2. API Gateway deja pasar la ruta porque /api/auth/** es publica.
3. auth-service valida usuario y contrasena.
4. auth-service devuelve un JWT.
5. Frontend guarda el JWT.
6. Frontend envia Authorization: Bearer <token> en solicitudes privadas.
7. API Gateway valida el JWT.
8. Si el token es valido, Gateway enruta al microservicio correspondiente.
9. Si el token falta o es invalido, Gateway responde 401.
```
