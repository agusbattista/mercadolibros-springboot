## MercadoLibros API

Este repositorio contiene una API hecha con Spring Boot que provee un CRUD de libros, sus autores y sus géneros literarios.

### Programa necesario para ejecutar la aplicación:

- Docker Desktop

### Para ejecutarla localmente

1. Clonar el repositorio

```bash
git clone git@github.com:agusbattista/mercadolibros-springboot.git
```

2. Entrar a la carpeta generada

```bash
cd mercadolibros-springboot
```

3. Levantar la aplicación completa

> [!IMPORTANT]
> Docker Desktop debe estar corriendo antes de ejecutar el siguiente comando

```bash
docker compose up -d
```

 Este comando hará lo siguiente:
 - Compilará el código Java con Maven
 - Construirá la imagen de Docker para la aplicación
 - Levantará todos los servicios (app + MySQL)

> [!NOTE]
> La primera vez que se ejecute, el proceso puede tardar unos minutos ya que debe descargar las dependencias necesarias.
> Una vez que se hayan descargado, las siguientes ejecuciones serán mucho más rápidas.

### Corroborar que funciona

La API estará disponible en:

<http://localhost:8080/api/books>

<http://localhost:8080/api/authors>

<http://localhost:8080/api/genres>

### Personalización de credenciales (opcional)

El proyecto viene configurado con credenciales por defecto para desarrollo local.

Para configurar tus propias credenciales podés copiar el archivo .env.example a .env de la siguiente manera:

```bash
cp .env.example .env
```

Luego, editar las variables a gusto.

> [!NOTE] 
> Si no se configuran estas variables, se utilizarán los valores por defecto definidos en **docker-compose.yml** y **application.properties**.

### Ejecución híbrida (desarrollo avanzado)

Si preferís ejecutar la aplicación con el JDK de Java 25 instalado en tu máquina y usar Docker sólo para la base de datos, podés hacer lo siguiente:

1. Asegurarte de tener Java 25 instalado y configurado en tu sistema (sugiero temurin25).

2. Levantar únicamente MySQL:

```bash
docker compose up -d mysql
```

3. Ejecutar la aplicación con Maven:

```bash
./mvnw spring-boot:run
```

> [!NOTE]
> Con este enfoque, la aplicación se conectará automáticamente a MySQL corriendo en Docker.
> 
> Es útil para desarrollar ya que no hace falta reconstruir la imagen Docker para probar los cambios en el código.

#### Reinicio automático

El proyecto incluye **Spring Boot DevTools**, que reinicia la aplicación cuando detecta clases recompiladas. Guardar un archivo no alcanza: también hay que compilarlo.

- **Con Maven:** mientras la aplicación corre con `./mvnw spring-boot:run`, compilar los cambios desde otra terminal:

```bash
./mvnw compile
```

### Endpoints disponibles

#### Libros (/api/books)
- `GET /api/books` - Listar todos los libros
- `GET /api/books/{uuid}` - Obtener un libro por su UUID
- `GET /api/books/isbn/{isbn}` - Obtener un libro por ISBN
- `GET /api/books/search` - Buscar libros por criterios (título, autores, género, editorial)
  - **Parámetros opcionales (query params):**
    - `title` - Buscar por título (búsqueda parcial, no es sensible a mayúsculas y minúsculas)
    - `authors` - Buscar por el nombre de alguno de sus autores (búsqueda parcial, no es sensible a mayúsculas y minúsculas)
    - `genre` - Buscar por género (búsqueda exacta por nombre, no es sensible a mayúsculas y minúsculas)
    - `publisher` - Buscar por editorial (búsqueda parcial, no es sensible a mayúsculas y minúsculas)
  - **Ejemplos:**
    - `/api/books/search?title=Design%20Patterns` - Libros cuyo título contenga "design patterns"
    - `/api/books/search?genre=FANTASÍA&authors=Patrick` - Libros de "patrick" del género "fantasía"
    - `/api/books/search` - Sin parámetros devuelve todos los libros
