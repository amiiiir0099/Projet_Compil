import java.util.*;

public class AnalyseurSyntaxique {

    private List<Token> tokens;
    private int position;
    private Token tokenCourant;
    private List<String> erreurs;

    public AnalyseurSyntaxique(List<Token> tokens) {
        this.tokens = tokens;
        this.position = 0;
        this.erreurs = new ArrayList<>();
        if (!tokens.isEmpty()) {
            this.tokenCourant = tokens.get(0);
        }
    }

    // Avance au token suivant
    private void avancer() {
        position++;
        if (position < tokens.size()) {
            tokenCourant = tokens.get(position);
        } else {
            tokenCourant = null;
        }
    }

    // Vérifie si le token courant correspond au type attendu
    private boolean verifier(TypesToken type) {
        return tokenCourant != null && tokenCourant.getType() == type;
    }

    // Vérifie si le token courant correspond au lexème attendu
    private boolean verifierLexeme(String lexeme) {
        return tokenCourant != null && tokenCourant.getLexeme().equals(lexeme);
    }

    // Consomme un token du type attendu
    private boolean consommer(TypesToken type, String messageErreur) {
        if (verifier(type)) {
            avancer();
            return true;
        } else {
            ajouterErreur(messageErreur);
            return false;
        }
    }

    // Consomme un token avec un lexème spécifique
    private boolean consommerLexeme(String lexeme, String messageErreur) {
        if (verifierLexeme(lexeme)) {
            avancer();
            return true;
        } else {
            ajouterErreur(messageErreur);
            return false;
        }
    }

    // Ajoute une erreur syntaxique
    private void ajouterErreur(String message) {
        if (tokenCourant != null) {
            erreurs.add("Erreur syntaxique ligne " + tokenCourant.getLigne() + " : " + message +
                    " (token trouvé: '" + tokenCourant.getLexeme() + "')");
        } else {
            erreurs.add("Erreur syntaxique : " + message + " (fin de fichier inattendue)");
        }
    }

    // Retourne les erreurs détectées
    public List<String> getErreurs() {
        return erreurs;
    }

    // Vérifie s'il y a des erreurs
    public boolean aDesErreurs() {
        return !erreurs.isEmpty();
    }

    // ==================== GRAMMAIRE SWITCH-CASE ====================

    /*
     * Grammaire pour l'instruction switch-case en Java :
     * 
     * Programme ::= Declaration* Instruction*
     * Declaration ::= Type IDENTIFICATEUR '=' Expression ';'
     * Instruction ::= InstructionSwitch | Autre
     * InstructionSwitch::= 'switch' '(' Expression ')' '{' CaseList '}'
     * CaseList ::= Case+ DefaultCase?
     * Case ::= 'case' Valeur ':' Instructions 'break' ';'
     * DefaultCase ::= 'default' ':' Instructions 'break' ';'
     * Instructions ::= Instruction*
     * Expression ::= IDENTIFICATEUR | NOMBRE | STRING
     * Type ::= 'int' | 'String' | 'char' | ...
     * Valeur ::= NOMBRE | STRING | CHAR
     */

    // Programme ::= Declaration* InstructionSwitch
    public boolean analyserProgramme() {

        // Analyser les déclarations (optionnel)
        while (tokenCourant != null && estTypeVariable()) {
            if (!analyserDeclaration()) {
                // Tentative de récupération d'erreur
                while (tokenCourant != null && !verifierLexeme(";")) {
                    avancer();
                }
                if (tokenCourant != null)
                    avancer(); // Consommer ';'
            }
        }
        // Analyser l'instruction switch
        boolean resultat = analyserInstructionSwitch();

        if (resultat && !aDesErreurs()) {
            System.out.println("✓ Analyse syntaxique réussie !");
        } else {
            System.out.println("✗ Analyse syntaxique échouée.");
        }

        return resultat && !aDesErreurs();
    }

