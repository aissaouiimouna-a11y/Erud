package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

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

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CreationInstructeurPermanentTest extends BaseTest {

    private static final String PAGE_AJOUT =
            "/administration/instructor/add-instructor/Permanent";
    private static final String PAGE_LISTE = "/administration/instructor";

    // Email de l'instructeur créé au test 1, réutilisé par les tests 2 et 3
    private static String emailCree;

    // Étape 1 : Information personnelle
    private final By nom = By.xpath("//input[@placeholder='Nom']");
    private final By prenom = By.xpath("//input[@placeholder='Prénom']");
    private final By email = By.xpath("//input[@placeholder='Email']");
    private final By cin = By.xpath("//input[@placeholder='Cin']");
    private final By telephone = By.xpath("(//input[@type='tel'])[1]");
    private final By genreFemme = By.xpath("//*[normalize-space(text())='Femme']");
    private final By suivant = By.xpath(
            "//button[contains(translate(normalize-space(.),'SUIVANT','suivant'),'suivant')]");

    // Étape 2 : Information Général
    private final By seancesMax = By.xpath(
            "//input[@placeholder='Nombre de séances maximum par semaine']");
    private final By seanceMardi = By.xpath(
            "/html/body/div/div[2]/div/div[3]/div/div/form/div/div/div/div[1]/table/tbody/tr[2]/td[3]/div/div/div/div");
    private final By seanceMercredi = By.xpath(
            "/html/body/div/div[2]/div/div[3]/div/div/form/div/div/div/div[1]/table/tbody/tr[3]/td[3]/div/div/div/div/input");
    private final By ajouter = By.xpath(
            "//button[translate(normalize-space(.),'AJOUTER','ajouter')='ajouter']");
    private final By messageSucces = By.xpath("//*[contains(text(),'Instructeur ajouté')]");

    // Liste
    private final By recherche = By.xpath(
            "//input[contains(@placeholder,'Rechercher par nom ou email')]");

    @Test
    @Order(1)
    void creerUnInstructeurPermanent() {
        String suffixe = String.valueOf(System.currentTimeMillis()).substring(6); // 7 chiffres
        String emailUnique = "instr.perm." + suffixe + "@example.com";

        ouvrir(PAGE_AJOUT, nom);

        // Étape 1 : Information personnelle
        saisir(nom, "TestAuto");
        saisir(prenom, "InstructeurPermanent");
        cliquer(genreFemme);
        saisir(email, emailUnique);
        saisir(cin, "1" + suffixe);
        // Sans clear() : on conserve l'indicatif +216
        wait.until(ExpectedConditions.visibilityOfElementLocated(telephone))
                .sendKeys("2" + suffixe);
        wait.until(ExpectedConditions.elementToBeClickable(suivant));
        cliquer(suivant);

        // Étape 2 : Information Général
        saisir(seancesMax, "10");
        choisirSeance("Mardi", "Après-midi");
        choisirSeance("Mercredi", "Le matin");
        wait.until(ExpectedConditions.elementToBeClickable(ajouter));
        cliquer(ajouter);

        // Confirmation
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(messageSucces))
                .isDisplayed(), "Message « Instructeur ajouté » absent");
        cliquer(By.xpath("//button[contains(@class,'swal2-confirm')]"));

        emailCree = emailUnique;
        System.out.println("CREATION INSTRUCTEUR PERMANENT OK : " + emailCree);
    }

    @Test
    @Order(2)
    void instructeurPresentDansLaListe() {
        Assumptions.assumeTrue(emailCree != null,
                "Aucun instructeur créé : vérification ignorée");

        rechercher(emailCree);
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(carte(emailCree)))
                .isDisplayed(), "Instructeur absent de la liste : " + emailCree);
    }

    // Nettoyage : supprime le compte de test créé au test 1
    @Test
    @Order(3)
    void nettoyerLInstructeurCree() {
        Assumptions.assumeTrue(emailCree != null,
                "Aucun instructeur créé : nettoyage ignoré (par sécurité)");

        rechercher(emailCree);
        cliquer(menuTroisPoints(emailCree));
        cliquer(By.xpath("//*[@role='menuitem'][contains(normalize-space(.),'Supprimer')]"));
        confirmSwal(3);

        rechercher(emailCree);
        assertTrue(wait.until(ExpectedConditions.invisibilityOfElementLocated(carte(emailCree))),
                "L'instructeur est toujours présent : " + emailCree);
        System.out.println("NETTOYAGE OK : " + emailCree);
    }

    // Ouvre une page et affiche l'URL et le titre atteints si l'élément attendu manque
    private void ouvrir(String url, By attendu) {
        openPage(url);
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(attendu));
        } catch (TimeoutException e) {
            System.out.println("DIAGNOSTIC URL=" + driver.getCurrentUrl()
                    + " | TITRE=" + driver.getTitle());
            throw e;
        }
    }

    // Choisit « Le matin » ou « Après-midi » dans la liste du jour donné
    private void choisirSeance(String jour, String seance) {
        By controle = "Mardi".equals(jour) ? seanceMardi
                : "Mercredi".equals(jour) ? seanceMercredi
                : null;
        if (controle == null) {
            throw new IllegalArgumentException("Jour non pris en charge pour les séances : " + jour);
        }
        cliquer(controle);
        cliquer(By.xpath("//*[normalize-space(.)='" + seance + "']"));
    }

    private void rechercher(String texte) {
        ouvrir(PAGE_LISTE, recherche);
        saisir(recherche, texte);
        pause(1500);
    }

    private By carte(String texte) {
        return By.xpath("//*[contains(text(),'" + texte + "')]");
    }

    // Bouton « trois points » de la carte qui contient l'email
    private By menuTroisPoints(String texte) {
        String carte = "//div[contains(@class,'MuiCard-root')][.//*[contains(.,"
                + xpathLiteral(texte) + ")]]";
        return By.xpath(carte + "//span[normalize-space(.)='more_vert']");
    }

    private void saisir(By champ, String valeur) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(champ));
        element.clear();
        element.sendKeys(valeur);
    }

    private void cliquer(By cible) {
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(cible));
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        safeClick(element);
    }
}