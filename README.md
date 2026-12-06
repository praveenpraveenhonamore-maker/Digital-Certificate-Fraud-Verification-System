# Digital Certificate Fraud Verification System (Java: JSP + Servlets, MySQL, Tomcat)

SHA-256 (`java.security.MessageDigest`) plus a database comparison decide every result.
Gemini only extracts text and explains differences; it can never mark a certificate valid.

## Requirements
JDK 11+ (17 recommended), Eclipse IDE for Enterprise Java (with Maven), **Apache Tomcat 9.x**, MySQL Server 8.x, a browser.

## Setup
1. Start MySQL. Edit `src/main/resources/app.properties`: set `db.user` and `db.password`. The database and tables are created automatically on first start (`database/schema.sql` is the same schema, for reference).
2. Optional Gemini: set the environment variable `GEMINI_API_KEY` (in Eclipse: Run > Run Configurations > Tomcat > Environment). Without it, verification still works. `GEMINI_MODEL` defaults to `gemini-3.8-flash`; override if your key uses another model name.
3. Eclipse: File > Import > Maven > Existing Maven Projects > select this folder. Window > Preferences > Server > add Tomcat 9.
4. Right-click the project > Run As > Run on Server (Tomcat 9). Open `http://localhost:8080/certverify/`.
5. Tests: right-click `src/test/java` > Run As > JUnit Test (or `mvn test`).

Seed accounts (created at startup): `admin@example.com / Admin@12345`, `institution@example.com / Inst@12345`. Change them after first login.

## Notes
- Results: VALID, REVOKED, TAMPERED (ID exists but hash differs, or hash belongs to another ID), NOT FOUND. ID/QR lookups show the stored record and say the file was not checked.
- Issued files are saved unmodified in `~/certverify-uploads` (override with `UPLOAD_DIR`). The QR is a separate image.
- Verification uploads are processed in memory only, so nothing is left on disk.
- Tomcat 10+ uses `jakarta.*` instead of `javax.*`; this project targets Tomcat 9.
- Sessions (HttpSession) replace JWT, which suits JSP/Servlets. Passwords use BCrypt (jBCrypt).
