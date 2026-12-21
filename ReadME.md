# ReplicateEngine

Reads MySQL's binary log (binlog) and prints every insert, update, delete, transaction and DDL change as it happens.

## Requirements

- Docker Desktop (running)
- Java 21

## Start MySQL

```
docker compose up -d
```

Starts MySQL 8.4 in a container called `replicate-mysql` on port 3306, with the binlog turned on.
On the first start it also runs `docker/mysql/init.sql`, which creates the `replicator` user and the `shop.customers` table.

Check that it's ready (STATUS should say `healthy`):

```
docker compose ps
```

## Run the reader

```
./mvnw -q compile exec:java
```

It connects and then waits for changes. Stop it with Ctrl+C.

## Make some changes to see output

In a second terminal, run the demo SQL file.

PowerShell:

```
Get-Content docker/mysql/demo-changes.sql | docker exec -i replicate-mysql mysql -uroot -proot
```

Git Bash / Linux / Mac:

```
docker exec -i replicate-mysql mysql -uroot -proot < docker/mysql/demo-changes.sql
```

Or open a MySQL shell and type SQL yourself (type `exit` to leave):

```
docker exec -it replicate-mysql mysql -uroot -proot shop
```

The reader only sees changes made while it's running.

## Stop MySQL

```
docker compose down
```

Keeps the data, so the next `docker compose up -d` starts where you left off.

## Reset everything

```
docker compose down -v
```

Deletes the container and its data. The next `docker compose up -d` starts fresh and runs `init.sql` again.
