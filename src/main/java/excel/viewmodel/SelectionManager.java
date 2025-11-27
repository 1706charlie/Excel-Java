package excel.viewmodel;

import excel.model.SpreadsheetCellModel;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TablePosition;

/**
 * Encapsule l’état de sélection d’une feuille.
 */
public class SelectionManager {

    SpreadsheetViewModel vm;
    public SelectionManager(SpreadsheetViewModel vm) {
        this.vm = vm;
    }

    /* ----------------------------------------------------------------------------------
                               gestion de la cellule sélectionnée
    ----------------------------------------------------------------------------------- */
    private ObjectProperty<SpreadsheetCellModel> selectedCell = new SimpleObjectProperty<>(null);
    public ReadOnlyObjectProperty<SpreadsheetCellModel> selectedCell() { return selectedCell; }

    private int selectedRow = -1;
    private int selectedColumn = -1;

    public int getSelectedRow() { return selectedRow; }
    public int getSelectedColumn() { return selectedColumn; }

    /** Change la sélection */
    public void selectCell(int row, int col) {
        this.selectedRow    = row;
        this.selectedColumn = col;
        selectedCell.set(vm.getCell(row, col)); // met à jour la cellule sélectionnée
    }

    /** Réinitialise la sélection. */
    public void clearSelectedCell() {
        this.selectedRow = -1;
        this.selectedColumn = -1;
        selectedCell.set(null); // Réinitialise la cellule sélectionnée
    }

    /** Vrai s’il existe une cellule sélectionnée */
    public boolean hasSelection() {
        return selectedRow >= 0 && selectedColumn >= 0;
    }

    /** Obtenir la cellule sélectionnée  */
    public SpreadsheetCellModel getSelectedCell() {
        if (!hasSelection()) return null;
        return vm.getCell(selectedRow, selectedColumn); // retourne la cellule sélectionnée
    }



    /* ----------------------------------------------------------------------------------
                             gestion de la / des cellules sélectionnées
    ----------------------------------------------------------------------------------- */
    private final ObservableList<SpreadsheetCellModel> selectedCells = FXCollections.observableArrayList();
    public ObservableList<SpreadsheetCellModel> selectedCells() { return selectedCells; }

    /** Change la sélection */
    public void selectCells(ObservableList<? extends TablePosition> positions) {
        selectedCells.clear();


        for (var tp : positions) {

            selectedCells.add(vm.getCell(tp.getRow(), tp.getColumn()));
        }
    }

    /** Réinitialise la sélection. */
    public void clearSelectedCells() {
        selectedCells.clear();
    }

    public int selectedExponentCount() {
        int nb = 0;
        for (var cell : selectedCells) {
            nb = nb + cell.localExponentCounter();
        }
        return nb;
    }



}

