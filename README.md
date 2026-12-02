# csv-batch-importer

Mini-proyecto de aprendizaje con **Spring Boot 4.2.0 / Spring Batch 6.1.0 / Java 21**.  
Lee un CSV, valida/filtra filas con un `ItemProcessor` y escribe en PostgreSQL usando chunk processing.

## Stack

- Java 21
- Spring Boot 4.2.0 (Spring Batch 6.1.0)
- Spring Data JPA + PostgreSQL 16
- Docker Compose (Postgres)

## Estructura relevante

- `BatchConfig.java`: define `csvReader`, `csvWriter`, `importCsvStep` y `importCsvJob`.
- `CsvItemProcessor.java`: filtra filas con `externalId` vacío/nulo (devuelve `null`).
- `ImportedRow.java` / `ImportedRowRepository.java`: entidad y persistencia JPA.
- `src/main/resources/input.csv`: CSV de entrada de ejemplo.
- `docker-compose.yml`: Postgres local en `localhost:5433`.

## Cómo levantarlo

1. Levantar Postgres:

```bash
docker compose up -d postgres
docker compose ps
```

2. Correr el job:

```bash
./mvnw spring-boot:run
```

El job se lanza al arrancar la app (`spring.main.web-application-type=none`).

## Cómo verificar

```bash
docker compose exec postgres psql -U batchuser -d batchdb -c \
  "select status, exit_code from batch_job_execution order by job_execution_id desc limit 1;"

docker compose exec postgres psql -U batchuser -d batchdb -c \
  "select count(*) from imported_row;"

docker compose exec postgres psql -U batchuser -d batchdb -c \
  "select read_count, write_count, filter_count, commit_count from batch_step_execution order by step_execution_id desc limit 1;"
```

Resultado esperado con el `input.csv` actual (6 filas, 1 inválida): job `COMPLETED`, 5 filas en `imported_row`, `filter_count=1`.

## Notas

- Spring Boot 4 parte el starter de Batch: se usa `spring-boot-starter-batch` + `spring-boot-starter-batch-jdbc` para que el `JobRepository` sea JDBC y se creen las tablas `BATCH_*`.
- Re-ejecutar el mismo job con los mismos parámetros después de `COMPLETED` tira `JobInstanceAlreadyCompleteException`. En dev, limpiar `imported_row` y tablas `BATCH_*` antes de re-correr.
- No correr dos jobs con el mismo `JobRepository`/nombre en paralelo.
