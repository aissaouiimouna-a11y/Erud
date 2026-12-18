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
class CreationInstructeurVacataireTest extends BaseTest {

    private static final String PAGE_AJOUT =
            "/administration/instructor/add-instructor/Vacataire";
    private static final String PAGE_LISTE = "/administration/instructor";

    private static String emailCree;

    private final By nom = By.xpath("//input[@placeholder='Nom']");
    private final By prenom = By.xpath("//input[@placeholder='Prénom']");
    private final By email = By.xpath("//input[@placeholder='Email']");
    private final By cin = By.xpath("//input[@placeholder='Cin']");
    private final By telephone = By.xpath("(//input[@type='tel'])[1]");
    private final By genreFemme = By.xpath("//*[normalize-space(text())='Femme']");
    private final By suivant = By.xpath(
            "//button[contains(translate(normalize-space(.),'SUIVANT','suivant'),'suivant')]");

    private final By seancesMax = By.xpath(
            "//input[@placeholder='Nombre de séances maximum par semaine']");
    private final By seanceMardi = By.xpath(
            "/html/body/div/div[2]/div/div[3]/div/div/form/div/div/div/div[1]/table/tbody/tr[2]/td[3]/div/div/div/div");
    private final By seanceMercredi = By.xpath(
            "/html/body/div/div[2]/div/div[3]/div/div/form/div/div/div/div[1]/table/tbody/tr[3]/td[3]/div/div/div/div/input");
    private final By ajouter = By.xpath(
            "//button[translate(normalize-space(.),'AJOUTER','ajouter')='ajouter']");
    private final By messageSucces = By.xpath("//*[contains(text(),'Instructeur ajouté')]");

    private final By recherche = By.xpath(
            "//input[contains(@placeholder,'Rechercher par nom ou email')]");

    @Test
    @Order(1)
    void creerUnInstructeurVacataire() {
        String suffixe = String.valueOf(System.currentTimeMillis()).substring(6);
        String emailUnique = "instr.vac." + suffixe + "@example.com";

        ouvrir(PAGE_AJOUT, nom);

        saisir(nom, "TestAuto");
        saisir(prenom, "InstructeurVacataire");
        cliquer(genreFemme);
        saisir(email, emailUnique);
        saisir(cin, "1" + suffixe);
        wait.until(ExpectedConditions.visibilityOfElementLocated(telephone))
                .sendKeys("2" + suffixe);
        wait.until(ExpectedConditions.elementToBeClickable(suivant));
        cliquer(suivant);

        saisir(seancesMax, "10");
        choisirSeance("Mardi", "Après-midi");
        choisirSeance("Mercredi", "Le matin");
        wait.until(ExpectedConditions.elementToBeClickable(ajouter));
        cliquer(ajouter);

        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(messageSucces))
                .isDisplayed(), "Message « Instructeur ajouté » absent");
        cliquer(By.xpath("//button[contains(@class,'swal2-confirm')]"));

        emailCree = emailUnique;
        System.out.println("CREATION INSTRUCTEUR VACATAIRE OK : " + emailCree);
    }

    @Test
    @Order(2)
    void instructeurVacatairePresentDansLaListe() {
        Assumptions.assumeTrue(emailCree != null,
                "Aucun instructeur vacataire créé : vérification ignorée");

        rechercher(emailCree);
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(carte(emailCree)))
                .isDisplayed(), "Instructeur vacataire absent de la liste : " + emailCree);
    }

    @Test
    @Order(3)
    void nettoyerLInstructeurVacataireCree() {
        Assumptions.assumeTrue(emailCree != null,
                "Aucun instructeur vacataire créé : nettoyage ignoré (par sécurité)");

        rechercher(emailCree);
        cliquer(menuTroisPoints(emailCree));
        cliquer(By.xpath("//*[@role='menuitem'][contains(normalize-space(.),'Supprimer')]"));
        confirmSwal(3);

        rechercher(emailCree);
        assertTrue(wait.until(ExpectedConditions.invisibilityOfElementLocated(carte(emailCree))),
                "L'instructeur vacataire est toujours présent : " + emailCree);
        System.out.println("NETTOYAGE INSTRUCTEUR VACATAIRE OK : " + emailCree);
    }

    private void ouvrir(String path, By attendu) {
        openPage(path);
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(attendu));
        } catch (TimeoutException e) {
            System.out.println("DIAGNOSTIC URL=" + driver.getCurrentUrl()
                    + " | TITRE=" + driver.getTitle());
            throw e;
        }
    }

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
