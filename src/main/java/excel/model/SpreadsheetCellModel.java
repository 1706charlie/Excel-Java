package excel.model;

import excel.model.exception.CircularException;
import excel.model.exception.DivZeroException;
import excel.model.exception.SyntaxException;
import excel.model.exception.ValueException;
import excel.model.interpreter.Parser;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import java.util.*;
import static excel.tools.ExcelConverter.excelToRowCol;


public class SpreadsheetCellModel {
    /* ------------------------------------------------------------------
                           Compteurs
     * ------------------------------------------------------------------ */
    // Compteur EXPOSANT
    private final IntegerProperty localExponentCounter = new SimpleIntegerProperty(0);
    public void incrLocalExponentCounter() { localExponentCounter.set(localExponentCounter.get() + 1); } // appelé par Parser.parse via currentCell
    public int localExponentCounter() { return localExponentCounter.get(); }

    // Compteur SUM
    private final IntegerProperty localSumCounter = new SimpleIntegerProperty(0);
    public void incrLocalSumCounter() { localSumCounter.set(localSumCounter.get() + 1 ); }

    // Compteur EXPRESSION
    private final IntegerProperty localExpressionCounter = new SimpleIntegerProperty(0);


    /* ------------------------------------------------------------------
                               Valeur / Expression
      * ------------------------------------------------------------------ */
    private final SimpleObjectProperty<String> valueProperty = new SimpleObjectProperty<>();
    private final SimpleObjectProperty<String> expressionProperty = new SimpleObjectProperty<>();
    public SimpleObjectProperty<String> valueProperty() { return valueProperty; }
    public SimpleObjectProperty<String> expressionProperty() { return expressionProperty; }
    public String getValueProperty() { return valueProperty.get(); }
    public String getExpressionProperty() { return expressionProperty.get(); }

    public void setValue(String value) { valueProperty.set(value); }

    public void setExpression(String value) { expressionProperty.set(value); }


    /* ------------------------------------------------------------------
                             Tokens + Listeners
     * ------------------------------------------------------------------ */
    private final List<SimpleObjectProperty<String>> expressionTokens = new ArrayList<>();
    private final Map<SpreadsheetCellModel, ChangeListener<String>> cellListenersMap = new HashMap<>();

    /* ------------------------------------------------------------------
                             Row / Column / Sheet
     * ------------------------------------------------------------------ */
    private final int row;
    private final int column;
    public int getRow() { return row; }
    public int getColumn() { return column; }
    private final SpreadsheetModel spreadsheetModel;


    /* ------------------------------------------------------------------
                             CONSTRUCTEUR
     * ------------------------------------------------------------------ */
    public SpreadsheetCellModel(String value, String expression, int row, int column, SpreadsheetModel spreadsheetModel) {
        this.valueProperty.set(value);
        this.expressionProperty().set(expression);
        this.row = row;
        this.column = column;
        this.spreadsheetModel = spreadsheetModel;

//        /* ------------------------- logs console -------------------------- */
//        valueProperty.addListener((observableValue, oldVal, newVal) -> {
//            if (!Objects.equals(oldVal, newVal)) { // si la valeur a changé
//                System.out.println("VALEUR : " + valueProperty.get());
//                System.out.println();
//            }
//        });
//        expressionProperty.addListener((observableValue, oldVal, newVal) -> {
//            if (!Objects.equals(oldVal, newVal)) { // si la valeur a changé
//                System.out.println("EXPRESSION : " + expressionProperty.get());
//            }
//        });

        /* -------------------------cpt exposant ----------------------------- */
        localExponentCounter.addListener((obs, oldVal, newVal) ->
                spreadsheetModel.addToGlobalExponentCounter(newVal.intValue() - oldVal.intValue())
        );

        /* -----------------------------cpt sum ------------------------------ */
        localSumCounter.addListener((obs, oldVal, newVal) ->
                spreadsheetModel.addToGlobalSumCounter(newVal.intValue() - oldVal.intValue())
        );

        /* ------------------------ cpt expression ---------------------------- */
        localExpressionCounter.addListener((obs, oldVal, newVal) ->
                spreadsheetModel.addToGlobalExpressionCounter(newVal.intValue() - oldVal.intValue())
        );

    }

