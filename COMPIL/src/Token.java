public class Token {
    private String lexeme; // Le texte du token
    private TypesToken type; // Le type du token
    private int ligne; // Numéro de ligne où apparaît le token

    // Constructeur
    public Token(String lexeme, TypesToken type, int ligne) {
        this.lexeme = lexeme;
        this.type = type;
        this.ligne = ligne;
    }

    // Getters
    public String getLexeme() {
        return lexeme;
    }

    public TypesToken getType() {
        return type;
    }

    public int getLigne() {
        return ligne;
    }

    // Méthode pour vérifier si c'est une erreur
    public boolean estErreur() {
        return type == TypesToken.ERREUR;
    }

    // Représentation textuelle du token
    @Override
    public String toString() {
        return lexeme + "   ->   " + type;
    }

    // Représentation détaillée avec numéro de ligne
    public String toStringAvecLigne() {
        return lexeme + "   ->   " + type + "   (ligne " + ligne + ")";
    }
}
