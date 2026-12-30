# rimfrost-portal-bff changelog

Changelog of rimfrost-portal-bff.

## 2.4.2 (2026-12-30)

### Bug Fixes

-  bump rimfrost-framework-handlaggning-adapter to 2.1.0 and rimfrost-framework-sid-adapter to 0.1.0 ([477b8](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/477b816b5e47d9d) Ulf Slunga)  

## 2.4.1 (2026-12-20)

### Dependency updates

- update forsakringskassan/.github digest to 28e041c ([436d2](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/436d27868a04ac3) renovate[bot])  
## 2.4.0 (2026-12-10)

### Features

-  skicka individ som Idtyp {typId, varde} i individsökningen mot OUL, enligt oul-openapi 3.0.0 (FKPOC-1599) ([03258](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/03258b420f948b0) LisaWedin_Ductus)  

### Bug Fixes

-  åtgärda review-kommentarer (FKPOC-1599) ([fb930](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/fb9309f08664001) LisaWedin_Ductus)  

## 2.3.2 (2026-12-08)

### Bug Fixes

-  skicka handläggningstjänstens bas-URL i anropet, som handläggningsadaptern 2.0.0 kräver (FKPOC-1566) ([dcd54](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/dcd54a3330bfe22) LisaWedin_Ductus)  
-  uppgradera handläggningsadaptern till 1.2.9 så att SID-uppslaget fungerar mot service-handlaggning 1.3.5 (FKPOC-1566) ([05e7c](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/05e7cbd5af1ba1b) LisaWedin_Ductus)  
-  address review comments (FKPOC-1567) ([2ce30](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/2ce30bf38bffc1a) LisaWedin_Ductus)  
-  answer 502 when OUL connection breaks instead of NullPointerException (FKPOC-1567) ([a41d6](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/a41d6ba996df390) LisaWedin_Ductus)  
-  address review comments (FKPOC-1566) ([b8582](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/b85827dc217b77e) LisaWedin_Ductus)  
-  send skyddadIdentitet per task from handlaggning and service-sid (FKPOC-1566) ([8d609](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/8d609698df1a3d6) LisaWedin_Ductus)  

### Dependency updates

- update forsakringskassan/.github digest to 1c8b290 ([7240c](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/7240cd978ee5d4b) renovate[bot])  
### Other changes

**Update pom.xml**

* Co-authored-by: Ulf Slunga &lt;98820233+UlfSlunga-Sinetiq@users.noreply.github.com&gt; 

[daaaa](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/daaaa402d79e0de) LisaWedin-Ductus *2026-12-07 14:12:32*

**Merge branch 'fix/FKPOC-1566-skyddad-identitet' into fix/FKPOC-1567-sok-502-oul-onabar**

* # Conflicts: 
* #	src/test/resources/application.properties 

[abab1](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/abab1ae570359d8) LisaWedin_Ductus *2026-12-07 13:30:48*


## 2.3.1 (2026-11-19)

### Bug Fixes

-  address review comments (FKPOC-1472) ([bfb63](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/bfb635651d58afd) LisaWedin_Ductus)  
-  search individ tasks via OUL POST /uppgifter/individ/unassignable (FKPOC-1472) ([9cd5a](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/9cd5a943fc51486) LisaWedin_Ductus)  

### Other changes


## rimfrost-1_3 (2026-11-13)

## 2.3.0 (2026-11-07)

### Features

-  forward aktivitetId and processvyUrl and add process routes to manifest (FKPOC-1174) ([3c154](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/3c154cda10ad5e6) LisaWedin_Ductus)  

### Bug Fixes

-  address review comments (FKPOC-1174) ([6e941](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/6e941c1d2309638) LisaWedin_Ductus)  

### Dependency updates

- update forsakringskassan/.github digest to cbc0db8 ([2915d](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/2915d7593b79885) renovate[bot])  
### Other changes


## 2.2.1 (2026-10-29)

### Bug Fixes

-  Replace github workflows ([df5a9](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/df5a9a0e9e42642) Lars Persson)  

## 2.2.0 (2026-10-27)

### Features

-  add POST /tasks/search for personnummer task search (FKPOC-1131) ([082a8](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/082a84820c02bf3) LisaWedin_Ductus)  

### Bug Fixes

-  remove old maven-ci and maven-release workflows ([4a7d6](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/4a7d6a9a6459fd4) Ulf Slunga)  
-  add reusable bundle-maven-lib CI and release workflows ([0db2f](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/0db2f09dde57b20) Ulf Slunga)  
-  keep personnummer out of search error logs, align FR-05.5 wording (FKPOC-1131) ([e55fd](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/e55fd50fba3e6cb) LisaWedin_Ductus)  

### Dependency updates

- update forsakringskassan/.github digest to cbd74f1 ([9f4fa](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/9f4fac9813a411a) renovate[bot])  
- update forsakringskassan/.github digest to bfb01f7 ([da8b7](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/da8b735cb22b8bd) renovate[bot])  
### Other changes


## rimfrost-1_2 (2026-09-16)