    /* ------------------------------------------------------------------
                         MISE À JOUR : VALEUR SIMPLE
     * ------------------------------------------------------------------ */
    public void updateValue(String value) {
        localExponentCounter.set(0);
        localSumCounter.set(0);
        localExpressionCounter.set(0);

        removeListeners();
        cellListenersMap.clear();
        expressionTokens.clear();

        expressionProperty.set("");
        valueProperty.set(value);
    }

    /* ------------------------------------------------------------------
                        MISE À JOUR : EXPRESSION (=…)
     * ------------------------------------------------------------------ */
    public void updateExpression(String value) {
        localExponentCounter.set(0);
        localSumCounter.set(0);
        localExpressionCounter.set(0);

        removeListeners();
        cellListenersMap.clear();
        expressionTokens.clear();

        expressionProperty.set(value);
        calculateValueAndBindReferences(value);
    }

    /* ------------------------------------------------------------------
          Initialisation des tokens + binding, puis évaluation
     * ------------------------------------------------------------------ */
    private void calculateValueAndBindReferences(String value){
        try {
            bindReferences(value); // via cette méthode, les références de cellules sont déja bindées avec la valeur de la cellule référencée, ce qui permet dans les lignes suivantes de calculer la valeur de l'expression

            // calculateValue
            List<String> temp = new ArrayList<>();
            for (SimpleObjectProperty<String> e : expressionTokens) {
                String token = e.get();
                temp.add(token);
            }
            localExpressionCounter.set(1);
            setValue(Parser.evaluate(temp, this).toString());

        } catch (SyntaxException e) {
            setValue("#SYNTAX_ERROR");
            localExponentCounter.set(0);
            localSumCounter.set(0);
            localExpressionCounter.set(0);
        } catch (ValueException e) {
            setValue("#VALEUR");
            localExponentCounter.set(0);
            localSumCounter.set(0);
            localExpressionCounter.set(0);
        } catch (DivZeroException e) {
            setValue("#VALEUR(/0)");
            localExponentCounter.set(0);
            localSumCounter.set(0);
            localExpressionCounter.set(0);
        } catch (CircularException e) {
            setValue("#CIRCULAR_REF");
            localExponentCounter.set(0);
            localSumCounter.set(0);
            localExpressionCounter.set(0);
        }
    }


    //pour une expression (ex: =A1+B2+3)
    private void bindReferences(String value) throws SyntaxException, CircularException {

        // récupérer nbLignes et nbColonnes et SpreadsheetModel pour pouvoir les utiliser dans la méthodes expandSumRange()
        int nbRows = spreadsheetModel.getRowCount();
        int nbColumns = spreadsheetModel.getColumnCount();

        // la découper en tokens
        List<String> tokens = Parser.tokenize(value.substring(1), nbRows, nbColumns); // On enlève le signe "=" puis on découpe l'expression en tokens

        // ajouter les tokens dans expressionTokens
        for (String token : tokens){
            expressionTokens.add(new SimpleObjectProperty<String>(token));
        }

        for (int i = 0; i < expressionTokens.size(); i++) { // on parcourt expressionTokens
            String token = expressionTokens.get(i).get();
            if (spreadsheetModel.isReference(token)) {
                bindElementToReference(i, token);
            }
        }
    }


