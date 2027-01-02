# MoonRoof

MoonRoof is a Spring Boot and Vaadin dashboard. It opens the household carousel at [http://localhost:8181](http://localhost:8181).

## Build and run

The project targets JDK 27 by default. Run these commands from the project root.

```bash
./mvnw clean package
java -jar target/moonroof-1.0-SNAPSHOT.jar
```

With JDK 21, use `./mvnw clean package -Djava.version=21` for the build. On Windows, use `mvnw.cmd` in place of `./mvnw`. For development, run `./mvnw spring-boot:run`. To change the port, set the `PORT` environment variable.

## Spring Boot and SQLite

MoonRoof opens `Data.db` in its **working directory**. To use an existing installation, stop the old dashboard, back up the database, then run the new JAR from that same directory. You can also pin the location when launching from another directory. For example, on the Pi, if your database is in `~/MoonRoof`, run

```bash
MOONROOF_DB="$HOME/MoonRoof/Data.db" java -jar target/moonroof-1.0-SNAPSHOT.jar
```

Use a path to a file in an existing writable folder. A new database starts with the Home carousel and the two original sample accounts. Check the path if you unexpectedly see sample data. The existing SQLite tables, profile IDs, screen order, and PIN hash format need no conversion.

- Spring Boot configures the SQLite data source and one HikariCP connection for the dashboard. Every new connection enables foreign keys. See `src/main/resources/application.properties`.
- Boot runs `src/main/resources/database/schema.sql` at startup. The script creates missing tables and adds the sample rows only if there were no application tables. Deleting a sample user or screen is permanent across restarts.
- `UserRepository` and `ProfileRepository` use Spring's `JdbcClient`. The profile query loads screens in display order and keeps profiles with no screens.
- If you add a new `ScreenType`, update the SQL check constraint too. Existing SQLite tables need an explicit migration for constraint changes.

Run `./mvnw test` to exercise startup, the carousel, login, restart behavior, and SQLite constraints using temporary databases.

## If startup fails with `ClassNotFoundException: Profile`

The original JAR contained an incomplete build of `LoginService`. Its `activeProfile()` method referenced the unqualified type `Profile` even though the source correctly imports `com.dannyerikson.profile.Profile`.

After applying the updated POM, reload the Java project in your IDE and run `./mvnw clean package` from the terminal. The `m2e-build` profile directs m2e builds to `target-ide/`. The command-line build uses `target/`. The startup test initializes Spring and the household carousel with a temporary database. Keep tests enabled when packaging.

## Optional upgrade — instant hotswap

Running with `spring-boot:run` works, but Java code changes need a server restart. For **live reload** — edit Java, see it in the browser without restarting — install the **Vaadin plugin** and start the app through it:

- **IntelliJ IDEA:** install *Vaadin* from the JetBrains Marketplace → **Debug using Hotswap Agent** (dropdown next to Run). *Just installed it? Let IntelliJ finish indexing, or restart it, if the menu item isn't there yet.*
- **VS Code:** install the *Vaadin* extension → **Vaadin: Debug using Hotswap Agent** from the command palette.
- **Eclipse:** install the *Vaadin* plugin → right-click the project → **Run As → Vaadin Application**.

This is what makes the edit-and-see-it loop feel instant — and it's required for the AI edits in [Vaadin Copilot](https://vaadin.com/docs/latest/tools/copilot).

> **Run the app one way at a time.** `./mvnw spring-boot:run`, your IDE, and the Dev Loop all serve on port 8181, so stop one before starting another. If an AI coding agent edits the code for you, use the Dev Loop instead of the IDE — see [Agentic Development](#agentic-development).

---

## Ask your AI assistant about Vaadin (optional)

If you use Claude Code, Cursor, or another AI coding assistant, connect it to the **Vaadin MCP server** so it answers against real Vaadin docs and the exact API of your installed version — instead of guessing from outdated training data.

The one-time setup is described in [Vaadin MCP server](https://vaadin.com/docs/latest/building-apps/mcp).

---

## Agentic Development

If you develop with an AI coding agent, such as Claude Code or Codex, enable the Vaadin Dev Loop. It lets the agent make
its changes live in the running application with a single command, and tells it whether they took effect, without
restarting the application or checking screenshots. To enable it, run:

```bash
./mvnw vaadin:install-dev-cli
```

This installs the Dev Loop CLI into `.vaadin/`, and skills that teach your agent how to use it into `.agents/skills/` and
`.claude/skills/`. Commit these files with the rest of the project, and run the command again after upgrading Vaadin.

Once it is enabled, start the application through the Dev Loop, and leave the page open in the browser:

```bash
.vaadin/vaadin-dev start      # Windows: .vaadin\vaadin-dev.cmd start
```

The Dev Loop owns the application process and brings its own Hotswap Agent, so do not also start the application with
`./mvnw spring-boot:run` or an IDE run or debug configuration: the second launcher fights the Dev Loop for port 8181. Use
`.vaadin/vaadin-dev status` to see whether the application is running, and `.vaadin/vaadin-dev restart` instead of
restarting it from the IDE.

The Dev Loop is a preview feature. To learn more, including how to give your agent access to the Vaadin documentation,
see the [Dev Loop tutorial](https://vaadin.com/docs/v25/building-apps/agentic-development/dev-loop-tutorial).

---

## Build for production

```bash
./mvnw clean package
java -jar target/moonroof-1.0-SNAPSHOT.jar
```

To build a Docker image, run:

```bash
docker build -t my-application:latest .
```

If you use commercial components, pass the license key as a build secret:

```bash
docker build --secret id=proKey,src=$HOME/.vaadin/proKey -t my-application:latest .
```

To run the image, run:

```bash
docker run -p 8181:8181 -m 2g my-application:latest
```

The application is then available at http://localhost:8181. The `-m` option sets the memory limit of the container. The
application uses up to 75% of it for the Java heap, which holds the UI state of all users, so adjust the limit to fit
your application.

## Learn more

- [Vaadin Quickstart](https://vaadin.com/quickstart) — the 5-minute getting-started path
- [Components](https://vaadin.com/docs/latest/components) — 50+ UI components, all callable from Java
- [Vaadin Copilot](https://vaadin.com/docs/latest/tools/copilot) — visual + AI editing in the browser
- [Full documentation](https://vaadin.com/docs)
