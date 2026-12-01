# Atelier 3 — Communication synchrone

Java 17, Spring Boot 3.2.5, Spring Cloud 2023.0.4, OpenFeign, Eureka, H2.

## Démarrage
1. Dans le dépôt original, démarrer MySQL et initialiser le schéma job_db selon le README du dépôt.
2. Démarrer discovery (8761), candidat (8081), job (8082), en attendant leur inscription dans Eureka.
3. Depuis microservices/candidature, exécuter `mvn test` puis `mvn spring-boot:run`.
4. Le gateway original utilise aussi 8085 : ne pas le démarrer pour cet atelier, ou le lancer avec `--server.port=8080` si libre. Son routage lb://canditature reste compatible.
5. Ouvrir http://localhost:8761 et http://localhost:8085/swagger-ui/index.html.

Le nom Eureka CANDITATURE (orthographe du sujet) est conservé. H2 local persistant dans data/. Les fournisseurs sont recherchés par nom Eureka, sans URL directe.

## API
Base: `/mic3/candidature`

- GET `/candidat/{id}` : démonstration Feign.
- GET `/applications?candidateId=1&jobId=2` : filtres indépendants facultatifs.
- GET `/applications/{id}` : candidature, candidat et job.
- POST `/applications` : création (201), réponse enrichie candidat + job + catégorie.
- PUT `/applications/{id}` : motivation et/ou applicationDate.
- DELETE `/applications/{id}` : retrait (204).

Exemple POST (remplacer les identifiants par ceux des fournisseurs réellement créés):
```json
{"candidateId":1,"jobId":2,"motivation":"Je souhaite rejoindre votre équipe."}
```

## Vérifications manuelles
Créer un candidat et une offre disponible via les Swagger des fournisseurs (8081 et 8082). Utiliser leurs identifiants retournés.

| Scénario | Attendu |
|---|---|
| POST valide | 201, Location, date du jour |
| POST identique | 409 |
| PATCH sur job `/api/jobs/{id}/availability?available=false`, puis POST | 409 |
| POST candidat inconnu | 404 |
| POST job inconnu | 404 |
| POST date future | 400 |
| Arrêt candidat, attendre actualisation Eureka, POST valide | 503 |
| Réponse distante JSON non décodable | 502 |
| GET détail | 200 et deux DTO distants |
| PUT motivation/date puis GET | 200 et valeurs modifiées |
| DELETE puis GET | 204 puis 404 |

Capturer le dashboard Eureka avec CANDIDAT, JOB, CANDITATURE, le POST 201, le POST 409 et les logs Feign. Les captures doivent provenir de votre exécution réelle. Tests unitaires fournis mais non exécutés dans l'environnement de préparation.

## Organisation
Package `esprit.canditature` : `dto`, `entity`, `feignClient`, `repository`, `service` (interface `ICandidatureService` et implémentation `CandidatureService`), `controller`. La classe principale est `CanditatureApplication`. Les noms suivent les exemples de séance ; les chemins HTTP restent ceux du sujet et du dépôt réel.
