# Configuration

## `backend/pom.xml`
* Parent `spring-boot-starter-parent` **3.2.5**, `java.version` **17**.
* Dependencies: `spring-boot-starter-web`, `spring-boot-starter-test` (test scope).
* Plugin: `spring-boot-maven-plugin` (`spring-boot:run`, executable jar on `package`).

## Maven wrapper
`backend/mvnw`, `backend/mvnw.cmd` and `backend/.mvn/wrapper/maven-wrapper.properties`
(wrapper 3.3.4, "only-script" type, Maven 3.9.9). On first use the script downloads Maven
into `~/.m2/wrapper`, so Maven does not have to be installed. The `.mvn` folder must be kept
with the project; without it `mvnw` cannot start.

## `backend/src/main/resources/application.properties`

| Key | Value | Notes |
|---|---|---|
| `server.port` | 8080 | also change the proxy target in `vite.config.ts` |
| `app.cors.allowed-origins` | `http://localhost:3000,http://127.0.0.1:3000` | read by `config.WebConfig`. In development requests go through the Vite proxy, so CORS only matters if the UI is served from elsewhere |
| `logging.level.com.automation.voice` | INFO | every interpretation is logged with its parse tree |
| `spring.jackson.default-property-inclusion` | `non_null` | e.g. `scene` is omitted when no scene ran |

## `frontend/vite.config.ts`
* Dev server on port 3000 (`strictPort`, so it fails loudly instead of moving to another port).
* Proxy `/api` → `http://localhost:8080`.

## Launch scripts
* `LAUNCH.bat`: checks Java 17+ and Node, ignores a `JAVA_HOME` that points to a missing JDK,
  starts both servers in minimized windows, polls `/api/health` and the dev server until they
  respond (up to 6 minutes), then opens the browser.
* `START_BACKEND.bat`: backend only.