- `POST /api/books` - Crear un libro. Los autores se envían en `authorIds`: una lista con los UUID de autores existentes, sin repetir y ordenada por importancia
- `PUT /api/books/{uuid}` - Actualizar un libro
- `DELETE /api/books/{uuid}` - Eliminar un libro (borrado lógico / soft delete)

#### Autores (/api/authors)
- `GET /api/authors` - Listar todos los autores
- `GET /api/authors/{uuid}` - Obtener un autor por su UUID
- `GET /api/authors/search` - Buscar autores por su nombre
  - **Parámetros opcionales (query params):**
    - `name` - Buscar por nombre (búsqueda parcial, no es sensible a mayúsculas y minúsculas)
  - **Ejemplos:**
    - `/api/authors/search?name=tolkien` - Autores cuyo nombre contenga "tolkien"
    - `/api/authors/search` - Sin parámetros devuelve todos los autores
- `POST /api/authors` - Crear un autor. Se envían su nombre completo (`fullName`) y una breve biografía (`biography`)
- `PUT /api/authors/{uuid}` - Actualizar un autor
- `DELETE /api/authors/{uuid}` - Eliminar un autor (borrado lógico / soft delete)
- `PATCH /api/authors/{uuid}/restore` - Restaurar un autor eliminado lógicamente

#### Géneros (/api/genres)
- `GET /api/genres` - Listar todos los géneros literarios
- `GET /api/genres/{id}` - Obtener un género por su ID
- `GET /api/genres/code/{code}` - Obtener un género por su código exacto. Por ejemplo: CIENCIA_FICCION (no es sensible a mayúsculas y minúsculas)
- `GET /api/genres/search` - Buscar un género por su nombre.
  - **Ejemplo de búsqueda por nombre:**
    - `/api/genres/search?name=ciencia%20ficcion` - Buscar género por su nombre (búsqueda exacta, no es sensible a mayúsculas y minúsculas)
- `POST /api/genres` - Crear un género literario
- `PUT /api/genres/{id}` - Actualizar un género existente
- `DELETE /api/genres/{id}` - Eliminar un género (borrado lógico / soft delete)

> [!NOTE] 
> La API utiliza UUID como identificador para las operaciones de modificación y búsqueda específica en libros y autores, y un ID autoincremental para los géneros.
>
> Al crear un libro o un autor, el sistema le asigna un UUID (que se incluye en la respuesta) para futuras consultas o modificaciones.
>
> Si intenta crear un libro con un ISBN que existe pero fue eliminado lógicamente, el sistema lo restaurará y actualizará sus datos.
> 
> Al crear un género, el sistema le asigna un ID para futuras consultas o modificaciones.
> 
> Si intenta crear un género con un código que existe pero fue eliminado lógicamente, el sistema lo restaurará y actualizará sus datos.

### Normalización de Géneros

Para evitar la creación de géneros duplicados por errores de tipeo o diferencias en mayúsculas y minúsculas, la API implementa una normalización estricta al crear o actualizar géneros:
- Formateo: un nombre ingresado como `   cIenCia  FiCcÍon  ` es convertido automáticamente a `Ciencia Ficción`
- Código único: a partir del nombre se genera un código único en mayúsculas y con guiones bajos. Por ejemplo: `Ciencia Ficción` se convierte en `CIENCIA_FICCION`. Este código es utilizado para búsquedas exactas y para evitar duplicados.

### Integridad referencial entre libros y géneros
- Borrado protegido: no se permite eliminar un género si existen libros en el catálogo (activos o eliminados lógicamente) que estén asociados a él. En dicho caso, la API devolverá un error con su mensaje y código correspondiente.

### Integridad referencial entre libros y autores
- Un libro puede tener varios autores y un autor puede tener varios libros. Los autores se devuelven siempre en el orden en que se enviaron en `authorIds`.
- Borrado protegido: no se permite eliminar un autor si existen libros en el catálogo (activos o eliminados lógicamente) que estén asociados a él.

### Paginación y ordenamiento

Todos los endpoints que devuelven listas (`GET /api/books`, `GET /api/books/search`, `GET /api/authors`, `GET /api/authors/search` y `GET /api/genres`) soportan paginación y ordenamiento mediante query params.

#### Parámetros de paginación

