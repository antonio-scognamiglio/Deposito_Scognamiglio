# demo-auth-jwt

Ripasso: autenticazione **JWT** su Spring Boot (stateless resource server).
Token HS256 firmati con chiave da ambiente (`JWT_SIGNING_KEY`); se non impostata,
viene generata una random a ogni boot (token invalidi al riavvio — solo per debug).

## Architettura

```
controller/ AuthController     — POST /auth/token e /auth/token/admin
controller/ UtenteController   — rotte REST (nessuna logica di business)
service/ UtenteService         — logica tra controller e repository
repository/ UtenteRepository   — Spring Data JPA
model/ Utente                  — entità JPA (password hash, ruolo USER/ADMIN)
security/ SecurityConfig       — resource server + filtro JWT stateless
```

## Rotte

| Rotta | Auth | Descrizione |
|------|------|-------------|
| POST /auth/token | pubblico | token demo (username + scope non admin) |
| POST /auth/token/admin | pubblico | token admin (scope `admin`) |
| GET /utenti/public/ping | pubblico | health check |
| GET /utenti/me | Bearer | username corrente |
| GET /utenti | Bearer | lista utenzi |
| GET /utenti/by-nome/{nome} | Bearer | utente per nome |
| POST /utenti/new | Bearer | nuovo utente |
| GET /utenti/admin/dashboard | Bearer + SCOPE_admin | admin only |

## Avvio (locale)

Servizio MySQL su `localhost:3306`, database `utentidb`, root/segreta (in locale).
Credenziali demo/admin solo in properties (`app.jwt.demo.*`, `app.jwt.admin.*`).

## Test

`./mvnw test` — slice test WebMvc, nessuna dipendenza con il DB.

## Cosa è stato fatto

- JWT HS256 con chiave stabile da ambiente (`JWT_SIGNING_KEY`, base64) + fallback random per sviluppo.
- Credenziali demo/admin via properties, non hardcoded.
- Regole autorizzazione coerenti con le rotte reali.
- `@Valid` funzionante (validazioni su `UtenteDto`), ruoli non più "tutti admin".
- `findByNome` Optional; niente duplicate save.
- Niente `modelEsempio/`, `Esercizio.md`, import inutili, `@CrossOrigin` cors.
