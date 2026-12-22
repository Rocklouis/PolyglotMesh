# PolyglotMesh HTTP contract

Base URL: http://localhost:8080

GET /api/health
  status, polyglotReady, startedAt, uptimeMs
  stats: evalCount, timeoutCount, errorCount, lastLanguage, lastDurationMs

GET /api/info
  guestLanguages python|js, timeoutMs, allowIo, bindings, useDb

POST /api/execute
{
  "language": "python",
  "code": "print('Hello')",
  "timeoutMs": 3000,
  "bindings": { "user": "mesh" },
  "useDb": false
}

useDb true binds mock catalog as guest name db (not a real database).
Each execute builds a new GraalVM Context and closes it (timeout uses close(true)).
Java is not a guest language.
Sandbox baseline: allowAllAccess false, allowIO false, no native, no subprocess.
Full sandbox policy is Member 2. Monaco is Member 3. Save/load is Member 4.