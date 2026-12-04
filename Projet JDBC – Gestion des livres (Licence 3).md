Projet JDBC – Gestion des livres (Licence 3\) 

Projet JDBC – Gestion des livres (Licence 3\) @Abdoulaye GAYE 

*Software Engineer, DevOps* 

1\. Contexte et objectifs 

Vous développez **BiblioJDBCL3**, une application Java en mode console qui gère le fonds de livres de la bibliothèque universitaire et les emprunts des étudiants. Toute la persistance passe par **JDBC pur**, sans framework ORM (pas de JPA, pas d'Hibernate). 

La bibliothèque gère aujourd'hui ses livres sur un cahier : on ne sait pas combien d'exemplaires sont disponibles, qui a emprunté quoi, ni quels emprunts sont en retard. Votre application doit résoudre ces trois problèmes. 

À la fin du projet, vous saurez : 

concevoir un schéma relationnel et l'écrire en SQL (DDL) pour PostgreSQL et/ou MySQL ; 

établir une connexion JDBC propre à partir d'un fichier de configuration ; écrire des requêtes paramétrées avec PreparedStatement et exploiter un ResultSet ; 

organiser le code en couches (modèle, DAO, service, présentation) ; gérer les transactions ( commit / rollback ) et les exceptions SQL ; 

livrer un projet Maven exécutable, versionné sur GitHub. 

Le projet est réalisé **ensemble en classe**, étape par étape, en **2 séances de 3 heures**. Chaque étudiant code sa propre version dans son propre dépôt GitHub. 

2\. Environnement technique 

| Élément  | Choix imposé |
| :---- | :---- |
| Langage  | Java 17 ou supérieur |
| Build  | Maven ( pom.xml fourni par le binôme) |
| SGBD  | PostgreSQL 15+ **ou** MySQL 8+ (au choix ; les deux en option) |
| Driver  | org.postgresql:postgresql ou  com.mysql:mysql-connector-j |

Page 1 of 10  
Projet JDBC – Gestion des livres (Licence 3\) 

| Élément  | Choix imposé |
| ----- | :---- |
| Accès aux données  | JDBC pur ( java.sql.\* ) — ORM interdit |
| Interface  | Console (menu texte avec Scanner ) |
| Tests  | JUnit 5 |
| Versionnement  | Git \+ dépôt GitHub (public ou partagé avec l'enseignant) |
| Base de données locale  | Docker recommandé ( docker run postgres ou docker run mysql ) |

Les paramètres de connexion (URL, utilisateur, mot de passe) ne doivent **jamais** être écrits en dur dans le code. Ils sont lus depuis un fichier 

src/main/resources/db.properties , par exemple : 

db.url=jdbc:postgresql://localhost:5432/biblio\_l3 

\# db.url=jdbc:mysql://localhost:3306/biblio\_l3 

db.user=biblio 

db.password=biblio 

3\. Fonctionnalités demandées 

L'application propose un menu principal avec six modules. Chaque fonctionnalité marquée **(O)** est obligatoire ; **(B)** est facultatif, pour aller plus loin. 

**Module 1 — Catégories** 

1\. Ajouter, modifier, supprimer une catégorie (O). Le libellé est unique. 2\. Lister toutes les catégories avec le nombre de livres de chacune (O). 3\. Refuser la suppression d'une catégorie qui contient encore des livres, avec un message clair (O). 

**Module 2 — Auteurs** 

1\. CRUD complet sur les auteurs : nom, prénom, nationalité (O). 

2\. Rechercher un auteur par nom, partiel et insensible à la casse (O). 3\. Afficher la liste des livres d'un auteur (O). 

**Module 3 — Livres** 

1\. Ajouter un livre : ISBN (unique), titre, année de publication, éditeur, nombre de pages, catégorie, nombre d'exemplaires total (O). 

Page 2 of 10  
Projet JDBC – Gestion des livres (Licence 3\) 

2\. Associer un auteur à un livre : un livre a **un seul auteur**, un auteur peut avoir écrit plusieurs livres (O). 

3\. Modifier, supprimer un livre ; la suppression est refusée si un emprunt est en cours (O). 

4\. Rechercher par titre, ISBN, auteur ou catégorie (O). 

5\. Afficher le détail d'un livre : auteur, catégorie, exemplaires disponibles / total (O). 6\. Pagination des listes (10 livres par page) avec LIMIT / OFFSET (B). **Module 4 — Étudiants** 

1\. CRUD sur les étudiants : matricule (unique), nom, prénom, email (unique), filière, niveau (L1 à M2) (O). 

2\. Rechercher un étudiant par matricule ou par nom (O). 

3\. Afficher l'historique des emprunts d'un étudiant (O). 

**Module 5 — Emprunts** 

1\. Enregistrer un emprunt : un étudiant, un livre, date d'emprunt \= aujourd'hui, date de retour prévue \= \+14 jours (O). 

2\. Règles métier à vérifier avant l'emprunt (O) : 

au moins un exemplaire disponible ; 

l'étudiant a **moins de 3** emprunts en cours ; 

l'étudiant n'a **aucun** emprunt en retard. 

3\. L'emprunt et la décrémentation du stock disponible se font dans **une seule transaction** (O). 

4\. Enregistrer un retour : date de retour effective, réincrémentation du stock, dans une transaction (O). 

5\. Lister les emprunts en cours et les emprunts en retard, avec le nombre de jours de retard (O). 

6\. Calculer une pénalité de 100 FCFA par jour de retard au moment du retour (B). **Module 6 — Statistiques (O)** 

Les 5 livres les plus empruntés. 

Le nombre d'emprunts par catégorie. 

Les 5 étudiants les plus actifs. 

Le taux d'occupation du fonds (exemplaires empruntés / total). 

Ces statistiques doivent être calculées **en SQL** ( GROUP BY , COUNT , JOIN ), pas en Java. Page 3 of 10  
Projet JDBC – Gestion des livres (Licence 3\) 

4\. Modèle de données 

Le schéma comporte cinq tables. Vous pouvez ajouter des colonnes, mais pas en retirer. Les noms de tables, colonnes, classes et attributs sont en **anglais**. 

| Table  | Rôle  | Clés et contraintes principales |
| ----- | ----- | :---- |
| category  | Classement des livres  | PK id , label UNIQUE |
| author  | Auteurs  | PK id |
| book  | Fonds documentaire  | PK id , isbn UNIQUE, FK category\_id et author\_id , available\_copies entre 0 et total\_copies |
| student  | Emprunteurs  | PK id , student\_number et email UNIQUE |
| loan  | Emprunts  | PK id , FK student\_id et book\_id , return\_date NULL tant que le livre n'est pas rendu |

Un emprunt est **en cours** quand return\_date IS NULL . Il est **en retard** quand il est en cours et que due\_date \< CURRENT\_DATE . 

Page 4 of 10  
Projet JDBC – Gestion des livres (Licence 3\) 

Diagramme de classes 

![][image1]diagramme de classes · 5 classes, 4 associations 

Une catégorie regroupe plusieurs livres, un auteur peut avoir écrit plusieurs livres mais chaque livre a un seul auteur, et chaque emprunt relie un étudiant à un livre. Chaque classe a aussi ses constructeurs, getters/setters et toString() , non représentés ici. 

Script de référence pour **PostgreSQL** ( sql/schema-postgres.sql ) : 

CREATE TABLE category ( 

id SERIAL PRIMARY KEY, 

label VARCHAR(100) NOT NULL UNIQUE 

); 

CREATE TABLE author ( 

id SERIAL PRIMARY KEY, 

last\_name VARCHAR(100) NOT NULL, 

first\_name VARCHAR(100), 

nationality VARCHAR(60) 

); 

CREATE TABLE book ( 

id SERIAL PRIMARY KEY, 

isbn VARCHAR(17) NOT NULL UNIQUE, 

Page 5 of 10  
Projet JDBC – Gestion des livres (Licence 3\) 

title VARCHAR(255) NOT NULL, 

publication\_year INT, 

publisher VARCHAR(150), 

page\_count INT CHECK (page\_count \> 0), 

total\_copies INT NOT NULL CHECK (total\_copies \>= 0), 

available\_copies INT NOT NULL, 

category\_id INT NOT NULL REFERENCES category(id), 

author\_id INT NOT NULL REFERENCES author(id), 

CHECK (available\_copies BETWEEN 0 AND total\_copies) 

); 

CREATE TABLE student ( 

id SERIAL PRIMARY KEY, 

student\_number VARCHAR(20) NOT NULL UNIQUE, 

last\_name VARCHAR(100) NOT NULL, 

first\_name VARCHAR(100) NOT NULL, 

email VARCHAR(150) NOT NULL UNIQUE, 

program VARCHAR(100), 

level VARCHAR(2) CHECK (level IN ('L1','L2','L3','M1','M2')) ); 

CREATE TABLE loan ( 

id SERIAL PRIMARY KEY, 

student\_id INT NOT NULL REFERENCES student(id), 

book\_id INT NOT NULL REFERENCES book(id), 

loan\_date DATE NOT NULL DEFAULT CURRENT\_DATE, 

due\_date DATE NOT NULL, 

return\_date DATE, 

penalty INT DEFAULT 0 

); 

Pour **MySQL** ( sql/schema-mysql.sql ), adaptez au minimum : 

SERIAL devient INT AUTO\_INCREMENT ; 

déclarez ENGINE=InnoDB sur chaque table (clés étrangères et transactions) ; déclarez les clés étrangères avec FOREIGN KEY (...) REFERENCES ... en fin de table ; 

DEFAULT CURRENT\_DATE s'écrit DEFAULT (CURRENT\_DATE) en MySQL 8\. 

Fournissez aussi un script sql/data.sql avec au moins **5 catégories, 10 auteurs, 30 livres, 15 étudiants et 20 emprunts**, dont quelques-uns en retard pour tester les règles. 

Page 6 of 10  
Projet JDBC – Gestion des livres (Licence 3\) 

5\. Architecture imposée 

Le code suit quatre couches. Chaque couche n'appelle que celle du dessous : **présentation → service → DAO → base de données**. Aucune requête SQL ne doit apparaître hors de la couche DAO. 

| Couche  | Package  | Responsabilité |
| ----- | ----- | :---- |
| Modèle  | sn.isi.biblio.model  | Classes métier ( Book , Author , Category , Student , Loan ) : attributs privés,  constructeurs, getters/setters, toString() |
| DAO  | sn.isi.biblio.dao  | Interfaces \+ implémentations JDBC, une par entité |
| Service  | sn.isi.biblio.service  | Règles métier, transactions, validation des saisies |
| Présentation  | sn.isi.biblio.ui  | Menus console, affichage, lecture clavier |
| Utilitaires  | sn.isi.biblio.config  | Connexion à la base, lecture de  db.properties |
| Exceptions  | sn.isi.biblio.exception  | DaoException , BusinessRuleException |

Arborescence attendue : 

biblio-l3/ 

├── pom.xml 

├── README.md 

├── docker-compose.yml (recommandé) 

├── sql/ 

│ ├── schema-postgres.sql 

│ ├── schema-mysql.sql 

│ └── data.sql 

└── src/ 

├── main/java/sn/isi/biblio/ 

│ ├── Main.java 

│ ├── config/DatabaseConnection.java 

│ ├── model/ 

│ ├── dao/ (BookDao.java, BookDaoImpl.java, ...) 

│ ├── service/ 

│ ├── ui/ 

│ └── exception/ 

├── main/resources/db.properties 

└── test/java/sn/isi/biblio/ 

Page 7 of 10  
Projet JDBC – Gestion des livres (Licence 3\) 

Chaque DAO expose au minimum ce contrat générique : 

public interface GenericDao\<T, ID\> { 

T save(T entity); // INSERT, renvoie l'entité avec son id généré 

Optional\<T\> findById(ID id); 

List\<T\> findAll(); 

boolean update(T entity); 

boolean deleteById(ID id); 

} 

Les DAO spécifiques ajoutent leurs méthodes, par exemple 

BookDao.findByTitle(String keyword) ou LoanDao.findOverdue() . 

6\. Exigences techniques JDBC 

Ces règles s'appliquent à tout le code du projet. La règle 1 est la plus importante. 

1\. **Requêtes paramétrées uniquement** : toute requête qui contient une saisie utilisateur passe par PreparedStatement et ses setXxx() . La concaténation de chaînes dans le SQL est interdite (risque d'injection SQL). 

2\. **Fermeture des ressources** : Connection , PreparedStatement et ResultSet sont fermés avec try-with-resources . 

3\. **Connexion centralisée** : une seule classe DatabaseConnection lit db.properties et fournit les connexions via DriverManager.getConnection(...) . 

4\. **Clés générées** : après un INSERT , l'id est récupéré avec 

Statement.RETURN\_GENERATED\_KEYS et getGeneratedKeys() . 

5\. **Transactions** : les opérations d'emprunt et de retour utilisent setAutoCommit(false) , puis commit() en cas de succès et rollback() en cas d'erreur. Ces deux opérations touchent deux tables et doivent rester cohérentes. 

6\. **Exceptions** : les SQLException sont capturées dans les DAO et relancées en DaoException (non vérifiée). La couche UI affiche un message lisible, jamais une pile d'appels. 

7\. **Mapping** : une méthode privée mapRow(ResultSet rs) par DAO transforme une ligne en objet métier. 

8\. **Jointures** : l'affichage du détail d'un livre (auteur \+ catégorie) se fait en une requête avec JOIN , pas en plusieurs requêtes successives. 

9\. **Portabilité** : si vous livrez les deux SGBD, seul db.properties change entre PostgreSQL et MySQL. Le code Java reste identique. 

Exemple de transaction attendu pour un emprunt : 

Page 8 of 10  
Projet JDBC – Gestion des livres (Licence 3\) 

public Loan borrowBook(int studentId, int bookId) { 

try (Connection cnx \= DatabaseConnection.getConnection()) { 

cnx.setAutoCommit(false); 

try { 

checkBusinessRules(cnx, studentId, bookId); // lève 

BusinessRuleException 

Loan loan \= loanDao.save(cnx, new Loan(studentId, bookId)); 

bookDao.decrementAvailableCopies(cnx, bookId); 

cnx.commit(); 

return loan; 

} catch (Exception ex) { 

cnx.rollback(); 

throw ex; 

} 

} catch (SQLException ex) { 

throw new DaoException("Emprunt impossible", ex); 

} 

} 

La même Connection est passée aux deux DAO : c'est ce qui les place dans la même transaction. 

7\. Déroulement en classe (2 séances de 3 h) 

Chaque étape est codée ensemble en classe, puis chaque étudiant la reproduit et la termine dans son dépôt. Chaque séance se termine par au moins un commit. 

1\. **Séance 1 (3 h) — Base de données, connexion et DAO** 

Lancer PostgreSQL ou MySQL (Docker conseillé), exécuter schema-\*.sql et data.sql . 

Créer le projet Maven, ajouter le driver, coder DatabaseConnection et tester la connexion. 

Coder les classes du modèle à partir du diagramme de classes. 

Implémenter ensemble CategoryDao et BookDao (CRUD \+ recherche). À terminer avant la séance 2 : AuthorDao et StudentDao , sur le même modèle. 2\. **Séance 2 (3 h) — Emprunts, transactions et interface console** 

Implémenter LoanDao et LoanService avec les règles métier. 

Coder les transactions d'emprunt et de retour, puis tester le rollback . Construire le menu console et brancher les services. 

Écrire les requêtes de statistiques. 

Page 9 of 10  
Projet JDBC – Gestion des livres (Licence 3\) 

À terminer après la séance : README.md , tests JUnit, fonctionnalités facultatives (B). 

8\. Livrables et modalités de rendu 

Chaque étudiant crée **son propre dépôt GitHub** dès la première séance et envoie le lien à l'enseignant. Le dépôt est mis à jour après chaque séance. 

Un dépôt GitHub personnel nommé biblio-jdbc-l3-\<classe\>-\<prenom\>-\<nom\> , public ou partagé avec l'enseignant. 

Un historique de commits réguliers, au moins un par séance. 

Les scripts sql/schema-postgres.sql et/ou sql/schema-mysql.sql , plus sql/data.sql . 

Un projet Maven qui compile avec mvn clean package sans erreur. 

Un README.md : prérequis, création de la base, configuration de db.properties , commande de lancement. 

Un fichier db.properties.example versionné ; le vrai db.properties est dans .gitignore . 

Quelques tests JUnit, dont un sur le rollback d'un emprunt refusé. Date limite de rendu : *à compléter par l'enseignant*. 

Page 10 of 10

[image1]: <data:image/png;base64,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>