# ScolarWeb – Gestion scolaire (JSP, Servlet, JDBC & Hibernate)

Application web Jakarta EE 10 de gestion des filières, étudiants, modules, notes et relevés de notes.

## Prérequis
- **JDK** : 17 ou 21+
- **Serveur web** : Apache Tomcat 10.1.x
- **Base de données** : MySQL 8.x ou MariaDB 10.x
- **Build** : Apache Maven 3.8+ / 3.9+

## 1. Initialisation de la base de données
Exécuter le script SQL fourni à la racine du projet pour créer la base `scolarweb`, l'utilisateur dédié `scolar_app` et le jeu de données de test :

```bash
sudo mysql < scolarweb.sql
```

Vérifier la connexion :
```bash
mysql -u scolar_app -p'Scolar#2026' -e "USE scolarweb; SHOW TABLES;"
```

## 2. Compilation et génération du WAR
```bash
mvn clean package
```
L'archive générée se trouve dans `target/scolarweb.war`.

## 3. Déploiement sur Tomcat 10.1
Copier `target/scolarweb.war` dans le répertoire `webapps/` d'Apache Tomcat 10.1 puis accéder à :
- `http://localhost:8080/scolarweb/`

### Comptes de démonstration
| Rôle | Identifiant | Mot de passe |
| :--- | :--- | :--- |
| Administrateur (`ADMIN`) | `admin` | `admin123` |
| Enseignant (`ENSEIGNANT`) | `kone` | `prof123` |
| Enseignant (`ENSEIGNANT`) | `diallo` | `prof123` |

## 4. Basculer entre JDBC (Partie A) et Hibernate (Partie B)
Dans `src/main/webapp/WEB-INF/web.xml`, modifier le paramètre `<context-param>` `dao.impl` :
- `jdbc` : utilise les implémentations `com.ecole.scolarweb.dao.jdbc.*`
- `hibernate` : utilise les implémentations `com.ecole.scolarweb.dao.hibernate.*`
