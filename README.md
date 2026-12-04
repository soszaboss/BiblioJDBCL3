# BiblioJDBCL3 — Gestion de Bibliothèque Universitaire (JDBC Pur)

Application Java 17 en mode console développée en **JDBC pur (`java.sql.*`)** sans aucun framework ORM (ni JPA, ni Hibernate), organisée en 4 couches strictes (`ui → service → dao → base de données`) et portable entre **PostgreSQL 15+** et **MySQL 8+**.

---

## Prérequis

- **Java 17** ou supérieur (`java -version`)
- **Apache Maven 3.8+** (`mvn -version`)
- **Docker** (recommandé pour lancer PostgreSQL ou MySQL en 1 commande) ou un serveur PostgreSQL 15+ / MySQL 8+ local

---

## 1. Démarrer la base de données (Docker recommandé)

### Option A — PostgreSQL 16 (par défaut)
Le fichier `docker-compose.yml` initialise automatiquement la base `biblio_l3`, le schéma (`sql/schema-postgres.sql`) et le jeu de données (`sql/data.sql` : 6 catégories, 12 auteurs, 30 livres, 15 étudiants, 22 emprunts dont 4 en retard) :

```bash
docker compose up -d postgres
```

### Option B — MySQL 8+ (profil optionnel)
```bash
docker compose --profile mysql up -d mysql
```

### Option C — Base locale sans Docker
Créez la base `biblio_l3` et l'utilisateur `biblio` (mot de passe `biblio`), puis exécutez dans l'ordre :
- **PostgreSQL** : `sql/schema-postgres.sql` puis `sql/data.sql`
- **MySQL 8+** : `sql/schema-mysql.sql` puis `sql/data.sql`

---

## 2. Configurer `db.properties`

Les identifiants ne sont jamais écrits en dur dans le code et `src/main/resources/db.properties` est ignoré par Git (`.gitignore`).

Copiez le fichier d'exemple :
```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

Exemple pour **PostgreSQL** :
```properties
db.url=jdbc:postgresql://localhost:5432/biblio_l3
db.user=biblio
db.password=biblio
```

Pour basculer vers **MySQL**, modifiez uniquement `db.url` dans `db.properties` (aucun changement dans le code Java) :
```properties
db.url=jdbc:mysql://localhost:3306/biblio_l3?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=biblio
db.password=biblio
```

---

## 3. Compiler, tester et lancer l'application

### Compilation & exécution des tests JUnit 5
```bash
mvn clean package
```
Les tests JUnit 5 valident notamment les règles métier, les statistiques SQL et le **rollback réel** des transactions JDBC en cas de refus ou d'erreur SQL.

### Lancer l'application console
Avec Maven :
```bash
mvn exec:java
```

Ou via le JAR exécutable généré dans `target/` :
```bash
java -jar target/BiblioJDBCL3-1.0-SNAPSHOT.jar
```

*(Pour désactiver les couleurs ANSI si votre terminal ne les supporte pas, définissez `NO_COLOR=true`.)*

---

## Architecture du projet

```text
BiblioJDBCL3/
├── pom.xml
├── docker-compose.yml
├── sql/
│   ├── schema-postgres.sql
│   ├── schema-mysql.sql
│   └── data.sql
└── src/
    ├── main/
    │   ├── java/sn/isi/biblio/
    │   │   ├── Main.java
    │   │   ├── config/       (DatabaseConnection)
    │   │   ├── exception/    (DaoException, BusinessRuleException)
    │   │   ├── model/        (Category, Author, Book, Student, Loan + stats/)
    │   │   ├── dao/          (GenericDao + implémentations JDBC pur + StatisticsDao)
    │   │   ├── service/      (Règles métier & transactions commit/rollback)
    │   │   └── ui/           (ConsoleTheme, TableRenderer, InputHelper, 6 menus)
    │   └── resources/
    │       └── db.properties.example
    └── test/java/sn/isi/biblio/
        ├── TestDatabaseHelper.java
        └── service/
            ├── LoanServiceTransactionTest.java
            └── CatalogAndStatsTest.java
```

---

## Fonctionnalités couvertes

- **Module 1 — Catégories** : CRUD, unicité du libellé, comptage des livres en SQL, refus de suppression si livres associés.
- **Module 2 — Auteurs** : CRUD, recherche partielle insensible à la casse, bibliographie d'un auteur.
- **Module 3 — Livres** : CRUD, ISBN unique, refus de suppression si emprunt en cours, recherche multicritère (titre, ISBN, auteur, catégorie), fiche détaillée en 1 requête `JOIN`, **pagination 10 livres/page (`LIMIT`/`OFFSET`)**.
- **Module 4 — Étudiants** : CRUD (matricule & email uniques, niveaux `L1`–`M2`), recherche par matricule/nom, historique des emprunts.
- **Module 5 — Emprunts** : vérification des 3 règles métier (stock ≥ 1, < 3 emprunts en cours, 0 retard), emprunt et retour **en transaction atomique (`setAutoCommit(false)` / `commit()` / `rollback()`)**, liste des emprunts en cours/en retard avec jours de retard, **pénalité automatique de 100 FCFA/jour de retard**.
- **Module 6 — Statistiques 100% SQL** : Top 5 livres les plus empruntés, emprunts par catégorie, Top 5 étudiants actifs, taux d'occupation du fonds.
