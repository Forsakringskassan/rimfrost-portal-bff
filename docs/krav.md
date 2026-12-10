# Krav — Portal BFF (PBFF)

## Bakgrund och syfte

Portal BFF är backend-för-frontend för handläggarportalen. Den ger portalens värdapplikation ett enda, stabilt gränssnitt mot Operativt Uppgiftslager (OUL) och döljer OUL:s interna datamodell och namngivningskonvention (snake_case) bakom ett frontend-vänligt (camelCase) kontrakt. BFF:n äger även den module federation-registrering som styr vilka mikrofrontends (regel-mikrofrontends) portalen kan ladda in, samt tillhandahåller tillfällig mockdata för handläggarinformation i väntan på en riktig källa.

---

## Intressenter och aktörer

| Aktör | Roll |
|---|---|
| Handläggarportalen (värdapplikation) | Anropar BFF:n för att lista, tilldela och hämta uppgifter samt för att läsa module federation-registret |
| Operativt Uppgiftslager (OUL) | Uppströmstjänst som äger uppgiftsdata och tilldelning av handläggare |
| Handläggare | Slutanvändare i portalen vars uppgiftslista och tilldelningar denna BFF förmedlar |

---

## Funktionella krav

### PBFF-FR-01 — Module federation-register

- **PBFF-FR-01.1** BFF:n ska exponera en ändpunkt som returnerar registret över tillgängliga
  regel-mikrofrontends (scope, modul och url:er) till portalens värdapplikation.
- **PBFF-FR-01.2** Registret ska kunna hämtas från en extern, monterad konfigurationsfil om en
  sådan är angiven, annars från en medföljande standardkonfiguration.
- **PBFF-FR-01.3** Om registerkonfigurationen saknas eller inte kan läsas ska anropet resultera
  i ett tydligt felsvar.

### PBFF-FR-02 — Handläggarinformation

- **PBFF-FR-02.1** BFF:n ska kunna tillhandahålla en lista över handläggare via en dedikerad
  ändpunkt, styrd av en konfigurerbar flagga, i väntan på en riktig källa för handläggardata.
- **PBFF-FR-02.2** Om handläggardata inte är tillgänglig ska anropet resultera i ett tydligt
  felsvar snarare än en tom eller felaktig lista.

### PBFF-FR-03 — Hämta och tilldela uppgifter

- **PBFF-FR-03.1** BFF:n ska kunna hämta samtliga uppgifter tilldelade den anropande
  handläggaren från OUL, baserat på handläggarens identitet i anropets auktoriseringsuppgifter.
- **PBFF-FR-03.2** BFF:n ska kunna hämta samtliga uppgifter tilldelade den anropande
  handläggarens team från OUL.
- **PBFF-FR-03.3** BFF:n ska kunna tilldela en specifik, namngiven uppgift till den anropande
  handläggaren.
- **PBFF-FR-03.4** BFF:n ska kunna tilldela nästa tillgängliga uppgift till den anropande
  handläggaren.
- **PBFF-FR-03.5** Uppgiftsdata från OUL ska normaliseras till ett konsekvent, frontend-vänligt
  format innan det returneras, inklusive att alltid returnera tomma listor istället för utelämnat
  värde när OUL inte har några uppgifter att lämna.
- **PBFF-FR-03.6** Om OUL:s svar för `/tasks` eller `/tasks/team` innehåller en signal om att en
  eller flera uppgifter tagits bort ur listan (t.ex. på grund av bristande SID-behörighet) ska
  BFF:n vidarebefordra signalen oförändrad till klienten. BFF:n gör ingen egen bedömning av
  SID-status eller behörighet — den logiken äger OUL uteslutande.

### PBFF-FR-04 — Felhantering vid integration mot OUL

- **PBFF-FR-04.1** Om OUL svarar med ett felstatus ska BFF:n vidarebefordra samma HTTP-statuskod
  till anropande klient tillsammans med diagnostisk information om felet.
- **PBFF-FR-04.2** Om OUL inte går att nå (nätverksfel) ska BFF:n särskilja detta från ett
  OUL-svarat fel och returnera en statuskod som tydligt anger att uppströmstjänsten är otillgänglig.
- **PBFF-FR-04.4** Alla fel i anropet mot OUL som inte är ett HTTP-svar från OUL ska räknas som att
  OUL inte går att nå (PBFF-FR-04.2) och ge 502 `{"error": "Upstream unavailable"}`. Det gäller
  oavsett hur felet kommer: nekad anslutning, DNS-fel, bruten anslutning, tidsgräns, tomt svar
  eller ett undantag från klientens filter (t.ex. `NullPointerException`).
- **PBFF-FR-04.3** Oväntade fel som inte kan hänföras till OUL-integrationen ska resultera i ett
  generellt felsvar utan att exponera intern feldetalj till klienten.

### PBFF-FR-05 — Sök uppgifter för individ

- **PBFF-FR-05.1** BFF:n ska erbjuda en ändpunkt för att söka uppgifter på personnummer.
  Personnumret ska skickas i anropets body och inte i URL:en, så att det inte hamnar i
  åtkomstloggar (`POST /tasks/search`, samma mönster som `POST /tasks`). Ändpunkten ska anropa
  OUL `POST /uppgifter/individ/unassignable` med `individ: { typId, varde }` (`typId` är den
  konfigurerade identitetstypen för personnummer, PBFF-FR-05.7, och `varde` personnumret) och
  `statuses: ["Ny"]` i bodyn, så att personnumret inte heller hamnar i URL:en mot OUL.
