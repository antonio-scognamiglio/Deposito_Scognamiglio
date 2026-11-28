# demo-auth-form-based

Ripasso: autenticazione **form-based** su Spring Boot.
Sessione cookie JSESSIONID, login at `/login`, sessione cookie gestita dal browser.

## Architettura

```
controller/ UtenteController    — rotte REST (nessuna logica di business)
service/ UtenteService          — logica tra controller e repository
repository/ UtenteRepository    — Spring Data JPA
model/ Utente                   — entità JPA (segreta password hash, ruolo USER/ADMIN)
security/ SecurityConfig        — regole autorizzazione + filtro di sessione
security/ UtenteUserDetailsService — carica utente dal DB
```

## Rotte

| Rotta | Auth | Descrizione |
|------|------|-------------|
| GET /utenti/public/ping | pubblico | health check |
| GET /utenti/me | login | username corrente |
| GET /utenti | login | lista utenzi |
| GET /utenti/by-nome/{nome} | login | utente per nome |
| POST /utenti/new | login | nuovo utente (409 se username già in uso) |
| GET /utenti/admin/dashboard | login + ADMIN | admin only |

## Avvio (locale)

Servizio MySQL su `localhost:3306`, database `utentidb`, root/segreta (in locale).
L'app alla prima partenza crea l'admin da `app.seed.admin.username/password`.

## Test

`./mvnw test` — slice test WebMvc, nessuna dipendenza con il DB.

## Cosa è stato fatto

- Sicurezza: `/utenti/public/ping` pubblico, `admin` con `ROLE_ADMIN`, tutto il resto autenticato. Niente regole morti.
- Password sempre hash BCrypt; mai esposte nel JSON di risposta (`UtenteResponse`).
- Ruolo salvato nel DB (`Utente.ruolo`), mappato 1:1 a `ROLE_<RUOLO>` — niente più "tutti SCOPE_admin".
- Seed admin via properties (`app.seed.admin.*`), non hardcoded.
- `findByUsername` Optional, duplicate save rimosso.
