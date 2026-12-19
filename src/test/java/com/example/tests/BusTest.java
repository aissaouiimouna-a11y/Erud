package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Transport > Configuration > Bus (onglets « Bus » et « Chauffeurs »).
 * Les tests 1 à 7 sont en lecture seule. Les tests 8 à 11 créent un bus « BusAuto... »,
 * le modifient, puis le suppriment. Ils attribuent le chauffeur « vvv vvv » : si ce chauffeur
 * n'existe plus, adapter CHAUFFEUR_TEST. En cas d'échec du nettoyage, supprimer le bus à la main.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BusTest extends BaseTest {

    private static final String BASE_URL = "https://staging.erudaxis.com";
    private static final String PAGE_BUS = "/gestion-bus/configuration/bus";
    private static final String CHAUFFEUR_TEST = "vvv vvv";

    // Numéro du bus créé au test 8, réutilisé par les tests 9 à 11
    private static String busCree;

    private final By titreListe = By.xpath("//*[normalize-space(text())='Liste des Bus']");
    private final By boutonAjouterBus = By.xpath(
            "//button[contains(normalize-space(.),'Ajouter un Bus')]");
    private final By titreAjout = By.xpath("//*[normalize-space(text())='Ajouter un nouveau bus']");
    private final By titreModif = By.xpath("//*[normalize-space(text())='Modifier le Bus']");
    private final By troisPointsPremier = By.xpath(
            "(//*[local-name()='svg' and @data-testid='MoreVertIcon']/ancestor::button[1])[1]");

    private final By numeroBus = By.xpath("//input[@placeholder='Ex: B-001']");
    private final By immatriculation = By.xpath("//input[@placeholder='Ex: 200 TN 2178']");
    private final By carteGrise = By.xpath("//input[@placeholder='Ex: CG-2024-001']");
    private final By carteCarburant = By.xpath("//input[@placeholder='Ex: FC-001']");
    private final By typeBus = By.xpath("//input[@placeholder='Ex: Minibus 20 places']");
    private final By capacite = By.xpath(
            "(//*[starts-with(normalize-space(text()),'Capacité')])[last()]/following::input[1]");
    private final By listeChauffeur = By.xpath(
            "(//*[normalize-space(text())='Sélectionnez un chauffeur'])[1]");
    private final By boutonConfirmerAjout = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ',"
                    + "'abcdefghijklmnopqrstuvwxyz'),'ajouter le bus')]");
    private final By boutonConfirmerModif = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ',"
                    + "'abcdefghijklmnopqrstuvwxyz'),'modifier le bus')]");
    private final By annuler = By.xpath(
            "//button[normalize-space(.)='ANNULER' or normalize-space(.)='Annuler']");

    @Test
    @Order(1)
    void laPageAfficheLesOngletsEtLeBouton() {
        ouvrir(PAGE_BUS, titreListe);

        assertTrue(visibleComplet("Bus ("), "Onglet « Bus » absent");
        assertTrue(visibleComplet("Chauffeurs ("), "Onglet « Chauffeurs » absent");
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(boutonAjouterBus))
                .isDisplayed(), "Bouton « Ajouter un Bus » absent");
    }

    @Test
    @Order(2)
    void uneCarteDeBusAfficheSesInformations() {
        ouvrir(PAGE_BUS, titreListe);

        for (String libelle : new String[] {"Immatriculation", "Carte Grise", "Détails",
                "Type de Bus", "Carte Carburant"}) {
            assertTrue(visible("//*[normalize-space(text())='" + libelle + "']"),
                    "Information absente sur la carte du bus : " + libelle);
        }
    }

    @Test
    @Order(3)
    void leMenuDeLaCarteProposeModifierEtSupprimer() {
        ouvrir(PAGE_BUS, titreListe);

        cliquer(troisPointsPremier);

        assertTrue(visible("//*[normalize-space(text())='Modifier']"), "Action « Modifier » absente");
        assertTrue(visible("//*[normalize-space(text())='Supprimer']"), "Action « Supprimer » absente");
        // Aucun clic sur ces actions : cela modifierait ou supprimerait un vrai bus
    }

    @Test
    @Order(4)
    void lOngletChauffeursRemplaceLaListeDesBus() {
        ouvrir(PAGE_BUS, titreListe);
        ouvrirOngletChauffeurs();

        assertTrue(wait.until(ExpectedConditions.invisibilityOfElementLocated(titreListe)),
                "La liste des bus est toujours affichée");
    }

    @Test
    @Order(5)
    void lOngletChauffeursAfficheLesCartes() {
        ouvrir(PAGE_BUS, titreListe);
        ouvrirOngletChauffeurs();

        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[contains(normalize-space(.),'Ajouter un Chauffeur')]")))
                .isDisplayed(), "Bouton « Ajouter un Chauffeur » absent");
        for (String libelle : new String[] {"contact", "téléphone", "email", "adresse", "ville", "pays"}) {
            assertTrue(visible("//*[translate(normalize-space(text()),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ',"
                    + "'abcdefghijklmnopqrstuvwxyzé')='" + libelle + "']"),
                    "Information absente sur la carte du chauffeur : " + libelle);
        }
    }

    @Test
    @Order(6)
    void leMenuDuChauffeurProposeModifierEtSupprimer() {
        ouvrir(PAGE_BUS, titreListe);
        ouvrirOngletChauffeurs();

        cliquer(troisPointsPremier);

        assertTrue(visible("//*[normalize-space(text())='Modifier']"), "Action « Modifier » absente");
        assertTrue(visible("//*[normalize-space(text())='Supprimer']"), "Action « Supprimer » absente");
    }

    @Test
    @Order(7)
    void laFenetreAjouterProposeLesChampsEtResteOuverteSiVide() {
        ouvrir(PAGE_BUS, titreListe);
        cliquer(boutonAjouterBus);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreAjout));

        for (By champ : new By[] {numeroBus, immatriculation, carteGrise, carteCarburant, typeBus}) {
            assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(champ)).isDisplayed(),
                    "Champ du formulaire absent");
        }
        assertTrue(visible("//*[normalize-space(text())='Sélectionnez un chauffeur']"),
                "Liste « Chauffeur » absente");

        cliquer(boutonConfirmerAjout);
        pause(1000);
        assertTrue(visible("//*[normalize-space(text())='Ajouter un nouveau bus']"),
                "La fenêtre ne doit pas se fermer avec un formulaire vide");
        cliquer(annuler);
    }

    @Test
    @Order(8)
    void creerUnBus() {
        String suffixe = String.valueOf(System.currentTimeMillis()).substring(6); // 7 chiffres
        String numero = "BusAuto" + suffixe;

        ouvrir(PAGE_BUS, titreListe);
        cliquer(boutonAjouterBus);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreAjout));

        saisir(numeroBus, numero);
        saisir(immatriculation, "200 TN " + suffixe.substring(3));
        saisir(carteGrise, "CG-" + suffixe);
        saisir(carteCarburant, "FC-" + suffixe);
        saisir(typeBus, "Minibus 20 places");
        remplacer(capacite, "20");
        cliquer(listeChauffeur);
        pause(500);
        cliquer(By.xpath("(//*[contains(normalize-space(text()),'" + CHAUFFEUR_TEST + "')])[last()]"));
        pause(500);

        cliquer(boutonConfirmerAjout);
        validerConfirmationEventuelle();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(titreAjout));

        busCree = numero;
        System.out.println("CREATION BUS OK : " + busCree);
    }

    @Test
    @Order(9)
    void busPresentDansLaListe() {
        Assumptions.assumeTrue(busCree != null, "Aucun bus créé : vérification ignorée");

        ouvrir(PAGE_BUS, titreListe);
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(carte(busCree)))
                .isDisplayed(), "Bus absent de la liste : " + busCree);
    }

    @Test
    @Order(10)
    void modifierLeBusCree() {
        Assumptions.assumeTrue(busCree != null, "Aucun bus créé : modification ignorée");

        ouvrir(PAGE_BUS, titreListe);
        cliquer(menuTroisPoints(busCree));
        cliquer(By.xpath("//*[normalize-space(text())='Modifier']"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreModif));

        remplacer(typeBus, "TypeAuto");
        cliquer(boutonConfirmerModif);
        validerConfirmationEventuelle();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(titreModif));

        ouvrir(PAGE_BUS, titreListe);
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(carte("TypeAuto")))
                .isDisplayed(), "Le nouveau type de bus n'apparaît pas");
    }

    // Nettoyage : supprime le bus de test via le menu des trois points de sa carte
    @Test
    @Order(11)
    void nettoyerLeBusCree() {
        Assumptions.assumeTrue(busCree != null, "Aucun bus créé : nettoyage ignoré (par sécurité)");

        ouvrir(PAGE_BUS, titreListe);
        cliquer(menuTroisPoints(busCree));
        cliquer(By.xpath("//*[normalize-space(text())='Supprimer']"));
        confirmSwal(3);

        ouvrir(PAGE_BUS, titreListe);
        assertTrue(wait.until(ExpectedConditions.invisibilityOfElementLocated(carte(busCree))),
                "Le bus est toujours présent : " + busCree);
        System.out.println("NETTOYAGE OK : " + busCree);
    }

    // ---------- Outils ----------

    private void ouvrirOngletChauffeurs() {
        cliquer(By.xpath("//*[contains(normalize-space(.),'Chauffeurs (')"
                + " and not(*[contains(normalize-space(.),'Chauffeurs (')])]"));
    }

    private void validerConfirmationEventuelle() {
        pause(1500);
        List<WebElement> ok = driver.findElements(By.xpath("//button[contains(@class,'swal2-confirm')]"));
        if (!ok.isEmpty()) {
            safeClick(ok.get(0));
        }
    }

    private By carte(String texte) {
        return By.xpath("//*[contains(text(),'" + texte + "')]");
    }

    // Bouton « trois points » de la carte qui contient le texte
    private By menuTroisPoints(String texte) {
        return By.xpath("(//*[contains(text(),'" + texte + "')]"
                + "/ancestor::div[.//*[local-name()='svg' and @data-testid='MoreVertIcon']])[last()]"
                + "//*[local-name()='svg' and @data-testid='MoreVertIcon']/ancestor::button[1]");
    }

    // Texte réparti sur plusieurs nœuds (ex. « Bus » puis « (1) ») : on cherche l'élément
    // le plus petit dont le texte complet contient la phrase
    private boolean visibleComplet(String phrase) {
        return visible("//*[contains(normalize-space(.),'" + phrase + "')"
                + " and not(*[contains(normalize-space(.),'" + phrase + "')])]");
    }

    private boolean visible(String xpath) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath))).isDisplayed();
    }

    // Ouvre une page : essaie openPage(chemin), puis l'URL complète si l'on est ailleurs
    private void ouvrir(String chemin, By attendu) {
        openPage(chemin);
        if (!driver.getCurrentUrl().contains(chemin)) {
            driver.get(BASE_URL + chemin);
        }
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(attendu));
        } catch (TimeoutException e) {
            System.out.println("DIAGNOSTIC URL=" + driver.getCurrentUrl()
                    + " | TITRE=" + driver.getTitle());
            throw e;
        }
    }

    private void saisir(By champ, String valeur) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(champ));
        element.click();
        element.sendKeys(valeur);
    }

    // Remplace la valeur existante (champ prérempli, ex. capacité « 0 » ou formulaire de modification)
    private void remplacer(By champ, String valeur) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(champ));
        element.click();
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"), valeur);
    }

    private void cliquer(By cible) {
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(cible));
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        safeClick(element);
    }
}