- **PBFF-FR-05.2** Ändpunkten ska skicka vidare handläggarens bearer-token till OUL, på samma
  sätt som övriga uppgiftsanrop.
- **PBFF-FR-05.3** Ändpunkten ska svara med uppgifterna i samma form som övriga uppgiftslistor
  från BFF:n.
- **PBFF-FR-05.4** Svaret ska bara innehålla uppgifter med status Ny. Detta gäller även om OUL
  returnerar fler.
- **PBFF-FR-05.5** Fel från OUL ska mappas med undantag från PBFF-FR-04.1: 400 till 400, 403 till
  403, 5xx till samma 5xx och övriga statuskoder (t.ex. 404) till 502. Felsvaret ska inte innehålla
  diagnostisk information från OUL, eftersom den kan innehålla personnumret (PBFF-NFR-02.2).
- **PBFF-FR-05.6** Personnumret ska normaliseras till formatet `ÅÅÅÅMMDD-NNNN` innan OUL anropas,
  oavsett om klienten skickat det med eller utan bindestreck. Ett personnummer i annat format ska
  ge 400 utan att OUL anropas.
- **PBFF-FR-05.7** Värdet för identitetstypen personnummer (`individ.typId` mot OUL) ska läsas från
  BFF:ens konfiguration och får inte vara hårdkodat.

### PBFF-FR-06 — Processvy för uppgiften

- **PBFF-FR-06.1** BFF:n ska läsa uppgiftens `aktivitet_id` och `processvy_url` från OUL och
  skicka dem vidare till portalen som `aktivitetId` och `processvyUrl`, när de finns. En uppgift
  som saknar dem ska skickas utan fälten.
- **PBFF-FR-06.2** Registret över mikrofrontends (PBFF-FR-01) ska kunna innehålla processers
  mikrofrontends på samma sätt som regel-mikrofrontends, med nyckeln från sista delen av
  `processvy_url` (t.ex. `vah` och `vab`).

### PBFF-FR-07 — Skyddad identitet (SID)

- **PBFF-FR-07.1** Varje uppgift i svaren från `/tasks`, `/tasks/team`, `/tasks/search`,
  `/tasks/getNext` och `/tasks/{uppgiftId}/reassign` ska ha fältet `skyddadIdentitet`: `true` om
  någon av individerna i uppgiftens handläggning har skyddad identitet enligt service-sid, annars
  `false`. Individerna läses från handläggningen i service-handlaggning, eftersom OUL inte skickar
  dem. Fältet styr portalens röda SID-markering.
- **PBFF-FR-07.2** En uppgift vars handläggning saknar individer ska få `skyddadIdentitet: false`
  utan anrop till service-sid.
- **PBFF-FR-07.3** Om service-sid inte svarar, eller svarar med fel, ska uppgiften få
  `skyddadIdentitet: true` (säkra sidan). Detsamma gäller om handläggningen inte går att läsa, om uppgiften saknar
  handläggnings-id och om svaret dröjer längre än en konfigurerbar tidsgräns (standard 2 s). Felet loggas med uppgifts-id och feltyp, utan
  personnummer (PBFF-NFR-02.2).
- **PBFF-FR-07.4** Bas-URL:erna till service-sid och service-handlaggning ska vara konfigurerbara.

---

## Icke-funktionella krav

### PBFF-NFR-01 — Observerbarhet

- **PBFF-NFR-01.1** BFF:n ska exponera hälsokontroller som speglar dess egen status samt
  tillgängligheten hos OUL.
- **PBFF-NFR-01.2** Relevanta identifierare (t.ex. handläggar- och uppgifts-id) ska ingå i
  loggkontext för att möjliggöra spårning av enskilda anrop genom systemet.

### PBFF-NFR-02 — Säkerhet

- **PBFF-NFR-02.1** BFF:n ska vidarebefordra anropande handläggares auktoriseringsuppgifter till
  OUL oförändrade, utan att själv tolka eller lagra dem.
- **PBFF-NFR-02.2** Personnummer ska inte loggas i klartext i BFF:ens applikationsloggar.

---

## API-gränssnitt (översikt)

| API | Målgrupp | Specifikationsartefakt |
|---|---|---|
| Portal BFF REST-API | Handläggarportalen (värdapplikation) | Definieras i denna tjänst (ingen extern OpenAPI-specifikation ännu) |

---

## Integration med OUL

Portal BFF är en ren synkron REST-till-REST-integration mot OUL. För SID-markeringen (PBFF-FR-07) läser
den även handläggningen i service-handlaggning och frågar service-sid, via
`rimfrost-framework-handlaggning-adapter` och `rimfrost-framework-sid-adapter`. Den lagrar inget tillstånd
själv — all uppgifts- och tilldelningsdata ägs och persisteras av OUL. BFF:ns ansvar är
begränsat till formatöversättning, felhanteringskonsekvens och att förmedla anropande
handläggares identitet vidare.
