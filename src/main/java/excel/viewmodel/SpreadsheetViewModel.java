package excel.viewmodel;
import excel.model.manager.HistoryEntry;
import excel.model.manager.HistoryManager;
import excel.model.SpreadsheetCellModel;
import excel.model.SpreadsheetModel;
import excel.model.manager.FileManager;
import javafx.beans.property.*;
import java.io.IOException;


public class SpreadsheetViewModel {
    private SpreadsheetModel model;
    public final SelectionManager selectionManager = new SelectionManager(this);

    public SpreadsheetViewModel(SpreadsheetModel model) {
        this.model = model;
    }

    public int getRowCount() { return model.getRowCount(); }
    public int getColumnCount() { return model.getColumnCount(); }


    private SpreadsheetCellViewModel getCellViewModel(int line, int column) {
        return new SpreadsheetCellViewModel(model.getCell(line, column));
    }
    public ReadOnlyObjectProperty<String> getCellValueProperty(int line, int column) {
        return getCellViewModel(line, column).getCellValueProperty();
    }
    public SpreadsheetCellModel getCell(int row, int col){
        return model.getCell(row,col);
    }


    // transmission des compteurs pour la vue
    public ReadOnlyIntegerProperty globalExponentCounter() { return model.globalExponentCounter(); }
    public ReadOnlyIntegerProperty globalSumCounter() { return model.globalSumCounter(); }
    public ReadOnlyIntegerProperty globalExpressionCounter() { return model.globalExpressionCounter(); }



/* ----------------------------------------------------------------------------------
                                 update cell
----------------------------------------------------------------------------------- */
    public void updateCell(int line, int column, String value) {
        SpreadsheetCellModel beforeModification = captureStateBefore(line, column); // Capture l'état de la cellule avant modification // pour le undo

        getCellViewModel(line, column).updateCell(value);

        SpreadsheetCellModel afterModification = captureStateAfter(line, column); // Capture l'état de la cellule après modification (l'état actuel) // pour le redo

        if (value != null && !value.isEmpty()) {
            historyManager.push(new HistoryEntry(beforeModification, afterModification));
        }
    }


/* ----------------------------------------------------------------------------------
                                 undo - redo
----------------------------------------------------------------------------------- */
    private final HistoryManager historyManager = new HistoryManager();
    public BooleanProperty canUndoProperty() { return historyManager.canUndoProperty(); }
    public BooleanProperty canRedoProperty() { return historyManager.canRedoProperty(); }


    private SpreadsheetCellModel captureStateBefore(int row, int col) {
        SpreadsheetCellModel original = getCell(row, col);
        return new SpreadsheetCellModel (
                original.getValueProperty(),
                original.getExpressionProperty(),
                original.getRow(),
                original.getColumn(),
                model
        );
    }

    private SpreadsheetCellModel captureStateAfter(int row, int col) {
        SpreadsheetCellModel modified = getCell(row, col);
        return new SpreadsheetCellModel (
                modified.getValueProperty(),
                modified.getExpressionProperty(),
                modified.getRow(),
                modified.getColumn(),
                model
        );
    }

    public void undo() {
        var historyEntry = historyManager.undo();
        if (historyEntry == null) return;

        SpreadsheetCellModel previousState = historyEntry.getStateBefore(); // Récupère la copie enregistrée de la cellule avant modification
        SpreadsheetCellModel previousCell = getCell(previousState.getRow(), previousState.getColumn()); // Récupère la cellule du modèle correspondant à previousState

        if (previousState.getExpressionProperty() != null && !previousState.getExpressionProperty().isEmpty()) { // Si la cellule a une expression
            getCellViewModel(previousCell.getRow(), previousCell.getColumn()).updateCell(previousState.getExpressionProperty()); // On met à jour la cellule avec l'expression
        } else { // Si la cellule n'a pas d'expression
            getCellViewModel(previousCell.getRow(), previousCell.getColumn()).updateCell(previousState.getValueProperty()); // On met à jour la cellule avec la valeur
        }
    }

    public void redo() {
        var historyEntry = historyManager.redo();
        if (historyEntry == null) return;

        SpreadsheetCellModel nextState = historyEntry.getStateAfter(); // Récupère la copie enregistrée de la cellule après modification
        SpreadsheetCellModel nextCell = getCell(nextState.getRow(), nextState.getColumn()); // Récupère la cellule du modèle correspondant à nextState
        if (nextState.getExpressionProperty() != null && !nextState.getExpressionProperty().isEmpty()) { // Si la cellule a une expression
            getCellViewModel(nextCell.getRow(), nextCell.getColumn()).updateCell(nextState.getExpressionProperty()); // On met à jour la cellule avec l'expression
        } else { // Si la cellule n'a pas d'expression
            getCellViewModel(nextCell.getRow(), nextCell.getColumn()).updateCell(nextState.getValueProperty()); // On met à jour la cellule avec la valeur
        }
    }




/* ----------------------------------------------------------------------------------
                                input barre
----------------------------------------------------------------------------------- */
    private final StringProperty inputValue = new SimpleStringProperty("");
    private final BooleanProperty inputDisabled = new SimpleBooleanProperty(true);
    public StringProperty inputValueProperty() { return inputValue; }
    public BooleanProperty inputDisabledProperty() { return inputDisabled; }

    public void syncInput() {
        if (selectionManager.hasSelection()) { // si une cellule est sélectionnée
            // Activer l'input
            inputDisabled.set(false);

            // on récupère la cellule sélectionnée
            SpreadsheetCellModel spreadsheetCellModel = getCell(selectionManager.getSelectedRow(), selectionManager.getSelectedColumn());

            // si la cellule n'a pas d'expression
            if (spreadsheetCellModel.getExpressionProperty() == null || spreadsheetCellModel.getExpressionProperty().isEmpty()) {
                // on affiche la valeur de la cellule dans la barre d'input (ex : "42", "Bonjour", "")
                inputValue.set(spreadsheetCellModel.valueProperty() != null ? spreadsheetCellModel.getValueProperty() : "");

                // si la cellule a une expression
            } else {
                // on affiche l'expression dans la barre d'input
                inputValue.set(spreadsheetCellModel.getExpressionProperty());
            }
        } else { // si aucune cellule n'est sélectionnée (ex : l'utilisateur clique à côté)
            inputDisabled.set(true); // Désactiver l'input

            inputValue.set(""); // Vider l'input
        }
    }

    // Cette méthode est appelée quand l'utilisateur
    //	 modifie le contenu d'une cellule via la barre d'édition
    //	 et appuie sur enter
    public void applyInputToCell() {
        if (selectionManager.hasSelection()) { // si une cellule est sélectionnée
            getCellViewModel(selectionManager.getSelectedRow(), selectionManager.getSelectedColumn()).updateCell(inputValue.get());
        }
    }



/* ----------------------------------------------------------------------------------
                       sauvegarde et chargement de fichier
----------------------------------------------------------------------------------- */
    private final BooleanProperty modelStructureChangedProperty = new SimpleBooleanProperty(false);
    public BooleanProperty modelStructureChangedProperty() { return modelStructureChangedProperty; }

    public void saveToFile(String filePath) throws IOException {
        FileManager.saveToFile(model, filePath);
    }

    public void loadFromFile(String filePath) throws IOException {
        historyManager.clear();
        this.model = FileManager.loadFromFile(filePath);
        
        modelStructureChangedProperty.set(!modelStructureChangedProperty.get());
    }

}