## 2.1.3 (2026-09-16)

### Bug Fixes

-  add CORS_ALLOW_CREDENTIALS support for cookie-based cross-origin auth ([e2a3b](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/e2a3b82f6181490) LisaWedin_Ductus)  

### Other changes

**Add opt-in CORS_ALLOW_CREDENTIALS for cookie-based cross-origin auth**

* Consuming teams may run their own cookie/session auth, which requires 
* the BFF to respond with Access-Control-Allow-Credentials for 
* credentialed cross-origin requests to work. Defaults to false so local 
* dev and existing deployments are unaffected. 

[233be](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/233bebce6107595) LisaWedin_Ductus *2026-09-16 10:55:48*


## 2.1.2 (2026-09-16)

### Bug Fixes

-  align mock handläggare identities with rimfrost-service-team's stub ([84550](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/84550eac8dd3598) LisaWedin_Ductus)  

## 2.1.1 (2026-09-15)

### Bug Fixes

-  actually make CORS origins configurable via CORS_ORIGINS ([c8a18](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/c8a18d9adbf6b9b) LisaWedin_Ductus)  
-  drop redundant prod-profile override, let the base default apply ([292bf](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/292bf52be2dd928) LisaWedin_Ductus)  
-  give CORS_ORIGINS a default in the prod profile ([79b08](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/79b086428f3d7df) LisaWedin_Ductus)  

## 2.1.0 (2026-09-09)

### Features

-  forward self-service unassign to OUL ([0b62e](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/0b62e8853af7cbd) julolsso)  
-  forward borttagna_pga_behorighet from OUL unchanged ([9f1be](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/9f1be7fe797db7d) LisaWedin_Ductus)  
-  adds sid check with new service on opening new task ([1c6eb](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/1c6ebf49667fa2d) LisaWedin_Ductus)  
-  adds krav docs ([31f19](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/31f19db831da44e) LisaWedin_Ductus)  
-  adds backend token changes ([32ddb](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/32ddb03f2c1cc8a) LisaWedin_Ductus)  

### Bug Fixes

-  remove dead TasksRequest.varde field entirely ([249e9](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/249e9abcbe12660) LisaWedin_Ductus)  
-  stop leaking upstream error bodies, clarify unverified typId ([b088d](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/b088de536a00871) LisaWedin_Ductus)  
-  spotless ([df339](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/df3395e0d424d3c) LisaWedin_Ductus)  

### Dependency updates

- pin forsakringskassan/.github action to d1349e6 ([fb0bd](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/fb0bd4e834738a2) renovate[bot])  
### Other changes

**Merge remote-tracking branch 'origin/main' into revert/FKPOC-923-implementera-sid**


[ec8ae](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/ec8ae76463a1735) LisaWedin_Ductus *2026-09-01 07:05:54*


## 2.0.0 (2026-07-10)

### Breaking changes

-  release 1.1 ([d23ed](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/d23ed1949e7f409) julolsso)  

### Features

-  release 1.1 ([d23ed](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/d23ed1949e7f409) julolsso)  

## 1.0.0 (2026-06-16)

### Breaking changes

-  release 1.1.0 ([e1bbf](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/e1bbfc9ecfd7250) LisaWedin_Ductus)  
-  release 1.1.0 ([b3659](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/b365976e3901528) LisaWedin_Ductus)  

### Features

-  release 1.1.0 ([e1bbf](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/e1bbfc9ecfd7250) LisaWedin_Ductus)  
-  release 1.1.0 ([b3659](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/b365976e3901528) LisaWedin_Ductus)  

### Other changes

**Merge branch 'main' of https://github.com/Forsakringskassan/rimfrost-portal-bff**


[b3297](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/b329737640a61d5) LisaWedin_Ductus *2026-06-16 06:54:48*


## 0.0.1 (2026-06-15)

### Features

-  adds README ([13ec4](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/13ec441a1a52346) LisaWedin_Ductus)  
-  huge commit with everything ([80b90](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/80b90636b8a4055) LisaWedin_Ductus)  
-  registers the templatge ([10d43](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/10d43cef136fc98) LisaWedin_Ductus)  
-  adds runtime remote registry ([4295d](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/4295dc9312d703f) LisaWedin_Ductus)  
-  updates based on be changes ([c1250](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/c1250476645f29f) LisaWedin_Ductus)  
-  adds image building and env changes ([2c250](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/2c250f1bd18d287) LisaWedin_Ductus)  
-  add mock handlaggare data service ([bd6b8](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/bd6b8b2af2b110d) Jorgen Lindstrom)  
-  add handlaggare endpoint with mock fallback ([db465](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/db465b4bdbaf4f2) Jorgen Lindstrom)  
-  add transformUppgift utility ([cfc09](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/cfc09e4effb91d4) julolsso)  
-  adds empty and unused qualifications check with suggestions for logging parts, first draft. Removes some mock fallback and moves fallback files - to be deleted later ([f39b5](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/f39b5e3f6f10906) LisaWedin_Ductus)  
-  moves all mock to bff ([dd915](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/dd915f853083f88) LisaWedin_Ductus)  
-  cleans up comments, adds static id's for micro fe fallback matching, adds fallback on OUL null result ([2d99d](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/2d99d1a221e654c) Lisa Wedin)  

