package com.example.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Scénario complet sur les projets : création -> modification -> suppression.
 * Les trois tests s'exécutent dans l'ordre, dans le même navigateur, sur le même projet.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProjetCrudTest extends BaseTest {

    /** Titre du projet de test (court : la liste tronque les longs titres). */
    private static String titre;

    @Test
    void verifierFormulaireProjetSansCreer() {
        openPage("/suiviTache/ListeProjet");
        clickByText("Ajouter projet");
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(normalize-space(text()),'Nouveau projet')]")));

        assertTrue(isPresent(By.xpath(DIALOG
                        + "//input[contains(translate(@placeholder,'ABCDEFGHIJKLMNOPQRSTUVWXYZÉÈ',"
                        + "'abcdefghijklmnopqrstuvwxyzéè'),'titre')]"), 5),
                "Le formulaire devrait proposer le titre du projet");
        assertTrue(driver.findElements(By.xpath(DIALOG + "//input[@role='combobox']")).size() >= 2,
                "Le formulaire devrait proposer les collaborateurs et le chef de projet");
        assertTrue(isPresent(By.xpath(DIALOG + "//textarea"), 5),
                "Le formulaire devrait proposer une description");
        screenshot("projets-formulaire-champs");
        dumpDialog();
        closeDialog();
    }

    @Test
    @Order(1)
    void creerProjet() {
        clickByText("Gestion Administration");
        clickByText("Gestion de projet");
        clickByText("Liste des projets");
        clickByText("Ajouter projet");

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(normalize-space(text()),'Nouveau projet')]")));

        String nouveau = "Sel-" + System.currentTimeMillis();
        WebElement titreInput = dialogTitleInput();
        replaceText(titreInput, nouveau);

        // Collaborateurs et Chef de projet : on recherche l'email de l'utilisateur et on le sélectionne
        selectAutocompleteByEmail("Collaborateurs", cfg("user.email"));
        selectAutocompleteByEmail("Chef de Projet", cfg("user.email"));

        replaceText(dialogDescription(), "Description du projet créé automatiquement avec Selenium.");
        Assertions.assertEquals(nouveau, titreInput.getAttribute("value"));

        submitDialog();
        confirmSwal(2);

        titre = nouveau;
        assertTrue(showProject(titre), "Le projet '" + titre + "' devrait apparaître dans la liste après création");
        System.out.println("CRÉATION OK : " + titre);
    }

    @Test
    @Order(2)
    void modifierProjet() {
        Assumptions.assumeTrue(titre != null, "Création non effectuée : modification ignorée");
        assertTrue(showProject(titre), "Projet introuvable avant modification : " + titre);

        clickRowAction(titre, "EditIcon", 1); // icône crayon

        String modifie = titre + "M";
        replaceText(dialogTitleInput(), modifie);
        replaceText(dialogDescription(), "Description modifiée par Selenium.");
        submitDialog();
        confirmSwal(2);

        titre = modifie;
        assertTrue(showProject(titre), "Le projet modifié '" + titre + "' devrait apparaître dans la liste");
        System.out.println("MODIFICATION OK : " + titre);
    }

    @Test
    @Order(3)
    void supprimerProjet() {
        Assumptions.assumeTrue(titre != null, "Création non effectuée : suppression ignorée");
        assertTrue(showProject(titre), "Projet introuvable avant suppression : " + titre);

        clickRowAction(titre, "DeleteIcon", 2); // icône corbeille
        confirmSwal(3); // confirmation de suppression, puis éventuelle popup de succès

        // Vérification : le projet a disparu de la liste
        openProjectList();
        searchProject(titre);
        boolean absent;
        try {
            absent = new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(10))
                    .until(ExpectedConditions.invisibilityOfElementLocated(textLocator(titre)));
        } catch (org.openqa.selenium.TimeoutException e) {
            absent = false;
        }
        assertTrue(absent, "Le projet '" + titre + "' est toujours présent après suppression");
        assertFalse(isPresent(textLocator(titre), 2));
        System.out.println("SUPPRESSION OK : " + titre);
    }
}