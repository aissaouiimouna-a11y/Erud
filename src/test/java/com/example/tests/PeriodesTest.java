package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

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
 * Gestion scolaire > Année scolaire > Périodes.
 * La période de test est créée en 2040 pour ne chevaucher aucune période existante,
 * puis supprimée en fin de classe. En cas d'échec du nettoyage, supprimer à la main
 * la période dont le nom commence par « PerAuto ».
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PeriodesTest extends BaseTest {

    private static final String BASE_URL = "https://staging.erudaxis.com";
    private static final String PAGE_LISTE = "/plan/parametres/period";

    // Nom de la période créée au test 4, réutilisé par les tests 5 et 6
    private static String nomCree;

    private final By titreListe = By.xpath("//*[contains(text(),'Liste des périodes')]");
    private final By titreModal = By.xpath("//*[normalize-space(text())='Ajouter Période']");
    private final By boutonAjouterPeriode = By.xpath(
            "//button[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ',"
                    + "'abcdefghijklmnopqrstuvwxyzé'),'ajouter période')]");
    private final By recherche = By.xpath("//input[@placeholder='Rechercher...']");
    private final By nomPeriode = By.xpath("//input[@placeholder='Nom de période']");
    private final By dateDebut = By.xpath(
            "(//*[starts-with(normalize-space(text()),'Date de début')])[last()]/following::input[1]");
    private final By dateFin = By.xpath(
            "(//*[starts-with(normalize-space(text()),'Date de fin')])[last()]/following::input[1]");
    private final By ajouterDansModal = By.xpath(
            "//button[translate(normalize-space(.),'AJOUTER','ajouter')='ajouter']");

    @Test
    @Order(1)
    void listeAfficheLeTableau() {
        ouvrir(PAGE_LISTE, titreListe);

        for (String entete : new String[] {"Nom de période", "Date de début", "Date de fin",
                "Nombre des classes", "Action"}) {
            assertTrue(visible("//*[translate(normalize-space(text()),'ABCDEFGHIJKLMNOPQRSTUVWXYZ',"
                    + "'abcdefghijklmnopqrstuvwxyz')='" + entete.toLowerCase() + "']"),
                    "Colonne absente : " + entete);
        }
    }

    @Test
    @Order(2)
    void leBoutonAjouterOuvreLaFenetre() {
        ouvrir(PAGE_LISTE, titreListe);
        cliquer(boutonAjouterPeriode);

        assertTrue(visible("//*[normalize-space(text())='Ajouter Période']"),
                "La fenêtre « Ajouter Période » ne s'ouvre pas");
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(nomPeriode)).isDisplayed(),
                "Champ « Nom de période » absent");
        cliquer(By.xpath("//button[normalize-space(.)='ANNULER' or normalize-space(.)='Annuler']"));
    }

    @Test
    @Order(3)
    void formulaireVideNeSEnregistrePas() {
        ouvrir(PAGE_LISTE, titreListe);
        cliquer(boutonAjouterPeriode);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreModal));

        cliquer(ajouterDansModal);
        pause(1000);

        assertTrue(visible("//*[normalize-space(text())='Ajouter Période']"),
                "La fenêtre ne doit pas se fermer avec un formulaire vide");
        cliquer(By.xpath("//button[normalize-space(.)='ANNULER' or normalize-space(.)='Annuler']"));
    }

    @Test
    @Order(4)
    void creerUnePeriode() {
        String suffixe = String.valueOf(System.currentTimeMillis()).substring(6); // 7 chiffres
        String nom = "PerAuto" + suffixe;

        ouvrir(PAGE_LISTE, titreListe);
        cliquer(boutonAjouterPeriode);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreModal));

        saisir(nomPeriode, nom);
        saisirDate(dateDebut, "2040-09-01", "01092040");
        saisirDate(dateFin, "2041-06-30", "30062041");
        cliquer(ajouterDansModal);

        By popupSucces = By.cssSelector(".swal2-popup");
        if (isVisible(popupSucces, 5)) {
            WebElement popup = driver.findElement(popupSucces);
            String message = popup.getText();
            System.out.println("POPUP PÉRIODE : " + message.replace("\n", " | "));
            assertTrue(message.toLowerCase().contains("ajout")
                            || message.toLowerCase().contains("succès")
                            || message.toLowerCase().contains("success"),
                    "La période n'a pas été confirmée : " + message);
            confirmSwal(1);
        } else if (isPresent(titreModal, 2)) {
            screenshot("periode-formulaire-apres-ajout");
            dumpDialog();
            fail("Le formulaire « Ajouter Période » est toujours ouvert après soumission");
        }

        rechercher(nom);
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(ligne(nom)))
                .isDisplayed(), "La période créée est absente de la liste : " + nom);
        nomCree = nom;
        System.out.println("CREATION PERIODE OK : " + nomCree);
    }

    @Test
    @Order(5)
    void periodePresenteDansLaListe() {
        Assumptions.assumeTrue(nomCree != null, "Aucune période créée : vérification ignorée");

        rechercher(nomCree);
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(ligne(nomCree)))
                .isDisplayed(), "Période absente de la liste : " + nomCree);
    }

    // Nettoyage : supprime la période de test (icône corbeille de sa ligne)
    @Test
    @Order(6)
    void nettoyerLaPeriodeCreee() {
        Assumptions.assumeTrue(nomCree != null, "Aucune période créée : nettoyage ignoré (par sécurité)");

        rechercher(nomCree);
        cliquerCorbeille(nomCree);
        confirmerSuppressionPeriode();

        driver.navigate().refresh();
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreListe));
        rechercher(nomCree);
        boolean periodeSupprimee = isAbsent(ligne(nomCree), 15);
        if (!periodeSupprimee) {
            screenshot("periode-toujours-presente-apres-suppression");
            dumpPage("Période encore visible après confirmation de suppression");
            afficherNotificationsSuppression();
        }
        assertTrue(periodeSupprimee,
                "La période est toujours présente : " + nomCree);
        System.out.println("NETTOYAGE OK : " + nomCree);
    }

    // ---------- Outils ----------

    private void rechercher(String texte) {
        ouvrir(PAGE_LISTE, recherche);
        WebElement champRecherche = wait.until(
                ExpectedConditions.elementToBeClickable(recherche));
        replaceText(champRecherche, texte);
        champRecherche.sendKeys(org.openqa.selenium.Keys.ENTER);
        pause(800);
    }

    private By ligne(String texte) {
        return By.xpath("//tr[contains(.,"
                + xpathLiteral(texte) + ")]");
    }

    private void cliquerCorbeille(String texte) {
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(ligne(texte)));
        By delete = By.xpath(".//span[@id='delete-enterprise' and @aria-label='Supprimer']");
        WebElement cible = row.findElement(delete);
        System.out.println("CIBLE SUPPRESSION PÉRIODE : " + cible.getAttribute("outerHTML"));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", cible);
        safeClick(cible);
    }

    private void confirmerSuppressionPeriode() {
        By popup = By.cssSelector(".swal2-popup");
        By boutonConfirmer = By.xpath("//button[contains(@class,'swal2-confirm')]");
        if (!isVisible(popup, 5)) {
            boolean ligneRetiree = isAbsent(ligne(nomCree), 5);
            afficherNotificationsSuppression();
            assertTrue(ligneRetiree,
                    "Aucune confirmation de suppression ne s'est affichée et la période est toujours présente");
            pause(1500);
            return;
        }

        String message = driver.findElement(popup).getText();
        System.out.println("POPUP SUPPRESSION PÉRIODE : " + message.replace("\n", " | "));
        if (message.toLowerCase().contains("sûr")
                || message.toLowerCase().contains("irreversible")
                || message.toLowerCase().contains("irréversible")) {
            String messageConfirmation = message;
            safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonConfirmer)));
            message = wait.until(driver -> {
                for (WebElement candidate : driver.findElements(popup)) {
                    if (candidate.isDisplayed()) {
                        String texte = candidate.getText();
                        if (!texte.equals(messageConfirmation)) {
                            return texte;
                        }
                    }
                }
                return null;
            });
            System.out.println("RÉSULTAT SUPPRESSION PÉRIODE : " + message.replace("\n", " | "));
        }

        String resultatNormalise = message.toLowerCase();
        assertTrue(resultatNormalise.contains("supprim")
                        || resultatNormalise.contains("succès")
                        || resultatNormalise.contains("success"),
                "La suppression de la période n'a pas été confirmée : " + message);

        By boutonOk = By.xpath(
                "//button[contains(@class,'swal2-confirm') and normalize-space(.)='OK']");
        if (isVisible(boutonOk, 3)) {
            safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonOk)));
        }
        wait.until(ExpectedConditions.invisibilityOfElementLocated(popup));
    }

    private void afficherNotificationsSuppression() {
        for (WebElement notification : driver.findElements(
                By.cssSelector("[role='alert'], [role='status'], .MuiSnackbar-root, .MuiAlert-root"))) {
            if (notification.isDisplayed()) {
                String texte = notification.getText().trim();
                if (!texte.isEmpty()) {
                    System.out.println("NOTIFICATION SUPPRESSION PÉRIODE : "
                            + texte.replace("\n", " | "));
                }
            }
        }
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

    private void saisirDate(By champ, String valeurIso, String valeurTexte) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(champ));
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        if ("date".equalsIgnoreCase(element.getAttribute("type"))) {
            setDateInput(element, valeurIso);
        } else {
            safeClick(element);
            element.clear();
            element.sendKeys(valeurTexte);
        }
        System.out.println("Date période renseignée : type=" + element.getAttribute("type")
                + ", valeur=" + element.getAttribute("value"));
    }

    private void cliquer(By cible) {
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(cible));
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        safeClick(element);
    }
}