- `page` - Número de página (comenzando desde 0). Por defecto: 0
- `size` - Cantidad de elementos por página. Por defecto: 5. Máximo: 50 (si se pide más, se devuelven 50)

> [!NOTE]
> Si `page` o `size` no son números válidos, se usa su valor por defecto.
>
> Una página posterior a la última devuelve una lista vacía. Si además es demasiado grande para la base de datos, la API responde `400`.

#### Parámetros de ordenamiento

- `sort` - Campo y dirección de ordenamiento en formato `campo,direccion`
  - Dirección puede ser `asc` (ascendente) o `desc` (descendente). Por defecto: `asc`
  - Se pueden aplicar múltiples ordenamientos agregando múltiples parámetros `sort`

Los campos permitidos dependen del recurso. Cualquier otro devuelve un error `400`:

| Recurso | Campos permitidos |
|---|---|
| Libros | `title`, `isbn`, `price`, `publisher`, `authors`, `genre.name` |
| Autores | `fullName` |
| Géneros | `name`, `code` |

`sort=authors` ordena por el nombre del autor principal (el primero de la lista).

Los empates se resuelven por orden de creación. Si no se envía `sort`, ese es también el orden de la lista. Así, los elementos no se repiten ni se omiten al pasar de página.

#### Ejemplos de uso

#### Paginación básica:

- `/api/books?page=0&size=2` - Primera página con 2 elementos
- `/api/books?page=1&size=5` - Segunda página con 5 elementos

#### Ordenamiento simple:

- `/api/books?sort=title,asc` - Ordenar por título ascendente
- `/api/books?sort=price,desc` - Ordenar por precio descendente

#### Ordenamiento múltiple:

- `/api/books?sort=genre.name,asc&sort=price,desc` - Ordenar por género ascendente, luego por precio descendente

#### Combinando paginación y ordenamiento:

- `/api/books?page=0&size=3&sort=price,asc` - Primera página con 3 elementos, ordenados por precio ascendente
- `/api/books/search?genre=Fantasía&page=0&size=2&sort=price,desc` - Búsqueda de género "Fantasía", primera página con 2 elementos, ordenados por precio descendente

#### Utilización de UUIDs en libros

Se implementaron identificadores únicos universales (UUID) para exponer los recursos. Principalmente por dos motivaciones:
1. **Seguridad:** evita que los IDs autoincrementales de la base de datos sean públicos, previniendo la enumeración secuencial de recursos por parte de terceros.
2. **Aprendizaje:** fue de utilidad como ejercicio de implementación técnica en Spring Boot.

### Utilización de ID autoincremental en géneros

En el caso de los géneros, se utiliza un ID autoincremental por dos motivos:
1. **Simplicidad:** dado que los géneros son una cantidad limitada y no se espera que sean expuestos públicamente, el uso de un ID autoincremental es más sencillo de implementar y manejar.
2. **Aprendizaje:** fue útil como ejercicio de implementación técnica en Spring Boot, permitiendo contrastarla con la implementación de UUIDs en los libros detallada anteriormente.

### Manejo de errores

Los errores se devuelven en formato JSON, con el código de estado HTTP correspondiente:

```JSON
{
  "timestamp": "2026-12-25T19:28:14.409951",
  "status": 400,
  "error": "Bad Request",
  "message": "No se puede ordenar por el campo 'foo'. Campos permitidos: name, code"
}
```

Si fallan las validaciones de los datos enviados, se agrega `errors` con los mensajes de cada campo:

```JSON
{
  "timestamp": "2026-12-25T19:28:14.447449",
  "status": 400,
  "error": "Validation error",
  "message": "La validación de datos falló",
  "errors": {
    "name": ["El nombre del género es obligatorio"]
  }
}
```

