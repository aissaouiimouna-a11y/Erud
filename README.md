# Test Selenium – Login + redirection /dashboard/default

## Prérequis
- Java 17+, Maven 3.8+, Google Chrome

## Configuration
Modifier `src/test/resources/config.properties` (surtout `base.url` et `login.path`).

## Lancer
    mvn test
    mvn test -Dbase.url=https://monsite.com -Dheadless=true

## Si les champs ne sont pas trouvés
Adapter les sélecteurs CSS dans `LoginTest.java`.
