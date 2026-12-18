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
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CreationCollaborateurTest extends BaseTest {

    private static final String PAGE_LISTE = "/administration/collaborator";
    private static final String PAGE_AJOUT = "/administration/collaborator/ajouter-utilisateur";
    private static final String NOM_TEST = "TestAuto";
    private static final String PRENOM_TEST = "Collaborateur";
    private static final String NOM_MODIFIE = "TestAutoModifie";

    // Email du collaborateur créé au test 2, réutilisé par les tests suivants.
    private static String emailCree;

    private final By nom = By.xpath("//input[@placeholder='Nom']");
    private final By prenom = By.xpath("//input[@placeholder='Prénom']");
    private final By email = By.xpath("//input[@placeholder='Email']");
    private final By cin = By.xpath("//input[@placeholder='Cin']");
    private final By telephone = By.xpath("(//input[@type='tel'])[1]");
    private final By genreFemme = By.xpath("//*[normalize-space(text())='Femme']");
    private final By suivant = By.xpath(
            "//button[contains(translate(normalize-space(.),'SUIVANT','suivant'),'suivant')]");

    private final By ajouter = By.xpath(
            "//button[translate(normalize-space(.),'AJOUTER','ajouter')='ajouter']");
    private final By messageSansDroits = By.xpath(
            "//*[contains(text(),'le compte sera créé sans droits')]");
    private final By messageSucces = By.xpath("//*[contains(text(),'Utilisateur ajouté')]");
    private final By boutonOk = By.xpath("//button[contains(@class,'swal2-confirm')]");

    @Test
    @Order(1)
    void champsObligatoiresSignales() {
        openPage(PAGE_AJOUT);
        // On quitte chaque champ vide pour déclencher la validation
        quitter(nom);
        quitter(prenom);

        assertTrue(messageVisible("Nom est obligatoire."), "Message absent pour Nom");
        assertTrue(messageVisible("Prénom est obligatoire."), "Message absent pour Prénom");
    }

    @Test
    @Order(2)
    void creerUnCollaborateur() {
        String suffixe = String.valueOf(System.currentTimeMillis()).substring(6); // 7 chiffres

        String emailUnique = "collab." + suffixe + "@example.com";

        openPage(PAGE_AJOUT);
        saisir(nom, NOM_TEST);
        saisir(prenom, PRENOM_TEST);
        cliquer(genreFemme);
        saisir(email, emailUnique);
        saisir(cin, "1" + suffixe);
        // Sans clear() : on conserve l'indicatif +216
        wait.until(ExpectedConditions.visibilityOfElementLocated(telephone))
                .sendKeys("2" + suffixe);
        wait.until(ExpectedConditions.elementToBeClickable(suivant));
        cliquer(suivant);

        // Étape 2 : Rôles (compte créé sans droits)
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(messageSansDroits))
                .isDisplayed(), "L'étape Rôles n'est pas affichée");
        wait.until(ExpectedConditions.elementToBeClickable(ajouter));
        cliquer(ajouter);

        // Confirmation
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(messageSucces))
                .isDisplayed(), "Message de succès absent");
        wait.until(ExpectedConditions.elementToBeClickable(boutonOk)).click();
        emailCree = emailUnique;
        System.out.println("CREATION COLLABORATEUR OK : " + emailCree);
    }

    @Test
    @Order(3)
    void collaborateurPresentDansLaListe() {
        Assumptions.assumeTrue(emailCree != null,
                "Aucun collaborateur créé : vérification ignorée");

        ouvrirFicheCollaborateur();
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(carte(emailCree)))
                .isDisplayed(), "Collaborateur absent de la liste : " + emailCree);
    }

    @Test
    @Order(4)
    void modifierLeNomDuCollaborateurCree() {
        Assumptions.assumeTrue(emailCree != null,
                "Aucun collaborateur créé : modification ignorée");

        ouvrirFicheCollaborateur();
        ouvrirMenuCollaborateur();
        cliquer(By.xpath("//*[@role='menuitem'][contains(normalize-space(.),'Modifier')]"));

        WebElement champNom = wait.until(ExpectedConditions.elementToBeClickable(nom));
        replaceText(champNom, NOM_MODIFIE);
        By enregistrer = By.xpath("//button[contains(translate(normalize-space(.),"
                + "'MODIFIER','modifier'),'modifier')]");
        cliquer(enregistrer);
        confirmSwal(2);

        ouvrirFicheCollaborateur();
        assertTrue(isPresent(textLocatorIgnoreCase(NOM_MODIFIE + " " + PRENOM_TEST), 10),
                "Le nom du collaborateur devrait être '" + NOM_MODIFIE + "'");
        System.out.println("MODIFICATION COLLABORATEUR OK : " + NOM_MODIFIE + " " + PRENOM_TEST);
    }

    @Test
    @Order(5)
    void supprimerLeCollaborateurCree() {
        Assumptions.assumeTrue(emailCree != null,
                "Aucun collaborateur créé : suppression ignorée (par sécurité)");

        ouvrirFicheCollaborateur();
        ouvrirMenuCollaborateur();
        cliquer(By.xpath("//*[@role='menuitem'][contains(normalize-space(.),'Supprimer')]"));
        confirmSwal(3);

        openPage(PAGE_LISTE);
        searchByPlaceholder("nom ou email", emailCree);
        assertTrue(wait.until(ExpectedConditions.invisibilityOfElementLocated(carte(emailCree))),
                "Le collaborateur est toujours présent : " + emailCree);
        System.out.println("SUPPRESSION COLLABORATEUR OK : " + emailCree);
    }

    private void ouvrirFicheCollaborateur() {
        openPage(PAGE_LISTE);
        searchByPlaceholder("nom ou email", emailCree);
        assertTrue(isPresent(textLocator(emailCree), 10),
                "Collaborateur introuvable dans la liste : " + emailCree);
    }

    private void ouvrirMenuCollaborateur() {
        String carte = "//div[contains(@class,'MuiCard-root')][.//*[contains(.,"
                + xpathLiteral(emailCree) + ")]]";
        By menu = By.xpath(carte + "//span[normalize-space(.)='more_vert']");
        safeClick(wait.until(ExpectedConditions.elementToBeClickable(menu)));
    }

    private By carte(String texte) {
        return By.xpath("//*[contains(text(),'" + texte + "')]");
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

    private boolean messageVisible(String texte) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space(text())='" + texte + "']"))).isDisplayed();
    }
}