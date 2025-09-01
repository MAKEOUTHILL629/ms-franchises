# Franchise Management API

## Descripción
RESTful API para gestionar redes de franquicias desarrollada con **Spring WebFlux** (programación reactiva) y **Clean Architecture** usando el scaffold de Bancolombia

##  Arquitectura
- **Clean Architecture** con separación de capas
- **Spring WebFlux** para programación reactiva
- **MongoDB** como base de datos NoSQL
- **Docker & Docker Compose** para containerización
- **OpenAPI 3** para documentación automática

##  Stack Tecnológico
- **Java 21**
- **Spring Boot 3.5.4**
- **Spring WebFlux** (Reactive)
- **Spring Data MongoDB Reactive**
- **MongoDB 7.0**
- **Gradle 9**
- **Docker & Docker Compose**
- **OpenAPI 3** (springdoc-openapi)
- **Lombok**

##  Prerrequisitos
- Java 17+
- Docker & Docker Compose
- Gradle 7.6+ (opcional, incluye wrapper)
- Git

##  Ejecución en Local

Para construir y ejecutar el proyecto localmente usando Docker, sigue estos pasos:
Construir el proyecto: Ejecuta el script `buildProject.bat` desde la raíz del proyecto. Este script se encargará de limpiar, compilar, empaquetar la aplicación y copiar el archivo .jar resultante al directorio deployment.

```powershell
.\buildProject.bat
```

Levantar los servicios con Docker Compose: Una vez que el script anterior finalice, navega al directorio deployment y ejecuta Docker Compose. Esto construirá la imagen de la aplicación y levantará el contenedor junto con la base de datos de MongoDB.

```powershell
cd deployment
docker-compose up --build
```

## Funcionalidades Principales ✅
- Crear franquicia
- Obtener franquicia por ID
- Actualizar nombre de franquicia
- Agregar sucursal a franquicia
- Actualizar nombre de sucursal
- Agregar producto a sucursal
- Modificar stock de producto
- Actualizar nombre de producto
- Eliminar producto de sucursal
- Consultar producto con mayor stock por sucursal de una franquicia

## Documentación de la API

La documentación de la API está disponible en formato OpenAPI 3. Puedes acceder a ella una vez que la aplicación esté en ejecución en `http://localhost:8080/swagger-ui.html`.

## Estructura del Proyecto

```text
ms-franchise/
├── applications/
│ └── app-service/ # Configuración Spring Boot
│ ├── src/main/java/
│ │ └── config/ # Configuraciones (UseCase, OpenAPI)
│ └── src/main/resources/
│ └── application.yml
├── deployment/
│ ├── docker-compose.yml # Definición de servicios Docker
│ └── Dockerfile # Imagen de la aplicación
├── domain/
│ ├── model/ # Entidades del dominio
│ │ ├── franchise/
│ │ ├── branch/
│ │ └── product/
│ └── usecase/ # Casos de uso del negocio
│ ├── franchise/
│ ├── branch/
│ └── product/
├── infrastructure/
│ ├── driven-adapters/
│ │ └── mongo-repository/ # Repositorios MongoDB
│ │ ├── franchise/
│ │ ├── branch/
│ │ └── product/
│ └── entry-points/
│ └── reactive-web/ # Controllers REST
│ ├── franchise/
│ ├── branch/
│ ├── product/
│ ├── common/ # DTOs comunes y utils
│ └── error/ # Manejo global de errores
├── build.gradle
└── README.md
```


## Diseño de la Base de Datos

La base de datos utiliza MongoDB con las siguientes colecciones principales:

- **Franchise**: Almacena información de las franquicias.
  - Campos: id, name, List<Branch> branches
  - Índices: id (primario)
  - Relaciones: Una franquicia tiene muchas sucursales (branches).
- **Branch**: Almacena información de las sucursales.
  - Campos: id, name, List<Product> products
  - Índices: id (primario), franchiseId (foráneo)
  - Relaciones: Una sucursal pertenece a una franquicia y tiene muchos productos.
- **Product**: Almacena información de los productos.
  - Campos: id, name, stock
  - Índices: id (primario), branchId (foráneo)
  - Relaciones: Un producto pertenece a una sucursal.
