package excel.model.interpreter;

import excel.model.SpreadsheetCellModel;
import excel.model.exception.DivZeroException;
import excel.model.exception.SyntaxException;
import excel.model.exception.ValueException;

import java.util.ArrayList;
import java.util.EmptyStackException;
import java.util.List;
import java.util.Stack;

import static excel.tools.ExcelConverter.excelToRowCol;
import static excel.tools.ExcelConverter.rowColToExcel;

/**
 * Le Parser transforme une formule écrite par l'utilisateur (ex: =A1 + 3 * 2)
 * en un arbre d'expression qui peut ensuite être évalué via `.interpret()`.
 *
 * Étapes principales :
 *
 * 1. tokenize("3 + 4 * 2")
 *    → ["3", "+", "4", "*", "2"]
 *
 * 2. infixToPostfix(...)
 *    → ["3", "4", "2", "*", "+"]
 *
 * 3. parse(...) → crée un arbre d'expression :
 *    c-à-d :
 *    AddExpression(
 *       new NumberExpression(3.0),
 *       new MultiplyExpression(
 *           new NumberExpression(4.0),
 *           new NumberExpression(2.0)
 *       )
 *    )
 *
 *    Pour se représenter visuellement l'expression :
 *           +
 *          / \
 *         3   *
 *            / \
 *           4   2
 *
 * 4. interpret() → traverse cet arbre et retourne le résultat final (ex: 11.0)
 */
public class Parser {
    // evaluate reçoit une liste de tokens
    public static Value evaluate(List<String> infixExpression, SpreadsheetCellModel currentCell) throws ValueException, DivZeroException, SyntaxException {
        String postfixExpression = infixToPostfix(infixExpression);
        Expression expression = parse(postfixExpression, currentCell);
        return expression.interpret();
    }

    // transforme infix  --> ["3", "+", "(", "4", "-", "2", ")", "*", "5"]
    // en postfix        --> "3 4 2 - 5 * +"
    // 3
    //  postfix        → ["3"]
    //  operatorStack  → []
    // +
    //  postfix        → ["3"]
    //  operatorStack  → ["+"]
    // (
    //  postfix        → ["3"]
    //  operatorStack  → ["+", "("]
    // 4
    //  postfix        → ["3", "4"]
    //  operatorStack  → ["+", "("]
    // -
    //  postfix        → ["3", "4"]
    //  operatorStack  → ["+", "(", "-"]
    // 2
    //  postfix        → ["3", "4", "2"]
    //  operatorStack  → ["+", "(", "-"]
    // )
    //  → on dépile jusqu'à "("
    //  postfix        → ["3", "4", "2", "-"]
    //  operatorStack  → ["+"]
    // *
    //  * > + → on empile sans dépiler
    //  postfix        → ["3", "4", "2", "-"]
    //  operatorStack  → ["+", "*"]
    // 5
    //  postfix        → ["3", "4", "2", "-", "5"]
    //  operatorStack  → ["+", "*"]
    // fin
    //  postfix        → ["3", "4", "2", "-", "5", "*", "+"]
    //  operatorStack  → []
    private static String infixToPostfix(List<String> infix) throws SyntaxException {
        Stack<String> operatorStack = new Stack<>();
        List<String> postfix = new ArrayList<>();

        for (String token : infix) {
            if (token == null) {
                throw new SyntaxException("Erreur : un token est null dans l'expression.");
            }

            if (isOperator(token)) {
                while (!operatorStack.empty() // tant que l'operatorStack n'est pas vide
                        && !operatorStack.peek().equals("(") // tant que l'opérateur au sommet de la pile n'est pas une parenthèse ouvrante
                        && hasLowerOrEqualPrecedence(token, operatorStack.peek())) // tant que l'opérateur au sommet de la pile a une priorité plus haute ou égale à celle du token courant
                {
                    postfix.add(operatorStack.pop());
                }
                operatorStack.push(token);

            } else if (token.equals("(")) {
                operatorStack.push(token);

            } else if (token.equals(")")) {
                // Aller jusque le "("
                while (!operatorStack.isEmpty() && !operatorStack.peek().equals("(")) {
                    postfix.add(operatorStack.pop());
                }
                operatorStack.pop(); // enlever '('

            } else {
                postfix.add(token);
            }
        }

        while (!operatorStack.empty()) {
            postfix.add(operatorStack.pop());
        }

        return String.join(" ", postfix);
    }

