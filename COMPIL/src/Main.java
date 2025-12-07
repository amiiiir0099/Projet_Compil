import java.util.*;
import java.io.*;
import java.nio.file.*;

public class Main {

    // Fichier par défaut à analyser
    private static final String FICHIER_PAR_DEFAUT = "exemple_switch.txt";

    public static void main(String[] args) {
        // Déterminer le fichier à analyser
        String nomFichier;

        if (args.length > 0) {
            // Fichier spécifié en argument
            nomFichier = args[0];
        } else {
            // Utiliser le fichier par défaut
            nomFichier = FICHIER_PAR_DEFAUT;
            System.out.println(
                    "Aucun fichier spécifié. Utilisation du fichier par défaut : " + FICHIER_PAR_DEFAUT + "\n");
        }

        // Analyser le fichier
        analyserFichier(nomFichier);
    }

    // Mode : Analyse d'un fichier
    private static void analyserFichier(String nomFichier) {

        System.out.println("\nLecture du fichier : " + nomFichier + "\n");

        try {
            // Lire le contenu du fichier
            String code = new String(Files.readAllBytes(Paths.get(nomFichier)));

            // Analyser le code
            analyserCode(code);

        } catch (IOException e) {
            System.err.println(" Erreur : Impossible de lire le fichier '" + nomFichier + "'");

        }
    }

    // Analyse le code (lexical + syntaxique)
    private static void analyserCode(String code) {

        System.out.println("  PHASE 1 : ANALYSE LEXICALE");

        // Analyse lexicale
        List<Token> tokens = AnalyseurLexical.analyser(code);
        List<Token> erreursLexicales = AnalyseurLexical.getErreurs(tokens);

        // Affichage des résultats lexicaux
        afficherResultatsLexicaux(tokens, erreursLexicales);

        // Si pas d'erreurs lexicales, lancer l'analyse syntaxique
        if (erreursLexicales.isEmpty()) {
            System.out.println("  PHASE 2 : ANALYSE SYNTAXIQUE");

            // Analyse syntaxique
            AnalyseurSyntaxique analyseurSyntaxique = new AnalyseurSyntaxique(tokens);
            boolean syntaxeValide = analyseurSyntaxique.analyserProgramme();

            // Affichage des erreurs syntaxiques
            if (analyseurSyntaxique.aDesErreurs()) {
                analyseurSyntaxique.afficherErreurs();
            }

            if (syntaxeValide) {
                System.out.println("PROGRAMME VALIDE (LEXICAL + SYNTAXIQUE)");
            } else {
                System.out.println("PROGRAMME INVALIDE (ERREURS SYNTAXIQUES)");
            }

        } else {

            System.out.println("ANALYSE SYNTAXIQUE ANNULÉE (ERREURS LEXICALES)");

        }
    }

    // Affiche les tokens et les erreurs lexicales de manière formatée
    private static void afficherResultatsLexicaux(List<Token> tokens, List<Token> erreurs) {
        System.out.println("\n  Liste des lexèmes (" + tokens.size() + " tokens détectés)");

        // Affichage des tokens
        for (Token token : tokens) {
            System.out.println(token);
        }

        // Affichage des erreurs lexicales

        if (!erreurs.isEmpty()) {
            System.out.println("  ERREURS LEXICALES DÉTECTÉES (" + erreurs.size() + " erreur(s))");

            for (Token erreur : erreurs) {
                System.out.println("Erreur : " + erreur.toStringAvecLigne());
            }
        } else {
            System.out.println("AUCUNE ERREUR LEXICALE");

        }
    }
}
