# ATM Management & Cash Replenishment UI
React 19 + Vite frontend for an ATM operations training project. Authentication and operational screens use the configured backend. Supported actions update backend data.

## Setup (Windows VS Code terminal)
1. Extract this ZIP, open the `atm-ops-ui` folder in VS Code.
2. Run `npm install`.
3. Run `npm run dev` and open the URL printed by Vite (5173 or 5174).
4. Run `npm run lint` or `npm run build` for checks.

Start MySQL, the API gateway on port 8080, the authentication service on port 8089, and the relevant business services on ports 8081–8088. Vite proxies `/api` to the gateway so session and CSRF cookies work on the frontend origin. Leave `VITE_API_BASE_URL` empty for this setup. For production, serve `/api` through a same-origin reverse proxy. Never place passwords, private keys, or real terminal data in frontend environment variables.

If a screen reports that a service may be unavailable, check that its backend service is running and inspect its logs. Monitoring, cash balance, transactions, faults, reconciliation and alerts use ports 8082, 8083, 8085, 8086, 8087 and 8088 respectively. Starting these services may update their database schemas; monitoring may mark ATMs with stale heartbeats offline.

If a service reports MySQL access denied, configure valid database credentials for the service without putting them in source files. For example, in the PowerShell terminal used to start the service:

```powershell
$credential = Get-Credential -Message 'Enter the MySQL credentials for this service'
$env:SPRING_DATASOURCE_USERNAME = $credential.UserName
$env:SPRING_DATASOURCE_PASSWORD = $credential.GetNetworkCredential().Password
```

Then start the service in that same terminal. These overrides apply only to that terminal and its child processes; each service needs credentials with access to its database.

## Included screens
Fleet overview, ATM registry, monitoring, cash balances, replenishment, transactions, faults, reconciliation, alerts and audit events.
Tables display five rows per page. Pagination is performed in the frontend after the existing API responses and filters are applied.

## Notes
The gateway enforces role permissions. The backend does not expose replenishment arrival/loading operations, per-device health, fault severity, or replenishment priority/reason. Replenishment verification is pending backend event delivery and cash-balance confirmation; audit logging currently covers authentication events rather than ATM lifecycle actions. Missing fields or actions are shown as unavailable.