    private static boolean isOperator(String operator){
        return List.of("+", "-", "*", "/", ">", ">=", "<", "<=", "=", "!=", "NOT", "AND", "OR", "^").contains(operator);
    }

    private static boolean hasLowerOrEqualPrecedence(String op1, String op2){ // precedence signifie en français priorité (dans le sens de priorité d'un opérateur)
        return precedence(op1) <= precedence(op2);
    }

    private static int precedence(String operator){
        return switch (operator) {
            case "OR" -> 1;
            case "AND" -> 2;
            case "NOT" -> 3;
            case ">", ">=", "<", "<=", "=", "!=" -> 4;
            case "+", "-" -> 5;
            case "*", "/" -> 6;
            case "^" -> 7;
            default -> 10;
        };
    }

    // parse reçoit l'expression postfixée (ex : "3 4 2 - 5 * +")
    // et renvoie "un arbre d'expression"
    // c-à-d :
    // AddExpression(
    //    new NumberExpression(3.0),
    //    new MultiplyExpression(
    //        new SubtractExpression(
    //            new NumberExpression(4.0),
    //            new NumberExpression(2.0)
    //        ),
    //        new NumberExpression(5.0)
    //    )
    // )
    // pour se représenter visuellement l'expression :
    //        +
    //       / \
    //      3   *
    //         / \
    //        -   5
    //       / \
    //      4   2
    // équivalent à l'expression infixée : ["3", "+", "(", "4", "-", "2", ")", "*", "5"]
    // Ce résultat peut ensuite être évalué avec .interpret() → qui retourne une valeur égale à 13.0
    // Principe général :
    //   • On parcourt chaque token (élément) de gauche à droite
    //   • Si c'est une valeur (ex : 3, 4, true), on l'empile dans la stack
    //   • Si c'est un opérateur (ex : +, *, AND), on dépile les 2 dernières valeurs de la stack
    //     on construit une opération avec, puis on réempile le résultat
    // tokens = ["3", "4", "2", "-", "5", "*", "+"]
    // 3         → stack = [3]
    // 4         → stack = [3, 4]
    // 2         → stack = [3, 4, 2]
    // -         → stack = [3, (4 - 2)]
    // 5         → stack = [3, (4 - 2), 5]
    // *         → stack = [3, ((4 - 2) * 5)]
    // +         → stack = [3 + ((4 - 2) * 5)]

