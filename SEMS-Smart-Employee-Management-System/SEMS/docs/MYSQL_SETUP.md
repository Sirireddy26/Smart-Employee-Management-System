# Switching from SQLite to MySQL

SEMS ships configured to run against an embedded **SQLite** database so the
whole project works on any machine with nothing installed beyond a JDK --
no database server, no service to start, no connection string to configure.

The entire data-access layer (`com.sems.dao.*`) is written against plain
`java.sql.Connection` / `PreparedStatement`, with no SQLite-specific syntax
anywhere outside of `DBConnection.java` and the upsert statements in
`AttendanceDAO` / `PayrollDAO`. That means moving to a real MySQL server for
a production-style deployment is a small, contained change:

## 1. Create the database

Run `docs/mysql_schema.sql` against your MySQL server:

```bash
mysql -u root -p < docs/mysql_schema.sql
```

This creates a `sems_db` database with the same six tables as the SQLite
version, using MySQL types (`ENUM`, `DECIMAL`, `AUTO_INCREMENT`, etc.).

## 2. Add the MySQL Connector/J driver to your classpath

Download `mysql-connector-j-<version>.jar` from MySQL's website and place it
in the `lib/` folder alongside `sqlite-jdbc-3.42.0.0.jar`, then include it
in the `-cp` argument in `build.sh` / `run.sh` (or `build.bat` / `run.bat`
on Windows).

## 3. Point `DBConnection` at MySQL

Open `src/main/java/com/sems/util/DBConnection.java` and replace the JDBC
URL:

```java
// SQLite (current):
private static final String JDBC_URL = "jdbc:sqlite:" + DB_FILE;

// MySQL:
private static final String JDBC_URL =
        "jdbc:mysql://localhost:3306/sems_db?useSSL=false&serverTimezone=UTC";
```

You'll also want to load credentials via `DriverManager.getConnection(url, user, password)`
instead of the no-argument overload used for the local SQLite file.

## 4. Two small SQL-dialect differences to update

- `AttendanceDAO.markAttendance()` and `PayrollDAO.insertOrReplace()` use
  SQLite's `ON CONFLICT ... DO UPDATE` upsert syntax. MySQL's equivalent is
  `INSERT ... ON DUPLICATE KEY UPDATE`.
- `DatabaseInitializer.runSchema()` splits `schema.sql` on `;` and executes
  each statement individually, which works for both engines, but you should
  point it at `docs/mysql_schema.sql` instead of the bundled
  `src/main/resources/schema.sql` if you want the initializer to also
  auto-create tables on MySQL.

Everything else -- every DAO, every service, every Swing panel -- works
unchanged against either database, because they only ever talk to the
`java.sql` interfaces.