    // À ce stade, le token est obligatoirement une référence de cellule
    //     1) on bind le token à la valeur de la cellule référencée
    //     2) on ajoute un listener qui réévalue la valeur de l'expression à chaque changement de valeur de la cellule référencée
    private void bindElementToReference(int index, String reference) throws SyntaxException, CircularException {

        // On récupère la cellule référencée à partir de la référence
        int[] indexRef = excelToRowCol(reference);
        int refRow = indexRef[0];
        int refCol = indexRef[1];
        SpreadsheetCellModel referenceCell = spreadsheetModel.getCell(refRow, refCol);

        if (referenceCell != null) {
            expressionTokens.get(index).bind(referenceCell.valueProperty); // on bind le token à la valeur de la cellule référencée

            // Ne créer un listener que si on n'en a pas déjà un pour cette cellule
            if (!cellListenersMap.containsKey(referenceCell)) {
                // On crée un listener qui évalue l'expression
                ChangeListener<String> listener = (observable, oldValue, newValue) -> {

                    try {
                        localExponentCounter.set(0);
                        localSumCounter.set(0);

                        // calulateValue
                        List<String> temp = new ArrayList<>();
                        for (SimpleObjectProperty<String> e : expressionTokens) {
                            String token = e.get();
                            temp.add(token);
                        }
                        localExpressionCounter.set(1);
                        String val = Parser.evaluate(temp, this).toString();
                        if (val.startsWith("#")) localExpressionCounter.set(0);
                        setValue(val);

                    } catch (DivZeroException e) {
                        setValue("#VALEUR(/0)");
                        localExponentCounter.set(0);
                        localSumCounter.set(0);
                        localExpressionCounter.set(0);
                    } catch (ValueException e) {
                        setValue("#VALEUR");
                        localExponentCounter.set(0);
                        localSumCounter.set(0);
                        localExpressionCounter.set(0);
                    } catch (SyntaxException | NullPointerException e) {
                        setValue("#SYNTAX_ERROR");
                        localExponentCounter.set(0);
                        localSumCounter.set(0);
                        localExpressionCounter.set(0);
                    }
                };

                referenceCell.valueProperty().addListener(listener);
                cellListenersMap.put(referenceCell, listener);
            }
        }

        if (hasCircularReference(reference, new ArrayList<>())) {
            throw new CircularException("circulaire Exception");
        }
    }


    // méthode récursive
    private boolean hasCircularReference(String reference, List<String> visitedRefs) throws SyntaxException {
        if (visitedRefs.contains(reference)) {
            return true;
        }

        // à partir de la référence, on récupère la cellule référencée
        int[] indexRef = excelToRowCol(reference);
        SpreadsheetCellModel referencedCell = spreadsheetModel.getCell(indexRef[0], indexRef[1]);

        if (referencedCell == null || referencedCell.getExpressionProperty().isEmpty() || !referencedCell.getExpressionProperty().startsWith("=")) {
            return false;
        }

        visitedRefs.add(reference);

        // récupérer nbLignes et nbColonnes et SpreadsheetModel pour pouvoir les utiliser dans la méthodes expandSumRange()
        int nbRows = spreadsheetModel.getRowCount();
        int nbColumns = spreadsheetModel.getColumnCount();

        // on récupère les tokens de l'expression de la cellule référencée
        List<String> tokens = Parser.tokenize(referencedCell.getExpressionProperty().substring(1), nbRows, nbColumns); // substring(1) pour enlever le "="

        for (String token : tokens) {
            if (spreadsheetModel.isReference(token) && hasCircularReference(token, new ArrayList<>(visitedRefs))) {
                return true;
            }
        }

        return false;
    }


    public void removeListeners() {
        // parcourir la map et supprimer les listeners
        for (Map.Entry<SpreadsheetCellModel, ChangeListener<String>> e : cellListenersMap.entrySet()) {  // entrySet() permet d'itérer sur les paires clé/valeur de la map
            e.getKey().valueProperty.removeListener(e.getValue()); // getKey() permet d'accéder à la clé (la cellule référencée) et getValue() permet d'accéder à la valeur (le listener)
        }
    }


}
