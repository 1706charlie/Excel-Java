//import excel.exeption.DivZeroException;
//import excel.exeption.SyntaxException;
//import excel.exeption.ValueException;
//import excel.model.Interpreter.Parser;
//import excel.model.Interpreter.Value;
//import org.testng.annotations.Test;
//import static org.testng.Assert.*;
//
//public class ParserTest {
//
//    // Test d'une expression arithmétique avec parenthèses imbriquées
//    @Test
//    public void testEvaluateComplexArithmetic() {
//        Value result = null;
//        try {
//            result = Parser.evaluate(Parser.tokenize("((3 + 5) * 2) - 4"));
//            assertEquals(result.getDoubleValue(), 12.0, "L'évaluation de '((3 + 5) * 2) - 4' devrait donner 12");
//
//            result = Parser.evaluate(Parser.tokenize("(10 / 2) + (4 * 3)"));
//            assertEquals(result.getDoubleValue(), 17.0, "L'évaluation de '(10 / 2) + (4 * 3)' devrait donner 17");
//
//            result = Parser.evaluate(Parser.tokenize("3 + (5 * (2 + 3))"));
//            assertEquals(result.getDoubleValue(), 28.0, "L'évaluation de '3 + (5 * (2 + 3))' devrait donner 28");
//
//            result = Parser.evaluate(Parser.tokenize("((6 + 2) * 3) / 4"));
//            assertEquals(result.getDoubleValue(), 6.0, "L'évaluation de '((6 + 2) * 3) / 4' devrait donner 6");
//
//        } catch (SyntaxException | ValueException | DivZeroException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    // Test d'une expression avec des nombres à virgule flottante
//    @Test
//    public void testEvaluateFloatingPointArithmetic() {
//        Value result = null;
//        try {
//            result = Parser.evaluate(Parser.tokenize("3,5 + 2,5"));
//            assertEquals(result.getDoubleValue(), 6.0, "L'évaluation de '3.5 + 2.5' devrait donner 6.0");
//
//            result = Parser.evaluate(Parser.tokenize("10,0 - 5,5"));
//            assertEquals(result.getDoubleValue(), 4.5, "L'évaluation de '10.0 - 5.5' devrait donner 4.5");
//
//            result = Parser.evaluate(Parser.tokenize("5,5 * 2"));
//            assertEquals(result.getDoubleValue(), 11.0, "L'évaluation de '5.5 * 2' devrait donner 11.0");
//
//            result = Parser.evaluate(Parser.tokenize("7 / 3"));
//            assertEquals(result.getDoubleValue(), 2.3333333333333335, "L'évaluation de '7 / 3' devrait donner 2.3333333333333335");
//
//        }catch (SyntaxException | ValueException | DivZeroException e) {
//            throw new RuntimeException(e);
//        }
//         }
//
//    // Test d'expressions avec des opérateurs logiques complexes
//    @Test
//    public void testEvaluateComplexBoolean() {
//        Value result = null;
//        try {
//            result = Parser.evaluate(Parser.tokenize("true AND (false OR true)"));
//            assertTrue(result.getBooleanValue(), "L'évaluation de 'true AND (false OR true)' devrait donner true");
//
//            result = Parser.evaluate(Parser.tokenize("NOT (false AND true) OR (true AND false)"));
//            assertTrue(result.getBooleanValue(), "L'évaluation de 'NOT (false AND true) OR (true AND false)' devrait donner false");
//
//            result = Parser.evaluate(Parser.tokenize("(true OR false) AND (false OR true)"));
//            assertTrue(result.getBooleanValue(), "L'évaluation de '(true OR false) AND (false OR true)' devrait donner true");
//
//            result = Parser.evaluate(Parser.tokenize("true AND true AND NOT false"));
//            assertTrue(result.getBooleanValue(), "L'évaluation de 'true AND true AND NOT false' devrait donner true");
//
//            result = Parser.evaluate(Parser.tokenize("false OR false OR false"));
//            assertFalse(result.getBooleanValue(), "L'évaluation de 'false OR false OR false' devrait donner false");
//
//        } catch (SyntaxException | ValueException | DivZeroException e) {
//            throw new RuntimeException(e);
//        }
//          }
//
//    // Test avec des expressions combinées (calcul et logique)
//    @Test
//    public void testEvaluateCombinedComplexExpression() {
//        Value result = null;
//        try {
//            result = Parser.evaluate(Parser.tokenize("((3 + 5) * 2) > 10 AND (4 * 3) != 12"));
//            assertFalse(result.getBooleanValue(), "L'évaluation de '((3 + 5) * 2) > 10 AND (4 * 3) != 12' devrait donner false");
//
//            result = Parser.evaluate(Parser.tokenize("10 / 2 < 6 OR (5 * 2) = 10"));
//            assertTrue(result.getBooleanValue(), "L'évaluation de '10 / 2 < 6 OR (5 * 2) = 10' devrait donner true");
//
//            result = Parser.evaluate(Parser.tokenize("(5 + 10) > 10 AND NOT (3 > 4)"));
//            assertTrue(result.getBooleanValue(), "L'évaluation de '(5 + 10) > 10 AND NOT (3 > 4)' devrait donner true");
//
//            result = Parser.evaluate(Parser.tokenize("(10 - 2) * 3 != 25 OR 12 / 4 > 2"));
//            assertTrue(result.getBooleanValue(), "L'évaluation de '(10 - 2) * 3 != 25 OR 12 / 4 > 2' devrait donner true");
//
//        } catch (SyntaxException | ValueException | DivZeroException e) {
//            throw new RuntimeException(e);
//        }
//        }
//
//    // Test d'expressions avec plusieurs opérateurs arithmétiques et logiques
//    @Test
//    public void testEvaluateMixedOperators() {
//        Value result = null;
//        try {
//            result = Parser.evaluate(Parser.tokenize("10 > 5 AND 3 * 2 != 6"));
//            assertFalse(result.getBooleanValue(), "L'évaluation de '10 > 5 AND 3 * 2 != 6' devrait donner false");
//
//            result = Parser.evaluate(Parser.tokenize("5 + 3 > 10 OR 8 <= 8"));
//            assertTrue(result.getBooleanValue(), "L'évaluation de '5 + 3 > 10 OR 8 <= 8' devrait donner true");
//
//            result = Parser.evaluate(Parser.tokenize("2 * (3 + 5) > 16 AND NOT 10 != 5"));
//            assertFalse(result.getBooleanValue(), "L'évaluation de '2 * (3 + 5) > 16 AND NOT 10 != 5' devrait donner false");
//
//            result = Parser.evaluate(Parser.tokenize("(5 * 2) - (4 + 1) != 7 OR (3 + 2) > 4"));
//            assertTrue(result.getBooleanValue(), "L'évaluation de '(5 * 2) - (4 + 1) != 7 OR (3 + 2) > 4' devrait donner true");
//
//        } catch (SyntaxException | ValueException | DivZeroException e) {
//            throw new RuntimeException(e);
//        }
//           }
//
//    // Test avec une expression complexe incluant des valeurs booléennes et des nombres flottants
//    @Test
//    public void testEvaluateComplexExpressionWithBooleansAndFloats() {
//        Value result = null;
//        try {
//            result = Parser.evaluate(Parser.tokenize("10,5 > 5,3 AND true"));
//            assertTrue(result.getBooleanValue(), "L'évaluation de '10,5 > 5,3 AND true' devrait donner true");
//
//            result = Parser.evaluate(Parser.tokenize("false OR 10,1 = 10,1"));
//            assertTrue(result.getBooleanValue(), "L'évaluation de 'false OR 10.1 = 10.1' devrait donner true");
//
//            result = Parser.evaluate(Parser.tokenize("NOT (3,5 * 2 < 10,0)"));
//            assertFalse(result.getBooleanValue(), "L'évaluation de 'NOT (3.5 * 2 < 10.0)' devrait donner false");
//
//            result = Parser.evaluate(Parser.tokenize("5 * 2,2 = 11,0 OR 8 < 3"));
//            assertTrue(result.getBooleanValue(), "L'évaluation de '5 * 2.2 = 11.0 OR 8 < 3' devrait donner true");
//
//        }catch (SyntaxException | ValueException | DivZeroException e) {
//            throw new RuntimeException(e);
//        }
//        }
//
//    @Test
//    public void testStringConcatenation() {
//        Value result = null;
//        try {
//            // Concaténation correcte entre guillemets
//            result = Parser.evaluate(Parser.tokenize("\"Hello\" + \"World\""));
//            assertEquals(result.getStringValue(), "HelloWorld", "La concaténation de '\"Hello\" + \" World\"' devrait donner 'Hello World'");
//
//        } catch (SyntaxException | ValueException | DivZeroException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    @Test(expectedExceptions = SyntaxException.class)
//    public void testStringConcatenationSyntaxError_NoQuotes() throws SyntaxException, ValueException, DivZeroException {
//        // Concaténation sans guillemets → Erreur de syntaxe attendue
//        Parser.evaluate(Parser.tokenize("Hello + World"));
//    }
//
//    @Test(expectedExceptions = SyntaxException.class)
//    public void testStringConcatenationSyntaxError_MixedQuotes() throws SyntaxException, ValueException, DivZeroException {
//        // Concaténation avec mélange de guillemets et texte brut → Erreur de syntaxe attendue
//        Parser.evaluate(Parser.tokenize("\"Hello\" + World"));
//    }
//
//}