| Código | Cuándo ocurre |
|---|---|
| `400 Bad Request` | Datos o JSON inválidos, un parámetro obligatorio ausente o con formato incorrecto, un campo de ordenamiento no permitido o una página fuera de rango |
| `404 Not Found` | El recurso o la ruta no existen, o se envía un libro con un género o un autor inexistente |
| `405 Method Not Allowed` | El método HTTP no está disponible en esa ruta. El header `Allow` indica cuáles sí |
| `409 Conflict` | Ya existe un libro con ese ISBN o un género con ese nombre, o se intenta eliminar un género o un autor con libros asociados |
| `415 Unsupported Media Type` | Falta el header `Content-Type: application/json` o tiene otro valor |
| `500 Internal Server Error` | Error interno inesperado. El detalle queda en los logs de la aplicación |

### Formato de un libro (ejemplo)

```JSON
{
  "uuid": "15226072-bbe0-402c-8691-2da79692be1b",
  "isbn": "9788466357562",
  "title": "1984",
  "authors": [
    {
      "uuid": "7c9e6679-7425-40de-944b-e07fc1f90ae7",
      "fullName": "George Orwell"
    }
  ],
  "price": 8.99,
  "description": "La novela distópica más famosa sobre el totalitarismo y la vigilancia masiva.",
  "publisher": "Debolsillo",
  "genre": {
    "id": 4,
    "code": "FICCION",
    "name": "Ficción"
  },
  "imageUrl": "https://books.google.com/books/publisher/content?id=H8Y1EQAAQBAJ&printsec=frontcover&img=1&zoom=4&edge=curl&source=gbs_api"
}
```

### Datos de prueba

El proyecto contiene un **CommandLineRunner** que carga géneros, autores y libros con datos de prueba. Esto ocurre la primera vez que se ejecuta la aplicación o que se corren los tests.

Si la base de datos ya contiene libros (aunque estén eliminados lógicamente), no se cargarán datos de prueba.

La carga está habilitada por defecto. Para desactivarla, definí la variable de entorno `DATA_LOADER_ENABLED` en `false` (por ejemplo, en el archivo `.env`):

```bash
DATA_LOADER_ENABLED=false
```

> [!WARNING]
> Evite editar o borrar el archivo "src/main/resources/data/books.json" si no está seguro de cómo hacerlo o qué clases debe ajustar.

### Sobre la base de datos

El esquema se gestiona con migraciones de **Flyway**, ubicadas en `src/main/resources/db/migration`. Al iniciar la aplicación se ejecutan las que estén pendientes y luego Hibernate comprueba que las tablas coincidan con las entidades (`spring.jpa.hibernate.ddl-auto=validate`). Si no coinciden, la aplicación no arranca.

Para cambiar el esquema, además de modificar la entidad hay que agregar una migración con el siguiente número de versión. Por ejemplo: `V2__add_stock_to_books.sql`.

> [!WARNING]
> No se debe modificar una migración que ya fue ejecutada: Flyway detecta el cambio y la aplicación no arranca. Las correcciones se hacen en una migración nueva.

Si la base de datos fue creada antes de incorporar Flyway, se conservan sus datos: la primera vez se registra como versión 1 y solo se ejecutan las migraciones posteriores.

### Test

El proyecto contiene tests para las distintas capas de la aplicación (Controller, Service, Repository) así como para otras clases relevantes. Se pueden ejecutar con el siguiente comando:

```bash
./mvnw test
```

### Comandos útiles

```bash
# Detener Docker Compose manteniendo los datos
docker compose down

# Detener Docker Compose y eliminar volúmenes (limpieza completa de los datos)
docker compose down -v

# Reconstruir la aplicación luego de modificar el código
docker compose up -d --build

# Ver logs de la aplicación en tu terminal
docker compose logs -f app

# Cerrar los logs
# Ctrl + C en la terminal en la que se están mostrando

# Correr todos los tests, excepto el que levanta el contexto de Spring Boot (útil para desarrollo ágil)
./mvnw test -Dtest='*,!MercadolibrosSpringbootApplicationTests'
```

### Sobre el proyecto

> [!IMPORTANT]
> - Está en su segunda versión.
> - Está **completamente dockerizado:** sólo necesitás Docker Desktop para ejecutarlo, sin configuraciones manuales de Java o bases de datos.
> - Se pretende comenzar por lo más básico para luego poder iterar sobre ello, construyendo nuevas funcionalidades y mejorando las existentes. 
> - Se demuestra lo aprendido a través de los avances del proyecto.
