# MoonRoof

MoonRoof has two applications and a shared Java library. The dashboard runs on the Raspberry Pi. Studio creates a SQLite database on your desktop for the dashboard to use.

| Module | What lives here | Maven output |
| --- | --- | --- |
| `core/` | Users, profiles, screens, weather data, PIN hashing, shared SQL, Spring JDBC repositories and database creation | `moonroof-core` library |
| `server/` | Spring Boot, Vaadin, login state, the carousel, weather client, static assets and frontend bundles | Executable `moonroof-server` JAR |
| `studio/` | JavaFX setup window for users and ordered screen layouts | Executable `moonroof-studio` JAR |

Both apps package Core. Deploy only the server JAR to the Pi. Studio runs independently and includes JavaFX libraries for the OS and CPU used to build it.

## Build from the repository root

Open the root `pom.xml` in your IDE and reload Maven. The project targets Java 27 by default. With JDK 21 or a Pi running Java 21, add `-Djava.version=21` to every Maven command. Use `clean` when changing Java versions to remove incompatible classes. Use `mvnw.cmd` on Windows.

```bash
./mvnw clean verify
```

For a smaller build, pick one command. The `-am` option also builds Core.

```bash
./mvnw -pl server -am clean package
./mvnw -pl studio -am clean package
./mvnw -pl core test
```

Maven writes to each module's `target/`. Eclipse and VS Code's m2e compiler use `target-ide/` in each module. If you have a local deployment script, change the source JAR to `server/target/moonroof-server-1.0-SNAPSHOT.jar`. The remote file can keep its existing `moonroof.jar` name.

## Run the dashboard

```bash
java -jar server/target/moonroof-server-1.0-SNAPSHOT.jar
```

Open [localhost on port 8181](http://localhost:8181). Set `PORT` to change the port. Pull down from the top of the carousel to sign in. The active profile applies to all tabs on the display.

The default database is `Data.db` in the **process working directory**. Starting from the repository root preserves the original location. To use an existing database elsewhere, set its absolute path before starting the server. For example, on the Pi with the JAR already deployed, run

```bash
MOONROOF_DB="$HOME/MoonRoof/Data.db" java -jar "$HOME/MoonRoof/moonroof.jar"
```

The file's parent directory must exist and be writable. If the dashboard shows sample accounts unexpectedly, check the path. The server adds the original sample accounts only on an empty first run. Existing IDs, PIN hashes and screen order carry over.

## Create a database in Studio

```bash
java -jar studio/target/moonroof-studio-1.0-SNAPSHOT.jar
```

1. Choose the screens visible to everyone in **Household**. Use the arrows to reorder them. A layout can contain several screens of the same type.
2. Optionally select **Add user**. Give each person a name, a four-digit PIN and a personal layout. Close a user tab to discard that draft.
3. Select **Create database…** and choose a new file. Studio exports one household layout and one profile per user. It preserves leading zeros in PINs and stores only hashes.
4. For a fresh installation, copy the exported file to the Pi before starting the dashboard. To try a different file on an existing installation, stop the dashboard and set `MOONROOF_DB` to the new path. Keep the original file as a backup.

Studio creates new files only. Its drafts stay in memory until you export. It does not edit existing databases or configure weather locations. The current dashboard screens retain their original placeholder content.

On Linux the Studio JAR needs a graphical desktop with GTK 3. The single-JAR launcher loads JavaFX from the classpath, which can produce a JavaFX unnamed-module warning. Rebuild Studio on the destination platform when switching OS or CPU architecture.

## Development

For Spring Boot development mode, install the parent and Core locally first. The server process starts in `server/`, so set an absolute database path to keep using the root database.

```bash
./mvnw -pl core -am clean install
MOONROOF_DB="$PWD/Data.db" ./mvnw -pl server clean spring-boot:run
```

Repeat the install step after changes to Core, or run `com.dannyerikson.Application` from the imported Maven workspace. The desktop entry point is `com.dannyerikson.studio.StudioLauncher`. Keep the server working directory at `server/` for Vaadin development and point `MOONROOF_DB` at the intended file.

- The root POM manages versions and modules. Boot configures the server data source. `DashboardDataConfiguration` wires the shared repositories with Boot's `JdbcClient`.
- `core/src/main/resources/database/schema.sql` defines the tables. The server runs `check-first-run.sql`, the shared schema and `sample-data.sql` on one connection. Studio uses the same schema and inserts only the selected profiles.
- New screen types need entries in `ScreenType`, the schema constraint and `CarouselFactory`. Existing databases need an explicit migration if constraints change.
- `./mvnw test` uses temporary databases for export, login, carousel order, constraints, restart behavior and file preservation.
- The custom swipe component and its CSS live under `server/src/main/frontend/`. Vaadin bundles and npm files live under `server/`. See the [Vaadin documentation](https://vaadin.com/docs/latest) for IDE hotswap and the [Dev Loop](https://vaadin.com/docs/v25/building-apps/agentic-development/dev-loop-tutorial).

## Docker

Build from the repository root. The Dockerfile packages Server and Core. This example uses a named volume so the database survives container replacement.

```bash
docker build -t moonroof .
docker run --rm -p 8181:8181 -v moonroof-data:/application/data -e MOONROOF_DB=/application/data/Data.db moonroof
```

The database directory needs write access for the container's `app` user. If you use commercial Vaadin components, pass the license as a build secret as shown in the Dockerfile.

## Credits

[Meteocons](server/src/main/resources/static/images/weather/IconCredit.md) by Bas Milius, flat style, MIT license.
