# PolyglotMesh Member 1 HTTP contract

Base URL: http://localhost:8080

## GET /api/health
Engine process is up. JSON includes status and polyglotReady.

## POST /api/execute
Content-Type: application/json

{
  "language": "python" | "js",
  "code": "print('Hello')",
  "timeoutMs": 3000
}

timeoutMs is optional (default 3000, max 15000).

Response:
{
  "ok": true,
  "language": "python",
  "stdout": "Hello\n",
  "stderr": "",
  "value": null,
  "error": null,
  "timedOut": false
}

Guest syntax/runtime errors: HTTP 200, ok=false, error set.
Invalid JSON: HTTP 400.
CORS: * for the Monaco IDE.

Sandbox baseline (Member 1): allowAllAccess false, allowIO false,
no native, no subprocess, eval timeout. Full policy is Member 2.
Save/load is Member 4. Monaco is Member 3.