    // Vérifie si c'est un type de variable
    private boolean estTypeVariable() {
        if (tokenCourant == null)
            return false;
        String lexeme = tokenCourant.getLexeme();
        return lexeme.equals("int") || lexeme.equals("String") ||
                lexeme.equals("char") || lexeme.equals("double") ||
                lexeme.equals("float") || lexeme.equals("boolean") ||
                lexeme.equals("long") || lexeme.equals("short") ||
                lexeme.equals("byte");
    }

    // Declaration ::= Type IDENTIFICATEUR '=' Expression ';'
    private boolean analyserDeclaration() {
        // Type
        if (!verifier(TypesToken.MOT_CLE)) {
            ajouterErreur("Type attendu");
            return false;
        }
        avancer();
        // IDENTIFICATEUR
        if (!consommer(TypesToken.IDENTIFICATEUR, "Identificateur attendu après le type")) {
            return false;
        }
        // '='
        if (!consommerLexeme("=", "Opérateur '=' attendu")) {
            return false;
        }
        // Expression (simplifié : NOMBRE, STRING, ou IDENTIFICATEUR)
        if (!analyserExpression()) {
            return false;
        }
        // ';'
        if (!consommerLexeme(";", "Point-virgule ';' attendu à la fin de la déclaration")) {
            return false;
        }

        return true;
    }

    // Expression ::= IDENTIFICATEUR | NOMBRE | STRING | CHAR
    private boolean analyserExpression() {
        if (verifier(TypesToken.IDENTIFICATEUR) ||
                verifier(TypesToken.NOMBRE) ||
                verifier(TypesToken.STRING) ||
                verifier(TypesToken.CHAR)) {
            avancer();
            return true;
        }
        ajouterErreur("Expression attendue (identificateur, nombre, string ou char)");
        return false;
    }

    // InstructionSwitch ::= 'switch' '(' Expression ')' '{' CaseList '}'
    private boolean analyserInstructionSwitch() {
        // 'switch'
        if (!consommerLexeme("switch", "Mot-clé 'switch' attendu")) {
            return false;
        }
        // '('
        if (!consommerLexeme("(", "Parenthèse ouvrante '(' attendue après 'switch'")) {
            return false;
        }
        // Expression
        if (!analyserExpression()) {
            return false;
        }
        // ')'
        if (!consommerLexeme(")", "Parenthèse fermante ')' attendue")) {
            return false;
        }
        // '{'
        if (!consommerLexeme("{", "Accolade ouvrante '{' attendue")) {
            return false;
        }
        // CaseList
        if (!analyserCaseList()) {
            return false;
        }
        // '}'
        if (!consommerLexeme("}", "Accolade fermante '}' attendue à la fin du switch")) {
            return false;
        }

        return true;
    }

    // CaseList ::= Case+ DefaultCase?
    private boolean analyserCaseList() {
        boolean auMoinsUnCase = false;
        // Analyser tous les 'case'
        while (tokenCourant != null && verifierLexeme("case")) {
            if (!analyserCase()) {
                return false;
            }
            auMoinsUnCase = true;
        }

        if (!auMoinsUnCase) {
            ajouterErreur("Au moins un 'case' attendu dans le switch");
            return false;
        }
        // Analyser 'default' (optionnel)
        if (tokenCourant != null && verifierLexeme("default")) {
            if (!analyserDefaultCase()) {
                return false;
            }
        }

        return true;
    }

    // Case ::= 'case' Valeur ':' Instructions 'break' ';'
    private boolean analyserCase() {
        // 'case'
        if (!consommerLexeme("case", "Mot-clé 'case' attendu")) {
            return false;
        }
        // Valeur (NOMBRE, STRING, ou CHAR)
        if (!analyserValeur()) {
            return false;
        }
        // ':'
        if (!consommerLexeme(":", "Deux-points ':' attendu après la valeur du case")) {
            return false;
        }
        // Instructions (au moins une)
        if (!analyserInstructions()) {
            return false;
        }
        // 'break'
        if (!consommerLexeme("break", "Mot-clé 'break' attendu à la fin du case")) {
            return false;
        }
        // ';'
        if (!consommerLexeme(";", "Point-virgule ';' attendu après 'break'")) {
            return false;
        }

        return true;
    }

