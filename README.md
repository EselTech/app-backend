# app-backend
Repositório destinado ao backend da aplicação Ateliê da Cibs

## Redis dashboard cache

Start Redis from the repository root with `docker compose -f docker-compose.yml up -d redis`.
The backend defaults to `localhost:6379`; override the connection with `REDIS_HOST` and `REDIS_PORT`.
Responses from `/home/{empresaId}` and `/dashboard?empresaId=` are cached per company for five minutes
and invalidated after related order, product, material, and notification changes.
