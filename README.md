# Pénzügyi Követő

Spring Boot + Thymeleaf + Spring Security + PostgreSQL alapú webalkalmazás.

## Funkciók
- Bejelentkezés (Spring Security form login, BCrypt, session) és regisztráció
- **Tranzakciók** (bevétel/kiadás): listázás, felvitel, módosítás, törlés
- **Kategóriák**: listázás, felvitel, módosítás, törlés (használatban lévő kategória nem törölhető)
- Kapcsolat: egy kategóriához több tranzakció tartozik (1:N)
- Extra: egyenleg, összesítők, kiadás-diagram kategóriánként, havi limit túllépés figyelmeztetés

## Követelmények
JDK 17+ (a pom.xml szerinti verzió), Docker

## Indítás
```bash
docker compose up -d
./mvnw spring-boot:run
```
Elérés: http://localhost:8080 (a bejelentkezés a főoldalon, a jobb felső gombbal)

Opcionális: `DB_PASSWORD` környezeti változóval felülírható az adatbázis jelszava.# Penz-gyiK-vet-