    private static Expression parse(String expression, SpreadsheetCellModel currentCell) throws ValueException, DivZeroException, SyntaxException {
        Stack<Expression> stack = new Stack<>();
        String[] tokens = expression.split(" "); // on découpe expression en séparant chaque élément là où il y a un espace et on stocke ces éléments dans un tableau de strings

        try {
            for (String token : tokens) {
                switch (token) {
                    case "+" :
                        stack.push(new AddExpression(stack.pop(), stack.pop()));
                        break;

                    case "-":
                        Expression rightSub = stack.pop();
                        Expression leftSub = stack.pop();
                        stack.push(new SubtractExpression(leftSub, rightSub));
                        break;

                    case "*":
                        stack.push(new MultiplyExpression(stack.pop(), stack.pop()));
                        break;

                    case "/":
                        Expression rightDiv = stack.pop();
                        Expression leftDiv = stack.pop();
                        stack.push(new DivideExpression(leftDiv, rightDiv));
                        break;

                    case ">":
                        Expression rightCompBigger = stack.pop();
                        Expression leftCompBigger = stack.pop();
                        stack.push(new BiggerThanExpression(leftCompBigger, rightCompBigger));
                        break;

                    case ">=" :
                        Expression rightCompBiggerOrEqual = stack.pop();
                        Expression leftCompBiggerOrEqual = stack.pop();
                        stack.push(new BiggerThanOrEqualExpression(leftCompBiggerOrEqual, rightCompBiggerOrEqual));
                        break;

                    case "<":
                        Expression rightCompSmaller = stack.pop();
                        Expression leftCompSmaller = stack.pop();
                        stack.push(new SmallerThanExpression(leftCompSmaller, rightCompSmaller));
                        break;

                    case "<=" :
                        Expression rightCompSmallerOrEqual = stack.pop();
                        Expression leftCompSmallerOrEqual = stack.pop();
                        stack.push(new SmallerThanOrEqualExpression(leftCompSmallerOrEqual, rightCompSmallerOrEqual));
                        break;

                    case "^" :
                        if (currentCell != null) currentCell.incrLocalExponentCounter();
                        stack.push(new ExposantExpression(stack.pop(), stack.pop()));
                        break;

                    case "=":
                        stack.push(new EqualsExpression(stack.pop(), stack.pop()));
                        break;

                    case "!=":
                        stack.push(new NotEqualsExpression(stack.pop(), stack.pop()));
                        break;

                    case "AND":
                        stack.push(new AndExpression(stack.pop(), stack.pop()));
                        break;

                    case "OR":
                        stack.push(new OrExpression(stack.pop(), stack.pop()));
                        break;

                    case "NOT":
                        Expression expr = stack.pop();
                        if (expr.interpret().isBoolean()) {
                            boolean value = expr.interpret().getBooleanValue();
                            stack.push(new BooleanExpression(!value));
                        }
                        break;

                    case "SUM":
                        if (currentCell != null) currentCell.incrLocalSumCounter();
                        break;


                    default:
                        if (isDouble(token)) {
                            token = token.replace(',', '.');
                            stack.push(new NumberExpression(Double.parseDouble(token))); // parseDouble convertit une string en double
                        } else if (isBoolean(token)) {
                            stack.push(new BooleanExpression(Boolean.parseBoolean(token))); // parseBoolean convertit une string en boolean
                        } else { // si c'est un string
                            stack.push(new StringExpression(token));
                        }
                        break;

                }
            }

        }catch (EmptyStackException e){
            throw new SyntaxException("Miss of value");
        }

        if (stack.size() != 1) {  // on s'attend à UN résultat
            throw new SyntaxException("Miss of value");
        }
        return stack.pop();
    }

