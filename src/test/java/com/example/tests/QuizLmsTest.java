package com.example.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * LMS > Quiz.
 * Vérifie la liste et le formulaire de création sans enregistrer de quiz.
 */
class QuizLmsTest extends BaseTest {

    private static final String PAGE_QUIZ = "/lms/quiz";
    private static final String PAGE_CREATION = "/Quiz/create-quiz";

    private final By titreListe = By.xpath(
            "//*[normalize-space(.)='Mes quiz']");
    private final By boutonAjouter = By.xpath(
            "//button[contains(translate(normalize-space(.),"
                    + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),"
                    + "'ajouter quiz')]");
    private final By titreCreation = By.xpath(
            "//*[normalize-space(.)='Créer un nouveau quiz']");
    private final By ongletInformations = By.xpath(
            "//*[normalize-space(.)='Informations']");
    private final By ongletQuestions = By.xpath(
            "//*[starts-with(normalize-space(.),'Questions')]");
    private final By ongletApercu = By.xpath(
            "//*[normalize-space(.)='Aperçu']");
    private final By champTitre = By.xpath(
            "//input[@placeholder='Entrez le titre du quiz']");
    private final By champDescription = By.xpath(
            "//textarea[@placeholder='Entrez la description du quiz']");
    private final By champCategorie = By.xpath(
            "//*[normalize-space(.)='Catégorie']");
    private final By champNiveau = By.xpath(
            "//*[normalize-space(.)='Niveau']");
    private final By champTag = By.xpath(
            "//input[@placeholder='Ajouter un tag...']");
    private final By boutonAnnuler = By.xpath(
            "//button[normalize-space(.)='Annuler']");

    @Test
    void listeEtFormulaireCreationQuizSontDisponibles() {
        openPage(PAGE_QUIZ);
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreListe));

        assertTrue(isVisible(boutonAjouter, 5), "Bouton « Ajouter Quiz » absent");
        assertTrue(isPresent(By.xpath("//input[contains(translate(@placeholder,"
                + "'ABCDEFGHIJKLMNOPQRSTUVWXYZÉ','abcdefghijklmnopqrstuvwxyzé'),'rechercher un quiz')]"),
                5), "Recherche de quiz absente");

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAjouter)));
        wait.until(ExpectedConditions.urlContains(PAGE_CREATION));
        wait.until(ExpectedConditions.visibilityOfElementLocated(titreCreation));

        assertTrue(isVisible(ongletInformations, 5), "Onglet « Informations » absent");
        assertTrue(isVisible(ongletQuestions, 5), "Onglet « Questions » absent");
        assertTrue(isVisible(ongletApercu, 5), "Onglet « Aperçu » absent");
        assertTrue(isVisible(champTitre, 5), "Champ « Titre du quiz » absent");
        assertTrue(isVisible(champCategorie, 5), "Champ « Catégorie » absent");
        assertTrue(isVisible(champNiveau, 5), "Champ « Niveau » absent");
        assertTrue(isVisible(champDescription, 5), "Champ « Description » absent");
        assertTrue(isVisible(champTag, 5), "Champ d'ajout de tag absent");
        assertTrue(isPresent(By.xpath(
                "//input[@type='number'] | //input[@type='range']"), 5),
                "Champs numériques du quiz (tentatives, durée, score) absents");
        assertTrue(isVisible(boutonAnnuler, 5), "Bouton « Annuler » absent");

        safeClick(wait.until(ExpectedConditions.elementToBeClickable(boutonAnnuler)));
        wait.until(ExpectedConditions.urlContains(PAGE_QUIZ));
        assertTrue(isVisible(titreListe, 5), "Retour à la liste des quiz impossible");
    }
}
