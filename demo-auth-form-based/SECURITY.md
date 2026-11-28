# Autenticazione con Spring Security — guida passo passo

> Come funziona questo progetto e perché. Per capire "a cosa serve ogni pezzo".

---

## 1. Obiettivo (cosa stiamo facendo in una frase)

Vogliamo un server in cui:
1. **un utente si autentica** (si logga con username + password), e
2. **può accedere a delle rotte solo se è loggato** (e le rotte "admin" solo se ha quel ruolo).

In inglese: *autenticazione* = "chi sei?", *autorizzazione* = "cosa ti è permesso fare?".

---

## 2. I due concetti da non confondere

| Concetto | Domanda | Dove succede |
|---|---|---|
| **Autenticazione** | "Chi sei tu?" | Login: verifico username + password, creo una sessione |
| **Autorizzazione** | "Cosa puoi fare?" | Ogni rotta: controllo se il requester ha il diritto |

Prima il login, poi il controllo sulla rotta. Sono due fasi separate.

---

## 3. Perché username + password (la scelta fatta)

Prima avevamo l'autenticazione con **JWT** (starter `oauth2-resource-server`). Quella serve quando c'è un **server esterno** che firma i token. Qui tutto sta in un unico server, quindi la scelta giusta e più semplice è l'**autenticazione classica (form-based)**:
- un modulo di login (username + password)
- una sessione sul server
- regole sulle rotte

È il modo "classico" e più intuitivo per proteggere rotte.

---

## 4. Che succede lato server durante il login (l'ordine esatto)

1. Il browser manda `POST /login` con `username` e `password`.
2. Spring Security (filtro di autenticazione) legge quei due campi.
3. Spring chiede al **`UserDetailsService`** di caricare l'utente: interroga il DB per `username`.
4. Si confronta la password scritta con l'**hash** salvato (vedi sotto).
5. Se combacia: il server crea una **sessione autenticata** (cookie `JSESSIONID`).
6. Ogni richiesta successiva porta quel cookie → il server sa che sei loggato.

**Attenzione:** qui **non** si genera un token JWT. Si genera una **sessione** (cookie). Stesso concetto ("il server si ricorda che sei loggato"), ma il meccanismo è diverso dal JWT.

---

## 5. Perché la password è crittografata (hash BCrypt)

Se salvassimo la password in chiaro nel DB, chiunque che guarda la tabella vedrebbe tutte le password. Per questo la **crittografiamo** con **BCrypt**:
- al **creazione** dell'utente: `passwordEncoder.encode(password)` → un hash (stringa casuale).
- al **login**: il server confronta l'hash digitato con quello salvato.
- nessuno vede la password in chiaro.

---

## 6. Ogni file, pezzo per pezzo

### Step 1 — `Utente` (modello)
```java
private String username;   // nome con cui ti logghi (es. "admin")
private String password;   // hash BCrypt della password (MAI in chiaro)
```
**A cosa serve:** senza questi due campi il server non può sapere "chi sei". È l'entità che il login legge.

### Step 2 — `UtenteRepository` (accesso ai dati)
```java
Optional<Utente> findByUsername(String username);
```
**A cosa serve:** durante il login, il server deve trovare l'utente per username. È la query che il flusso di login usa.

### Step 3 — `UtenteUserDetailsService` (ponte tra DB e Spring Security)
```java
public UserDetails loadUserByUsername(String username)
```
**A cosa serve:** Spring Security, durante il login, chiama questo metodo e si aspetta un `UserDetails`. Qui traduciamo il nostro `Utente` (dal DB) in un `UserDetails` che Spring capisce.
- le **authorities** (`ROLE_USER`, `ROLE_ADMIN`) sono i "diritti" che l'utente ha.
- da qui in poi (verifica, sessione, regole sulle rotte) è lavoro di Spring.

### Step 4 — `PasswordEncoder` (BCrypt)
```java
new BCryptPasswordEncoder()
```
**A cosa serve:** crea l'hash alla creazione e lo verifica al login. È il "motore" della crittografia.

### Step 5 — `SecurityConfig` (catena di filtri + regole rotte)
```java
.formLogin(form -> form.loginPage("/login"))
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/utenti/public/ping").permitAll()   // pubblica: chiunque
    .requestMatchers("/utenti/admin/**").hasRole("ADMIN") // serve il ruolo admin
    .anyRequest().authenticated());                       // il resto: serve il login
```
**A cosa serve:** è qui che Spring Security agisce su ogni richiesta HTTP. La catena di filtri guarda ogni rotta e decide: pubblica / login / ruolo.

### Step 6 — `DemoApplication` (utente di test al boot)
```java
CommandLineRunner creaUtenteAdmin(...)
```
**A cosa serve:** al boot, se l'utente admin (properties `app.seed.admin.username` / `app.seed.admin.password`) non esiste, lo crea con la password hashata; se esiste, gli garantisce ruolo ADMIN. Così c'è sempre qualcuno con cui fare il login e testare.

---

## 7. Le rotte e cosa "simula"

| Rotta | Chi può | Perché |
|---|---|---|
| `/utenti/public/ping` | chiunque | pubblica |
| `/utenti/me` | solo loggato | richiede la sessione |
| `/utenti/admin/**` | solo con `ROLE_ADMIN` | simula "solo l'admin può entrare" |
| tutto il resto | solo loggato | default |

La rotta **admin** è quella che simula "solo l'utente admin può entrare". L'utente loggato è `admin` e ha l'autorità `ROLE_ADMIN`, quindi può accedervi. Un utente senza quell'autorità no.

---

## 8. Riepilogo del flusso (dal browser al server)

```
Browser → POST /login (admin / password da properties)
        → Spring Security legge i campi
        → UserDetailsService carica l'utente dal DB
        → PasswordEncoder confronta l'hash
        → sessione creata (cookie JSESSIONID)
        → ogni richiesta successiva porta il cookie
        → SecurityConfig controlla la rotta
        → permesso o rifiuto (302 verso /login se non autenticato)
```

---

## 9. In una frase

Costruiamo un server che:
1. tiene le credenziali degli utenti (username + password **crittografata**),
2. fa il login e, se va bene, crea una **sessione "loggato"**,
3. controlla ogni rotta: alcune pubbliche, altre con login, una con ruolo admin.

Risultato: **l'utente si autentica e accede alle rotte solo se è loggato** (e le rotte admin solo se ha quel ruolo).