    private static boolean isDouble(String str) {
        try {
            str = str.replace(',', '.');
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static boolean isBoolean(String str) {
        try {
            str = str.toUpperCase();
            return str.equals("TRUE") || str.equals("FALSE");
        } catch (NumberFormatException e) {
            return false;
        }
    }


    // analyse l'expression "=A1 + (2 * B2) AND TRUE"
    // et la découpe en morceaux (tokens) ["A1", "+", "(", "2", "*", "B2", ")", "AND", "TRUE"]
    public static List<String> tokenize(String expression, int nbLines, int nbColumns) throws SyntaxException {
        List<String> tokens = new ArrayList<>();
        StringBuilder currentToken = new StringBuilder(); // en Java les strings sont immuables. Un StringBuilder est comme une chaîne de caractères modifiable

        for (int i = 0; i < expression.length(); ++i) {
            int consumedExtraChars = 0; // compteur des caractères supplémentaires lus après le caractère initial (ex: pour compléter un nombre comme "3.14")
            if (expression.charAt(i) == ' ') continue; // Permet d'ignorer les espaces. Le mot-clé continue interrompt l'itération actuelle de la boucle et passe directement à la suivante

            char currentChar = expression.charAt(i);

            //Détection des nombres
            if (Character.isDigit(currentChar)) {
                currentToken.append(currentChar);
                for (int j = i + 1; j < expression.length(); j++) {
                    currentChar = expression.charAt(j);
                    if (Character.isDigit(currentChar) || currentChar == ',' || currentChar == '.') {
                        currentToken.append((currentChar == ',') ? "." : currentChar);
                        consumedExtraChars++;
                    } else {
                        break; // pour sortir de la boucle
                    }
                }
                i += consumedExtraChars;
                tokens.add(currentToken.toString());
                currentToken.setLength(0); // permet de vider complètement le contenu du StringBuilder

            // Détection des opérateurs simples (+ - * / > < ( ) =)
            } else if (isSimpleOp(currentChar)) { // si c'est un opérateur simple (+ - * / > < ( ) =)
                currentToken.append(currentChar);
                // ce bloc permet de traiter <= et >=
                if ((currentChar == '<' || currentChar == '>') && i + 1 < expression.length() && expression.charAt(i + 1) == '=') {
                    currentToken.append("=");
                    i++;
                }
                tokens.add(currentToken.toString());
                currentToken.setLength(0);

            // Quand le caractère courant est une lettre, on peut être :
                //	soit dans une référence de cellule (comme B4)
                //	soit dans un mot-clé logique (comme TRUE, NOT,...)
            } else if (Character.isLetter(currentChar)) {
                currentToken.append(currentChar);
                boolean hasDigit = false;

                for (int j = i + 1; j < expression.length(); j++) {
                    currentChar = expression.charAt(j);

                    if (Character.isLetter(currentChar) && !hasDigit) {
                        currentToken.append(currentChar);
                        consumedExtraChars++;
                    } else if (Character.isDigit(currentChar)) {
                        currentToken.append(currentChar);
                        hasDigit = true;
                        consumedExtraChars++;
                    } else {
                        break;
                    }
                }

                String token = currentToken.toString().toUpperCase();

                // Liste des mots-clés autorisés
                List<String> keywords = List.of("AND", "OR", "NOT", "TRUE", "FALSE", "SUM");

                // Si le token vaut "SUM"
                if (token.equals("SUM")) {
                    // À ce stade :
                    //  currentToken contient déjà "SUM"
                    //  i est sur 'S' dans l'expression
                    //  consumedExtraChars vaut le nombre de lettres qu'on vient de lire (2 pour "U","M")

                    // Prochain caractère doit être '('
                    if (i + consumedExtraChars + 1 >= expression.length()
                            || expression.charAt(i + consumedExtraChars + 1) != '(') {
                        throw new SyntaxException("SUM doit être suivi de '('");
                    }

                    i = i + consumedExtraChars + 2; // on saute SUM + '('

                    // Récupérer tout ce qu'il y a jusqu'à la parenthèse fermante ')'
                    StringBuilder rangeContent = new StringBuilder();
                    while (i < expression.length() && expression.charAt(i) != ')') {
                        rangeContent.append(expression.charAt(i));
                        i++;
                    }

                    // Maintenant i devrait pointer sur ')' ou être hors limite
                    if (i >= expression.length()) {
                        throw new SyntaxException("Parenthèse fermante manquante pour SUM");
                    }

                    // On extrait le morceau "A1:B3"
                    String[] parts = rangeContent.toString().split(":");
                    if (parts.length != 2) {
                        throw new SyntaxException("La syntaxe SUM doit être : SUM(ref1:ref2)");
                    }
                    String ref1 = parts[0].trim(); // ex: "A1"
                    String ref2 = parts[1].trim(); // ex: "B3"

                    // On transforme le Range en A1 B3 en ( A1 + A2 + ... + B3 )
                    List<String> expanded = expandSumRange(ref1, ref2, nbLines, nbColumns);

                    tokens.add("SUM");                    // ← marqueur pour le compteur

                    tokens.addAll(expanded); // On ajoute ces tokens "développés" dans la liste
                    currentToken.setLength(0); // On vide currentToken (on a traité SUM)
                    continue; // Le mot-clé continue; en Java est utilisé dans une boucle (for, while, do...while) pour sauter immédiatement à l'itération suivante, sans exécuter le reste du corps de la boucle
                }



                // Vérifier si le token est un mot-clé valide ou une référence
                if (!keywords.contains(token) // si le token n'est pas un mot-clé
                        && !Character.isDigit(token.charAt(token.length() - 1)) // si le token ne se termine pas par un chiffre
                ) {
                    throw new SyntaxException("Erreur : '" + token + "' n'est ni une référence de cellule ni un opérateur valide.");
                }

                i += consumedExtraChars;
                tokens.add(token);
                currentToken.setLength(0);

            // Détection des chaînes de caractères entourées de guillemets
            // le currentToken recevra le contenu de la chaîne sans les guillemets
            } else if (expression.charAt(i) == '"') {
                for (int j = i + 1; j < expression.length(); j++) {
                    currentChar = expression.charAt(j);
                    consumedExtraChars++;
                    if (currentChar != '"') {
                        currentToken.append(currentChar);
                    } else {
                        break;
                    }
                }
                i += consumedExtraChars;
                tokens.add(currentToken.toString());
                currentToken.setLength(0);

            // Ce bloc détecte certains mots-clés ou opérateurs qui ne rentrent pas dans les catégories précédentes
            // AND OR NOT TRUE FALSE !=
            } else {
                consumedExtraChars = switch (currentChar) {
                    case 'A' -> (i + 2 < expression.length() && expression.startsWith("AND", i)) ? 2 : 0;
                    case 'O' -> (i + 1 < expression.length() && expression.startsWith("OR", i)) ? 1 : 0;
                    case 'N' -> (i + 2 < expression.length() && expression.startsWith("NOT", i)) ? 2 : 0;
                    case 'T' -> (i + 3 < expression.length() && expression.startsWith("TRUE", i)) ? 3 : 0;
                    case 'F' -> (i + 4 < expression.length() && expression.startsWith("FALSE", i)) ? 4 : 0;
                    case '!' -> (i + 1 < expression.length() && expression.charAt(i + 1) == '=') ? 1 : 0;
                    default -> throw new SyntaxException("Symbole non valide: " + currentChar);
                };

                if (consumedExtraChars > 0) { // Vérifie si un mot-clé a été reconnu (ex: AND, OR, !=,...)
                    tokens.add(expression.substring(i, i + consumedExtraChars + 1)); // on ajoute le mot-clé à la liste des tokens
                    i += consumedExtraChars;
                } else {
                    throw new SyntaxException("Symbole non valide: " + currentChar);
                }
            }
        }

        if (tokens.isEmpty()) {
            throw new SyntaxException("Pas de symbol trouvé");
        }
        return tokens;
    }

    private static boolean isSimpleOp(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/' || c == '>' || c == '<' || c ==  '(' || c ==  ')' || c ==  '=' || c == '^';
    }

    public static List<String> expandSumRange(String ref1, String ref2, int nbRows, int nbColumns) throws SyntaxException {
        // vérifier si ref1 et ref2 sont des refs valides
        if (isValidRef(ref1, nbRows, nbColumns) || isValidRef(ref2, nbRows, nbColumns)) {
            throw new SyntaxException("Les références de SUM ne sont pas valides");
        }

        // Convertir ref1, ref2 en (row1, col1), (row2, col2)
        ref1 = ref1.toUpperCase();
        int[] rc1 = excelToRowCol(ref1); // ex : "A1" -> [0, 0]
        int row1 = rc1[0];
        int col1 = rc1[1];

        ref2 = ref2.toUpperCase();
        int[] rc2 = excelToRowCol(ref2); // ex : "B3" -> [2, 1]
        int row2 = rc2[0];
        int col2 = rc2[1];

        // Vérifier que ref1 <= ref2 (ni la ligne ni la colonne ne doivent être supérieures)
        if (row1 > row2 || col1 > col2) {
            throw new SyntaxException("SUM: <REF1> doit être <= <REF2>");
        }

        List<String> tokens = new ArrayList<>();
        tokens.add("("); // On englobe toute la somme avec des parenthèses afin de garantir la bonne priorité des opérations

        boolean first = true; // pour savoir si on est sur la première cellule de la somme // utile pour ne pas mettre de + avant la première cellule (on ne fait pas +A1, on commence directement par A1)
        for (int r = row1; r <= row2; r++) { // on boucle sur les lignes de la plage
            for (int c = col1; c <= col2; c++) { // pour chaque ligne, on boucle sur les colonnes de la plage
                String ref = rowColToExcel(r, c); // ex : [2, 1] -> "B3"

                if (first) { // si première ligne
                    tokens.add(ref); // on ajoute ref sans mettre de + devant
                    first = false;
                } else {
                    tokens.add("+");
                    tokens.add(ref);
                }
            }
        }

        // si une seule cellule, on ajoute + 0 --> permet d'éviter le cas ou sum(a1:a1) renvoi abc si a1 contient abc
        if (row1 == row2 && col1 == col2) {
            tokens.add("+");
            tokens.add("0");
        }

        tokens.add(")");
        return tokens;
    }

    private static boolean isValidRef(String ref, int nbRows, int nbColumns) {
        // vérifier la syntaxe
        if (!ref.matches("[A-Z]+[0-9]+")) return false;

        // vérifier si une référence comme A1, B3,... pointe bien vers une cellule existante
        ref = ref.toUpperCase();
        int[] indexRef = excelToRowCol(ref); // convertit la ref en un tableau d'entiers (coordonnées de la cellule)
        int row = indexRef[0];
        int column = indexRef[1];
        return row < 0 || column < 0 || row >= nbRows || column >= nbColumns;
    }



}
