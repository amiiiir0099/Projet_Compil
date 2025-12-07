import java.util.*;

public class AnalyseurLexical {

    private static final String[] JAVA_KEYWORDS = {
            "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char",
            "class", "const", "continue", "default", "do", "double", "else", "enum",
            "extends", "final", "finally", "float", "for", "goto", "if", "implements",
            "import", "instanceof", "int", "interface", "long", "native", "new", "package",
            "private", "protected", "public", "return", "short", "static", "strictfp",
            "super", "switch", "synchronized", "this", "throw", "throws", "transient",
            "try", "void", "volatile", "while", "true", "false", "null"
    };

    private static final String[] MOTS_PERSO = { "AGGOUN", "AMIR" };

    private static final String[] OPERATORS = {
            "==", "!=", "<=", ">=", "&&", "||", "++", "--", "+=", "-=", "*=", "/=",
            "=", "<", ">", "!", "+", "-", "*", "/", "%", "&", "|", "^", "~", "?", ":"
    };

    private static final String[] PUNCTUATION = { "{", "}", "(", ")", ";", ",", "[", "]", ".", "@" };

    // Vérifie si un mot est dans une liste (sensible à la casse)
    private static boolean contientExact(String mot, String[] liste) {
        for (String x : liste) {
            if (x.equals(mot))
                return true;
        }
        return false;
    }

    // Vérifie si un mot est dans une liste (insensible à la casse)
    private static boolean contientIgnoreCasse(String mot, String[] liste) {
        for (String x : liste) {
            if (x.equalsIgnoreCase(mot))
                return true;
        }
        return false;
    }

    // Détermine le type d'un lexème
    private static TypesToken determinerType(String lexeme) {
        if (contientExact(lexeme, JAVA_KEYWORDS))
            return TypesToken.MOT_CLE;
        if (contientIgnoreCasse(lexeme, MOTS_PERSO))
            return TypesToken.MOT_CLE_PERSO;
        if (contientExact(lexeme, OPERATORS))
            return TypesToken.OPERATEUR;
        if (contientExact(lexeme, PUNCTUATION))
            return TypesToken.PUNCTUATION;
        if (lexeme.matches("[0-9]+"))
            return TypesToken.NOMBRE;
        if (lexeme.matches("[a-zA-Z][a-zA-Z0-9]*"))
            return TypesToken.IDENTIFICATEUR;
        return TypesToken.ERREUR;
    }

    // Méthode principale d'analyse
    public static List<Token> analyser(String code) {
        List<Token> tokens = new ArrayList<>();
        code += "#"; // Marqueur de fin

        int i = 0;
        int ligne = 1;

        while (true) {
            char c = code.charAt(i);

            // Fin du code
            if (c == '#')
                break;

            // Gestion des sauts de ligne
            if (c == '\n') {
                ligne++;
                i++;
                continue;
            }
            // Ignorer les espaces
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }
            // Commentaire sur une ligne //
            if (c == '/' && code.charAt(i + 1) != '#' && code.charAt(i + 1) == '/') {
                i += 2;
                while (code.charAt(i) != '\n' && code.charAt(i) != '#')
                    i++;
                continue;
            }
            // Commentaire multi-lignes /* */
            if (c == '/' && code.charAt(i + 1) == '*') {
                i += 2;
                while (!(code.charAt(i) == '*' && code.charAt(i + 1) == '/') && code.charAt(i) != '#') {
                    if (code.charAt(i) == '\n')
                        ligne++;
                    i++;
                }
                i += 2;
                continue;
            }
            // Ponctuation simple
            String s = "" + c;
            if (contientExact(s, PUNCTUATION)) {
                tokens.add(new Token(s, TypesToken.PUNCTUATION, ligne));
                i++;
                continue;
            }
            // Opérateurs de 2 caractères
            String two = "" + c + code.charAt(i + 1);
            if (contientExact(two, OPERATORS)) {
                tokens.add(new Token(two, TypesToken.OPERATEUR, ligne));
                i += 2;
                continue;
            }
            // Opérateurs de 1 caractère
            if (contientExact(s, OPERATORS)) {
                tokens.add(new Token(s, TypesToken.OPERATEUR, ligne));
                i++;
                continue;
            }
            // Chaînes de caractères "..."
            if (c == '"') {
                int start = i;
                i++;
                while (code.charAt(i) != '"' && code.charAt(i) != '#') {
                    if (code.charAt(i) == '\\')
                        i++; // Échappement
                    if (code.charAt(i) == '\n')
                        ligne++;
                    i++;
                }
                if (code.charAt(i) == '"')
                    i++;
                String full = code.substring(start, i);
                String inner = full.substring(1, full.length() - 1);

                TypesToken type = contientIgnoreCasse(inner, MOTS_PERSO)
                        ? TypesToken.MOT_CLE_PERSO
                        : TypesToken.STRING;

                tokens.add(new Token(full, type, ligne));
                continue;
            }
            // Caractères '...'
            if (c == '\'') {
                int start = i;
                i++;
                while (code.charAt(i) != '\'' && code.charAt(i) != '#') {
                    if (code.charAt(i) == '\\')
                        i++; // Échappement
                    i++;
                }
                if (code.charAt(i) == '\'')
                    i++;
                String full = code.substring(start, i);
                tokens.add(new Token(full, TypesToken.CHAR, ligne));
                continue;
            }
            // Identificateurs et mots-clés
            if (Character.isLetter(c) || c == '_') {
                int start = i;
                i++;
                while ((Character.isLetterOrDigit(code.charAt(i)) ||
                        code.charAt(i) == '_')) {
                    i++;
                }
                String word = code.substring(start, i);
                tokens.add(new Token(word, determinerType(word), ligne));
                continue;
            }
            // Nombres
            if (Character.isDigit(c)) {
                int start = i;
                i++;
                boolean erreur = false;
                boolean underscoreVu = false;

                if (code.charAt(i) == '_') {
                    erreur = true;
                    underscoreVu = true;
                    i++;
                }
                while (code.charAt(i) != '#') {
                    char x = code.charAt(i);
                    if (Character.isDigit(x)) {
                        underscoreVu = false;
                        i++;
                        continue;
                    }
                    if (x == '_') {
                        if (underscoreVu)
                            erreur = true;
                        underscoreVu = true;
                        i++;
                        continue;
                    }
                    if (Character.isLetter(x)) {
                        erreur = true;
                        i++;
                        continue;
                    }
                    break;
                }
                String lex = code.substring(start, i);
                TypesToken type = (erreur || underscoreVu) ? TypesToken.ERREUR : TypesToken.NOMBRE;
                tokens.add(new Token(lex, type, ligne));
                continue;
            }
            // Caractère non reconnu
            tokens.add(new Token("" + c, TypesToken.ERREUR, ligne));
            i++;
        }
        return tokens;
    }

    // Récupère uniquement les tokens d'erreur
    public static List<Token> getErreurs(List<Token> tokens) {
        List<Token> erreurs = new ArrayList<>();
        for (Token token : tokens) {
            if (token.estErreur()) {
                erreurs.add(token);
            }
        }
        return erreurs;
    }
}
