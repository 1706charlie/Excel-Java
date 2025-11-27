package excel.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

import java.util.ArrayList;
import java.util.List;

import static excel.tools.ExcelConverter.excelToRowCol;


public class SpreadsheetModel {
    private final int rows;
    private final int columns;

    public int getRowCount() { return this.rows; }
    public int getColumnCount() { return this.columns; }

    private final List<List<SpreadsheetCellModel>> data = new ArrayList<>(); // Liste de lignes, chaque ligne est une liste de cellules

    public SpreadsheetCellModel getCell(int line, int column)  {
        return data.get(line).get(column);
    }

    public SpreadsheetModel(int rows, int columns) {
        this.rows = rows;
        this.columns = columns;
        for (int a = 0; a < rows; ++a) {
             addNewRow();
        }
    }

    // permet de créer une nouvelle ligne dans le tableur (composée de cellules vides)
    private void addNewRow() {
        // créer une nouvelle liste composée de différentes cellules (SpreadsheetCellModel)
        List<SpreadsheetCellModel> newRow = new ArrayList<>();

        for (int column = 0; column < columns; ++column) { // pour chaque colonne
            newRow.add(new SpreadsheetCellModel("","", data.size(), column,this)); // Ajout d'une nouvelle cellule à la ligne newRow
        }
        data.add(newRow); // Ajout de la ligne newRow à la liste data
    }


    public boolean isReference(String ref) {
        // vérifier la syntaxe
        if (!ref.matches("[A-Z]+[0-9]+")) return false;

        // vérifier si une référence comme A1, B3,... pointe bien vers une cellule existante
        ref = ref.toUpperCase();
        int[] indexRef = excelToRowCol(ref); // convertit la ref en un tableau d'entiers (coordonnées de la cellule)
        int row = indexRef[0];
        int column = indexRef[1];
        return row >= 0 && column >= 0 && row < this.getRowCount() && column < this.getColumnCount();
    }


    /* ----------------------------------------------------------------------------------
                                   compteurs
    ----------------------------------------------------------------------------------- */

    // compteur EXPOSANT
    private final IntegerProperty globalExponentCounter = new SimpleIntegerProperty(0);
    public ReadOnlyIntegerProperty globalExponentCounter() { return globalExponentCounter; }
    void addToGlobalExponentCounter(int delta) {
        globalExponentCounter.set(globalExponentCounter.get() + delta);
    }

    // compteur SUM
    private final IntegerProperty globalSumCounter = new SimpleIntegerProperty(0);
    public ReadOnlyIntegerProperty globalSumCounter() { return globalSumCounter; }
    void addToGlobalSumCounter(int delta) {
        globalSumCounter.set(globalSumCounter.get() + delta);
    }

    // compteur EXPRESSION
    private final IntegerProperty globalExpressionCounter = new SimpleIntegerProperty(0);
    public ReadOnlyIntegerProperty globalExpressionCounter() { return globalExpressionCounter; }
    void addToGlobalExpressionCounter(int delta) {
        globalExpressionCounter.set(globalExpressionCounter.get() + delta);
    }

}
