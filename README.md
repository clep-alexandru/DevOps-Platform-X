# DevOps Platform X - Frontend (React + TypeScript)

Frontend minimal, responsiv, pentru a consuma API-ul expus de backend-ul Java (Spring).

## Rulare locala
```bash
npm i
# pe dev, foloseste proxy-ul /api -> http://localhost:8080
npm run dev
```

### Variabile de mediu
- `VITE_API_BASE` (optional): daca expui backend-ul pe alt context decat `/api`. In dev proxy-ul din `vite.config.ts` redirectioneaza catre `http://localhost:8080`.

## Structura
- `src/pages/*` (Clusters, Nodes, Pods, Pipelines)
- `src/api.ts` API client simplu
- `src/types/*` tipuri de date

## Ajustari CORS in backend
Pentru dev, asigura-te ca Spring permite CORS din `http://localhost:5173`.
