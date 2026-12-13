# Xalispain

SaaS de gestion opérationnelle et financière pour les boulangeries sénégalaises.

## Socle technique

- Java 21
- Spring Boot 3.5.16
- Maven Wrapper
- PostgreSQL
- Flyway
- Spring Web
- Spring Security
- Spring Data JPA
- Spring Validation
- Spring Boot Actuator
- JUnit 5 / Mockito via Spring Boot Test
- Testcontainers
- ArchUnit
- JaCoCo
- Checkstyle
- SpotBugs

## Architecture

Xalispain démarre comme un **modular monolith**.

Règle de dépendance :

```text
web → application → domain
             ↑
      infrastructure
```

Le domaine ne dépend ni de `web`, ni de `infrastructure`.

Les modules métier seront ajoutés progressivement après stabilisation du socle.

## Structure initiale

```text
xalispain/
├── config/
│   └── checkstyle/
│       └── checkstyle.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/xalispain/
│   │   │       └── XalispainApplication.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/
│           └── com/xalispain/
│               └── architecture/
│                   └── ArchitectureTest.java
├── .editorconfig
├── .gitattributes
├── .gitignore
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## Vérification locale

Depuis la racine :

### Windows

```powershell
.\mvnw.cmd clean verify
```

### Linux / macOS

```bash
./mvnw clean verify
```

Le premier build doit valider :

1. compilation Java 21 ;
2. tests JUnit ;
3. règles ArchUnit ;
4. Checkstyle ;
5. SpotBugs ;
6. JaCoCo ;
7. package Maven.

## Qualité

Le pipeline local utilise `verify` comme point de contrôle principal.

À mesure que le code métier augmente, le seuil de couverture JaCoCo sera relevé. Le squelette initial utilise volontairement un seuil de `0 %` afin de ne pas imposer artificiellement une couverture sur un projet qui ne contient encore aucun métier.

## Multi-tenant

Le tenant sera déterminé à partir du contexte authentifié côté backend. Un identifiant de tenant fourni arbitrairement par le frontend ne sera pas considéré comme une source d'autorité.

## Principes MVP

Ne pas introduire prématurément :

- microservices ;
- Kafka/RabbitMQ ;
- Redis ;
- Elasticsearch ;
- Kubernetes ;
- CQRS/event sourcing ;
- API Gateway ;
- service mesh.

Ces composants pourront être évalués uniquement si les besoins réels et les mesures de production le justifient.

## Prochaine étape

Après validation de ce socle :

1. observabilité de base ;
2. Flyway et première migration ;
3. socle tenant/utilisateur ;
4. produits et matières premières ;
5. stock ;
6. approvisionnement ;
7. production ;
8. caisse et ventes ;
9. dépenses et clôture ;
10. livreurs et recouvrement ;
11. reporting et tableaux de bord.