### Bug Fixes

-  removes cors filter and adds corse enabled ([1d5ef](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/1d5efb08297dff9) LisaWedin_Ductus)  
-  fixes typos ([c1a7e](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/c1a7e3fd04edfdf) LisaWedin_Ductus)  
-  adds 3030 to dev cors ([e1735](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/e173522a692b032) LisaWedin_Ductus)  
-  handles processing exceptions ([bbd7b](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/bbd7b7e91611115) LisaWedin_Ductus)  
-  updates error message ([34a74](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/34a749234436ac6) LisaWedin_Ductus)  
-  forward upstream HTTP status codes from OUL instead of swallowing as 500 ([f04d8](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/f04d83d76db0a6d) LisaWedin_Ductus)  
-  updates all docker related files to port 9001 ([08508](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/0850800b6feada0) LisaWedin_Ductus)  
-  adds disconnect to oul health check ([ca7cf](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/ca7cf99a7f0faaf) LisaWedin_Ductus)  
-  formatting ([40d40](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/40d40dc9ae55f45) LisaWedin_Ductus)  
-  resolve CI build failures ([44dd0](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/44dd03308ff3d48) LisaWedin_Ductus)  
-  moves dockerfiles ([f2c69](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/f2c69337cb00aeb) LisaWedin_Ductus)  
-  uses invalid pnrs ([5ef51](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/5ef518dc752dd03) LisaWedin_Ductus)  
-  adds back pnr ([7025a](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/7025a77c91f5bb6) LisaWedin_Ductus)  
-  upgrade Quarkus to 3.32.2 and fix test/serialization issues ([95b3b](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/95b3b27984b6231) LisaWedin_Ductus)  
-  resolve ambiguous equalTo static import in tests ([417ce](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/417ce5f2e5d26c4) LisaWedin_Ductus)  
-  remove PNR literals and fix invalid text block syntax ([021bf](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/021bf40ca184e18) LisaWedin_Ductus)  
-  set mvnw executable bit ([79916](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/7991685fc464139) LisaWedin_Ductus)  
-  build errors ([60cf1](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/60cf118c9544087) LisaWedin_Ductus)  
-  map yrkande to kundbehov in transformUppgift ([f41d3](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/f41d3673e79e3d3) Jorgen Lindstrom)  
-  fix task assignment response format and add handlaggare endpoint ([24cd5](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/24cd50dc222b0ae) Jorgen Lindstrom)  
-  add null checks and type safety to transformUppgift ([f8124](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/f81244a5efb39f1) Jorgen Lindstrom)  
-  refactoring ([dde4b](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/dde4bf518d22aac) LisaWedin_Ductus)  
-  removes local mock ([3639e](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/3639e5f1a5ae012) LisaWedin_Ductus)  
-  updates envs to align across project ([a8754](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/a8754f550f47889) LisaWedin_Ductus)  
-  update mock data and readme ([51c3e](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/51c3eb99a142619) Jorgen Lindstrom)  
-  resolve issue with operativ_uppgift/uppgift returning null ([6f186](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/6f1867a926b2196) julolsso)  
-  changes path to url in backend type ([68c8d](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/68c8d7f221e40d6) Lisa)  

### Dependency updates

- add renovate.json ([66d27](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/66d2739915c3fac) renovate[bot])  
### Other changes

**Merge branch 'main' of https://github.com/Forsakringskassan/rimfrost-portal-bff**


[0c1ef](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/0c1efc06316d6eb) LisaWedin_Ductus *2026-06-15 12:36:26*

**adds cors fix**


[2c628](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/2c628124397094a) LisaWedin_Ductus *2026-06-02 10:22:23*

**casts data as operativ uppgift to avoid unknown error**


[1f1f8](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/1f1f8e352866d2f) LisaWedin_Ductus *2026-04-07 05:38:08*

**updates type**


[8431a](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/8431a018d77b7d9) LisaWedin_Ductus *2026-04-02 06:35:31*

**merge fix**


[e325e](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/e325e4304d11504) LisaWedin_Ductus *2026-03-30 08:25:40*

**wip**


[68f10](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/68f102020ec47fc) LisaWedin_Ductus *2026-03-11 14:39:26*

**updates readme**


[2132b](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/2132b6c318fd720) Lisa *2026-02-06 10:00:58*

**wip**


[b18c2](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/b18c2c73b10f286) Lisa Wedin *2026-02-04 11:34:04*

**changes class to function**


[9fd8e](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/9fd8e1522a7918c) Lisa Wedin *2026-01-26 12:30:01*

**initial commit**


[bfabc](https://github.com/Forsakringskassan/rimfrost-portal-bff/commit/bfabc71ac33d91a) Lisa Wedin *2026-01-26 10:26:47*


