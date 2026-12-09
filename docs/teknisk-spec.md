# Teknisk spec — Portal BFF (PBFF)

## Översikt

Synkron REST BFF utan egen datalagring och utan meddelandeintegration. Enda uppströmsberoende
är OUL, nått via ett REST-klientbibliotek. För att markera uppgifter med skyddad identitet läses
handläggningen via `rimfrost-framework-handlaggning-adapter` och service-sid anropas via
`rimfrost-framework-sid-adapter`. Ingen Kafka, ingen databas.

## Komponentstruktur

```text
src/main/java/se/fk/github/portalbff
├── PortalBffController      # REST-ändpunkter mot portalens värdapplikation
├── OulClient                # REST-klient mot OUL
├── SkyddadIdentitetChecker  # Sätter skyddadIdentitet per uppgift (handläggning -> individer -> service-sid)
├── UppgiftMapper            # Snake_case (OUL) -> camelCase (frontend) + null-normalisering
├── OulHealthCheck            # Egen readiness-koll mot OUL
└── model/                   # DTO:er (Raw*-varianter = OUL:s form, övriga = frontend-form)
```

## API-specifikationer

Ingen extern OpenAPI-specifikation finns ännu för detta API — kontraktet definieras av
kontrollerklassen i denna tjänst.

| Metod | Sökväg | Beskrivning |
|---|---|---|
| GET | `/api/route-manifest` | Modulfederationsregister |
| GET | `/handlaggare` | Mockad handläggarlista (flaggstyrd) |
| POST | `/tasks` | Uppgifter tilldelade anropande handläggare |
| GET | `/tasks/team` | Uppgifter tilldelade anropande handläggares team |
| POST | `/tasks/{uppgiftId}/reassign` | Tilldela angiven uppgift till anropande handläggare |
| POST | `/tasks/{uppgiftId}/unassign` | Låt anropande handläggare lämna tillbaka angiven uppgift |
| POST | `/tasks/getNext` | Tilldela nästa tillgängliga uppgift |
| POST | `/tasks/search` | Sök uppgifter med status Ny för ett personnummer, bland uppgifter som inte delas ut via kön |

### Uppgiftens fält för processvy

Uppgifter i alla svar (`/tasks`, `/tasks/team`, `/tasks/search`, `/tasks/getNext`,
`/tasks/{uppgiftId}/reassign`) har de valfria fälten `aktivitetId` och `processvyUrl`, läst från
OUL:s `aktivitet_id` och `processvy_url`. Fälten utelämnas när OUL inte har dem, t.ex. för
uppgifter som inte skapats i en processaktivitet eller för processer utan processvy.

Portalen laddar processens mikrofrontend via route-manifestet, med nyckeln från sista delen av
`processvyUrl` (t.ex. `/process/vah` ger `vah`). Den medföljande `remotes.json` har exempel
för `vah` och `vab`. I klustret styrs registret av `remotesConfig.routes` i `rimfrost-kubernetes`.
`vab`-posten (`processVabApp`, port 3043) är en platshållare tills `rimfrost-process-vab-fe` finns,
och ska stämmas av mot den.

### Sök uppgifter för individ (`/tasks/search`)

Body: `{ "personnummer": "ÅÅÅÅMMDD-NNNN" }` (bindestreck valfritt). Personnumret ligger i bodyn
för att inte hamna i URL:er och åtkomstloggar, och loggas inte av BFF:n — inte heller OUL:s
felbody, som kan innehålla det. BFF:n normaliserar till `ÅÅÅÅMMDD-NNNN` och anropar OUL
`POST /uppgifter/individ/unassignable` (oul-openapi 3.0.0) med bodyn
`{ "individ": { "typId": ..., "varde": "ÅÅÅÅMMDD-NNNN" }, "statuses": ["Ny"] }`, där `typId` kommer
från `portal.oul.personnummer-typ-id`. `individ` följer komponenten `Idtyp { typId, varde }` i
OUL:s kontrakt. Personnumret ligger alltså i bodyn även mot OUL. Annat format
ger 400 utan anrop till OUL.

`typId` är ett FK-internt referensdata-id som inte nödvändigtvis är känt i förväg, och fler
identitetstyper kan tillkomma. Därför är värdet konfigurerbart och inte hårdkodat.

Svaret har samma form som `/tasks`, filtrerat till uppgifter med status `Ny`. OUL filtrerar redan
på `statuses`, men BFF:n filtrerar igen som skydd. OUL:s `yrkande_roll` skickas inte vidare.
`borttagna_pga_behorighet` är alltid 0, eftersom OUL:s individsökning saknar fältet;
SID-filtreringen sker i OUL. Fel från OUL: 400 och 403 vidarebefordras, 5xx vidarebefordras,
övriga statuskoder (t.ex. 404) blir 502.

### OUL går inte att nå

Alla OUL-anrop går via `callOul` i `PortalBffController`. Allt som inte är ett HTTP-svar från OUL
blir en `ProcessingException` och ger 502 `{"error": "Upstream unavailable"}` (PBFF-FR-04.4).
Bakgrund (FKPOC-1567): när anslutningen bryts utan svar (reset, tomt svar, read timeout) kastar
fk-loggings `LoggingContextClientResponseFilter` en `NullPointerException`, eftersom svarets headers
saknas. REST-klienten kastar den vidare utan att packa in den i `ProcessingException`, så den gav
tidigare 500. Ett tomt 200-svar från OUL räknas också som onåbart.

