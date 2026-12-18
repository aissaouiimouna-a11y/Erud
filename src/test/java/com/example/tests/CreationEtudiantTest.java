package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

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

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CreationEtudiantTest extends BaseTest {

    private static final String PAGE_AJOUT = "/administration/students/add-student";
    private static final String PAGE_LISTE = "/administration/students";

    // Email de l'étudiant créé au test 2, réutilisé par les tests 3 et 4
    private static String emailCree;

    private final By nom = By.xpath("//input[@placeholder='Nom']");
    private final By prenom = By.xpath("//input[@placeholder='Prénom']");
    private final By email = By.xpath("//input[@placeholder='Email']");
    private final By telephone = By.xpath("(//input[@type='tel'])[1]");
    private final By genreFemme = By.xpath("//*[normalize-space(text())='Femme']");
    private final By sansResponsable = By.xpath(
            "//*[normalize-space(text())='Sans responsable']");
    private final By ajouter = By.xpath(
            "//button[translate(normalize-space(.),'AJOUTER','ajouter')='ajouter']");
    private final By messageSucces = By.xpath("//*[contains(text(),'ajouté')]");
    private final By recherche = By.xpath(
            "//input[contains(@placeholder,'Rechercher par nom ou email')]");

    @Test
    @Order(1)
    void champsObligatoiresSignales() {
        ouvrir(PAGE_AJOUT, nom);

        // On quitte chaque champ vide pour déclencher la validation
        quitter(nom);
        quitter(prenom);

        assertTrue(messageVisible("Nom est obligatoire."), "Message absent pour Nom");
        assertTrue(messageVisible("Prénom est obligatoire."), "Message absent pour Prénom");
    }

    @Test
    @Order(2)
    void creerUnEtudiantSansResponsable() {
        String suffixe = String.valueOf(System.currentTimeMillis()).substring(6); // 7 chiffres
        String emailUnique = "etudiant." + suffixe + "@example.com";

        ouvrir(PAGE_AJOUT, nom);
        cliquer(sansResponsable); // option déjà cochée par défaut
        saisir(nom, "TestAuto");
        saisir(prenom, "Etudiant");
        cliquer(genreFemme);
        saisir(email, emailUnique);
        // Sans clear() : on conserve l'indicatif +216
        wait.until(ExpectedConditions.visibilityOfElementLocated(telephone))
                .sendKeys("2" + suffixe);

        wait.until(ExpectedConditions.elementToBeClickable(ajouter));
        cliquer(ajouter);

        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(messageSucces))
                .isDisplayed(), "Message de succès absent");
        cliquer(By.xpath("//button[contains(@class,'swal2-confirm')]"));

        emailCree = emailUnique;
        System.out.println("CREATION ETUDIANT OK : " + emailCree);
    }

    @Test
    @Order(3)
    void etudiantPresentDansLaListe() {
        Assumptions.assumeTrue(emailCree != null,
                "Aucun étudiant créé : vérification ignorée");

        rechercher(emailCree);
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(carte(emailCree)))
                .isDisplayed(), "Étudiant absent de la liste : " + emailCree);
    }

    // Nettoyage : supprime le compte de test créé au test 2
    @Test
    @Order(4)
    void nettoyerLEtudiantCree() {
        Assumptions.assumeTrue(emailCree != null,
                "Aucun étudiant créé : nettoyage ignoré (par sécurité)");

        rechercher(emailCree);
        cliquer(menuTroisPoints(emailCree));
        cliquer(By.xpath("//*[@role='menuitem'][contains(normalize-space(.),'Supprimer')]"));
        confirmSwal(3);

        rechercher(emailCree);
        assertTrue(wait.until(ExpectedConditions.invisibilityOfElementLocated(carte(emailCree))),
                "L'étudiant est toujours présent : " + emailCree);
        System.out.println("NETTOYAGE OK : " + emailCree);
    }

    // Ouvre une page et signale l'URL atteinte si l'élément attendu est absent
    private void ouvrir(String chemin, By attendu) {
        openPage(chemin);
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(attendu));
        } catch (TimeoutException e) {
            System.out.println("DIAGNOSTIC URL=" + driver.getCurrentUrl()
                    + " | TITRE=" + driver.getTitle());
            throw e;
        }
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

    private boolean messageVisible(String texte) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='" + texte + "']"))).isDisplayed();
    }

    private void quitter(By champ) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(champ));
        element.click();
        element.sendKeys(Keys.TAB);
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