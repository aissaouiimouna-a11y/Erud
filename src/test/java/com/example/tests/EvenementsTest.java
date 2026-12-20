package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Événements > Liste et Kanban.
 * Les tests 6 à 8 créent un vrai événement sur le staging (en ligne, capacité 2,
 * dans 30 jours) puis le suppriment. S'il reste un événement « EvtAuto... », le supprimer à la main.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class EvenementsTest extends BaseTest {

    private static final String BASE_URL = "https://staging.erudaxis.com";
    private static final String PAGE_LISTE = "/schooling/listEvents";
    private static final String PAGE_AJOUT = "/schooling/listEvents/ajouterEvent";
    private static final String PAGE_KANBAN = "/schooling/kanbanEvents";
    private static final String PAGE_AJOUT_KANBAN = "/schooling/kanbanEvents/ajouterEvent";

    // Nom de l'événement créé au test 6, réutilisé par les tests 7 et 8
    private static String nomCree;

    private final By titreListe = By.xpath("//*[contains(text(),'Liste des événements')]");
    private final By titreKanban = By.xpath("//*[contains(text(),'Kanban des événements')]");
    private final By titreAjout = By.xpath("//*[normalize-space(text())='Ajouter événement']");
    private final By boutonAjouterEvenement = By.xpath(
            "//button[contains(translate(normalize-space(.),'ÉAJOUTERVNM','éajoutervnm'),"
                    + "'ajouter événement')]");
    private final By rechercheListe = By.xpath("//input[@placeholder='Rechercher...']");

    // Formulaire d'ajout
    private final By nom = By.xpath("//input[contains(@placeholder,'nom de l')]");
    private final By capacite = By.xpath("//input[@placeholder='capacite']");
    private final By lienEvenement = By.xpath(
            "(//*[contains(normalize-space(text()),'Lien de l')]/following::input)[1]");
    private final By dateDebut = By.xpath(
            "(//*[contains(normalize-space(text()),'Date de Début')]/following::input)[1]");
    private final By heureDebut = By.xpath(
            "(//*[contains(normalize-space(text()),'Heure de Début')]/following::input)[1]");
    private final By description = By.xpath("(//div[@contenteditable='true'])[last()]");
    private final By payant = By.xpath("//*[normalize-space(text())='Payant']");
    private final By ajouter = By.xpath(
            "//button[translate(normalize-space(.),'AJOUTER','ajouter')='ajouter']");

    @Test
    @Order(1)
    void listeAfficheLesOnglets() {
        ouvrir(PAGE_LISTE, titreListe);

        assertTrue(visible("//*[contains(text(),'Tous les événements')]"), "Onglet « Tous » absent");
        assertTrue(visible("//*[contains(text(),'vénement à venir')]"), "Onglet « à venir » absent");
        assertTrue(visible("//*[contains(text(),'vénement passé')]"), "Onglet « passé » absent");
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(boutonAjouterEvenement))
                .isDisplayed(), "Bouton « Ajouter événement » absent");
    }

    @Test
    @Order(2)
    void kanbanAfficheLesTroisColonnes() {
        ouvrir(PAGE_KANBAN, titreKanban);

        for (String colonne : new String[] {"À faire", "En cours", "Terminé"}) {
            assertTrue(visible("//*[normalize-space(text())='" + colonne + "']"),
                    "Colonne absente : " + colonne);
        }
    }

    @Test
    @Order(3)
    void leBoutonAjouterOuvreLeFormulaire() {
        ouvrir(PAGE_LISTE, titreListe);
        cliquer(boutonAjouterEvenement);

        wait.until(ExpectedConditions.visibilityOfElementLocated(titreAjout));
        assertTrue(driver.getCurrentUrl().contains("ajouterEvent"),
                "Le formulaire d'ajout ne s'est pas ouvert");
        assertTrue(isPresent(nom, 10), "Le formulaire devrait proposer le nom de l'événement");
        assertTrue(isPresent(dateDebut, 5), "Le formulaire devrait proposer la date de début");
        assertTrue(isPresent(heureDebut, 5), "Le formulaire devrait proposer l'heure de début");
        assertTrue(isPresent(By.xpath(
                        "//*[contains(normalize-space(.),'Lieu de l')]/following::*[@role='combobox'][1]"), 5),
                "Le formulaire devrait proposer le lieu de l'événement");
        assertTrue(isPresent(capacite, 5), "Le formulaire devrait proposer la capacité");
        assertTrue(isPresent(description, 5), "Le formulaire devrait proposer une description");
        screenshot("evenements-formulaire-champs");
        dumpPage("Événements > Nouveau événement");
    }

    @Test
    @Order(4)
    void formulaireVideNeSEnregistrePas() {
        ouvrir(PAGE_AJOUT, titreAjout);

        wait.until(ExpectedConditions.elementToBeClickable(ajouter));
        cliquer(ajouter);
        pause(1500);

        assertTrue(driver.getCurrentUrl().contains("ajouterEvent"),
                "Un formulaire vide ne doit pas être enregistré");
        assertTrue(visible("//*[contains(text(),'Entrer la description')]"),
                "Message d'erreur de description absent");
    }

    @Test
    @Order(5)
    void payantAfficheLePrixDeParticipation() {
        ouvrir(PAGE_AJOUT_KANBAN, titreAjout);

        cliquer(payant);
        assertTrue(visible("//*[contains(text(),'Prix participation')]"),
                "Le champ « Prix participation » n'apparaît pas");
    }

    @Test
    @Order(6)
    void creerUnEvenementEnLigne() {
        String suffixe = String.valueOf(System.currentTimeMillis()).substring(6); // 7 chiffres
        String nomEvenement = "EvtAuto" + suffixe;
        String jour = LocalDate.now().plusDays(30).format(DateTimeFormatter.ofPattern("ddMMyyyy"));

        ouvrir(PAGE_AJOUT, titreAjout);
        saisir(nom, nomEvenement);
        choisir("Type d'événement", "Événement artistique ou culturel");
        saisir(dateDebut, jour);
        saisir(heureDebut, "1000");
        choisir("Est-ce En présentiel ou en ligne ?", "En ligne");
        saisir(lienEvenement, "http://www.xyz.fr");
        saisir(capacite, "2");
        saisir(description, "Evenement de test automatique");

        wait.until(ExpectedConditions.elementToBeClickable(ajouter));
        cliquer(ajouter);

        pause(1500);
        List<WebElement> ok = driver.findElements(By.xpath("//button[contains(@class,'swal2-confirm')]"));
        if (!ok.isEmpty()) {
            safeClick(ok.get(0));
        }

        nomCree = nomEvenement;
        System.out.println("CREATION EVENEMENT : " + nomCree);
    }

    @Test
    @Order(7)
    void evenementPresentDansLaListe() {
        Assumptions.assumeTrue(nomCree != null, "Aucun événement créé : vérification ignorée");

        rechercherDansLaListe(nomCree);
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(carte(nomCree)))
                .isDisplayed(), "Événement absent de la liste : " + nomCree);
    }

    // Nettoyage : supprime l'événement de test via le menu des trois points de sa carte
    @Test
    @Order(8)
    void nettoyerLEvenementCree() {
        Assumptions.assumeTrue(nomCree != null, "Aucun événement créé : nettoyage ignoré (par sécurité)");

        rechercherDansLaListe(nomCree);
        cliquer(menuTroisPoints(nomCree));
        cliquer(By.xpath("//*[@role='menuitem'][contains(normalize-space(.),'Supprimer')]"));
        confirmSwal(3);

        rechercherDansLaListe(nomCree);
        assertTrue(wait.until(ExpectedConditions.invisibilityOfElementLocated(carte(nomCree))),
                "L'événement est toujours présent : " + nomCree);
        System.out.println("NETTOYAGE OK : " + nomCree);
    }

    // ---------- Outils ----------

    private void rechercherDansLaListe(String texte) {
        ouvrir(PAGE_LISTE, rechercheListe);
        saisir(rechercheListe, texte);
        pause(1500);
    }

    private By carte(String texte) {
        return By.xpath("//*[contains(text(),'" + texte + "')]");
    }

    // Bouton « trois points » de la carte qui contient le nom
    private By menuTroisPoints(String texte) {
        return By.xpath("(//*[contains(text(),'" + texte + "')]"
                + "/ancestor::div[.//*[local-name()='svg' and @data-testid='MoreVertIcon']])[last()]"
                + "//*[local-name()='svg' and @data-testid='MoreVertIcon']/ancestor::button[1]");
    }

    // Ouvre une liste déroulante par son texte d'invite puis choisit l'option
    private void choisir(String invite, String option) {
        cliquer(By.xpath("(//*[normalize-space(text())=\"" + invite + "\"])[1]"));
        pause(500);
        cliquer(By.xpath("(//*[normalize-space(text())=\"" + option + "\"])[last()]"));
        pause(500);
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
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        safeClick(element);
        element.sendKeys(valeur);
    }

    private void cliquer(By cible) {
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(cible));
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        safeClick(element);
    }
}