Avvägning: `callOul` gör om alla `RuntimeException` från själva klientanropet till 502, även fel i
BFF:ens egen klientstack (t.ex. trasig klientkonfiguration). Det är medvetet, eftersom felen från en
bruten anslutning inte har en egen typ. Bygg-/konfigurationsfel syns ändå i loggen, där sökningen
loggar rotorsakens klassnamn och övriga ändpunkter hela undantaget. När fk-logging null-säkrar
`LoggingContextClientResponseFilter` kan fångsten snävas in.

### Vidarebefordran av behörighetssignaler

OUL:s svar för `/tasks` och `/tasks/team` innehåller fältet `borttagna_pga_behorighet` — antal
uppgifter som togs bort ur listan för att de blivit SID-märkta och handläggaren saknar
SID-behörighet. BFF:n vidarebefordrar fältet oförändrat i sitt eget svar utan egen tolkning;
ingen SID- eller behörighetslogik finns i denna tjänst.

### `typId`/`varde` i förfrågningskroppen (`/tasks`, `/tasks/getNext`)

Sedan auktoriseringsuppgifter infördes avgörs vems data OUL returnerar uteslutande av
`Authorization`-headern — `typId`/`varde` i förfrågningskroppen skickas inte längre vidare till
OUL. `typId` finns kvar, men enbart som klient-uppgiven kontext för loggkorrelation; den är
inte verifierad och loggas uttryckligen som sådan (`clientTypId=... (unverified)`), aldrig som
anropande handläggares faktiska identitet. `varde` är helt borttaget ur kontraktet, eftersom
det inte lästes någonstans (Jackson ignorerar tyst fältet om en klient ändå skickar det).

## Kafka-integration

Ingen. Tjänsten har ingen meddelandeintegration.

### Skyddad identitet (SID)

Uppgifter i samma svar har fältet `skyddadIdentitet` (alltid med, `true`/`false`). OUL fyller inte
uppgiftens `individer`, så BFF:n läser handläggningen (`GET /handlaggning/{handlaggningId}`) och
frågar service-sid (`POST /sid/status`) med yrkandets individer — samma väg som OUL:s egen SID-koll.
Varje handläggning slås upp en gång per svar, parallellt, och uppslagen
får tillsammans ta högst `portal.sid.timeout` — adaptrarnas HTTP-klienter saknar egna tidsgränser. En handläggning utan individer ger `false` utan
SID-anrop. Om handläggningen eller service-sid inte går att nå, svarar med fel eller inte hinner
svara, eller om uppgiften saknar handläggnings-id, blir värdet `true` (säkra sidan). Det gäller även
om service-handlaggning skickar `individYrkandeRoller: null` (bryter mot kontraktet, tolkas som okänt) och en varning loggas med uppgifts-id, handläggnings-id och feltyp, aldrig
personnummer. Fältet styr bara
portalens SID-markering — vilka uppgifter handläggaren får se och tilldelas avgör fortfarande OUL.

## Konfiguration

| Egenskap | Beskrivning | Standardvärde |
|---|---|---|
| `quarkus.rest-client.oul.url` (`BE_OUL_URL`) | Bas-URL till OUL | `http://localhost:8889` |
| `portal.remotes.config.path` (`PORTAL_REMOTES_CONFIG_PATH`) | Extern override för modulfederationsregistret | Medföljande standardregister |
| `portal.mock.handlaggare` (`PORTAL_MOCK_HANDLAGGARE`) | Aktiverar mockad handläggarlista | `false` |
| `portal.oul.personnummer-typ-id` (`PORTAL_PERSONNUMMER_TYP_ID`) | `typId` (`individ.typId`) för personnummer i OUL:s individsökning | `c5f2e2b4-9143-4160-8f4b-30c172f0ac05` |
| `handlaggning.api.base-url` (`HANDLAGGNING_API_BASE_URL`) | Bas-URL till service-handlaggning | `http://localhost:8902`, i prod-profilen `http://rimfrost-k8s-handlaggning:8080` |
| `portal.sid.timeout` (`PORTAL_SID_TIMEOUT`) | Max väntetid för SID-uppslagen per svar | `PT2S` |
| `sid.api.base-url` (`SID_API_BASE_URL`) | Bas-URL till service-sid | `http://localhost:8892`, i prod-profilen `http://rimfrost-k8s-sid:8080` |

## Liveness

`/q/health`, `/q/health/ready` (inkl. anrop mot OUL), `/q/health/live`.

## Kända begränsningar och framtida arbete

| Begränsning | Föreslagen åtgärd |
|---|---|
| Mockflaggans standardvärde skiljer sig mellan miljökonfiguration och kod | Enhetliggör standardvärdet för `portal.mock.handlaggare` |
| Felsvar saknar ett gemensamt, typat schema | Inför en enhetlig felresponsmodell |
| Ingen paginering på `/tasks`, `/tasks/team` eller `/tasks/search` | Bedöm behov när uppgiftsvolymen växer |