    // DefaultCase ::= 'default' ':' Instructions 'break' ';'
    private boolean analyserDefaultCase() {
        // 'default'
        if (!consommerLexeme("default", "Mot-clé 'default' attendu")) {
            return false;
        }
        // ':'
        if (!consommerLexeme(":", "Deux-points ':' attendu après 'default'")) {
            return false;
        }
        // Instructions
        if (!analyserInstructions()) {
            return false;
        }
        // 'break'
        if (!consommerLexeme("break", "Mot-clé 'break' attendu à la fin du default")) {
            return false;
        }
        // ';'
        if (!consommerLexeme(";", "Point-virgule ';' attendu après 'break'")) {
            return false;
        }

        return true;
    }

    // Valeur ::= NOMBRE | STRING | CHAR
    private boolean analyserValeur() {
        if (verifier(TypesToken.NOMBRE) ||
                verifier(TypesToken.STRING) ||
                verifier(TypesToken.CHAR)) {
            avancer();
            return true;
        }
        ajouterErreur("Valeur attendue (nombre, string ou char)");
        return false;
    }

    // Instructions ::= Instruction+
    private boolean analyserInstructions() {
        // Au moins une instruction avant 'break'
        boolean auMoinsUne = false;
        while (tokenCourant != null && !verifierLexeme("break") && !verifierLexeme("case") && !verifierLexeme("default")
                && !verifierLexeme("}")) {
            if (!analyserInstruction()) {
                // Tentative de récupération
                while (tokenCourant != null && !verifierLexeme(";")) {
                    avancer();
                }
                if (tokenCourant != null)
                    avancer(); // Consommer ';'
            }
            auMoinsUne = true;
        }
        if (!auMoinsUne) {
            ajouterErreur("Au moins une instruction attendue avant 'break'");
            return false;
        }
        return true;
    }

    // Instruction ::= AppelMethode | AutreInstruction
    private boolean analyserInstruction() {
        // Simplifié : on accepte IDENTIFICATEUR . IDENTIFICATEUR ( ... ) ;
        // Exemple : System.out.println("Hello");
        if (verifier(TypesToken.IDENTIFICATEUR)) {
            avancer();
            // Vérifier s'il y a un point (appel de méthode)
            if (verifierLexeme(".")) {
                avancer();
                if (!consommer(TypesToken.IDENTIFICATEUR, "Identificateur attendu après '.'")) {
                    return false;
                }
                // Vérifier s'il y a encore un point
                if (verifierLexeme(".")) {
                    avancer();
                    if (!consommer(TypesToken.IDENTIFICATEUR, "Identificateur attendu après '.'")) {
                        return false;
                    }
                }
                // '('
                if (!consommerLexeme("(", "Parenthèse ouvrante '(' attendue")) {
                    return false;
                }
                // Arguments (optionnel)
                if (!verifierLexeme(")")) {
                    analyserExpression();
                }
                // ')'
                if (!consommerLexeme(")", "Parenthèse fermante ')' attendue")) {
                    return false;
                }
            }
            // ';'
            if (!consommerLexeme(";", "Point-virgule ';' attendu à la fin de l'instruction")) {
                return false;
            }

            return true;
        }
        return false;
    }

    // Affiche les erreurs syntaxiques
    public void afficherErreurs() {
        if (!erreurs.isEmpty()) {
            System.out.println("\n" + "=".repeat(60));
            System.out.println("  ERREURS SYNTAXIQUES DÉTECTÉES (" + erreurs.size() + " erreur(s))");
            System.out.println("=".repeat(60));
            for (String erreur : erreurs) {
                System.out.println(erreur);
            }
        }
    }
}
