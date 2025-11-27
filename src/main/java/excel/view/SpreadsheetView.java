package excel.view;

import excel.viewmodel.SpreadsheetViewModel;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.scene.control.TablePosition;
import org.controlsfx.control.spreadsheet.GridBase;
import org.controlsfx.control.spreadsheet.SpreadsheetCell;
import org.controlsfx.control.spreadsheet.SpreadsheetCellType;

import java.util.Objects;

public class SpreadsheetView extends org.controlsfx.control.spreadsheet.SpreadsheetView {
    private final SpreadsheetViewModel vm;
    private GridBase grid;

    private Boolean isEditingExpressionFromCell = false;
    private SpreadsheetCell cellBeingEdited; // cellule actuellement en cours d'édition (objet javafx)
    private boolean updatingFromModel = false;


    public SpreadsheetView(SpreadsheetViewModel vm) {
        this.vm = vm;

        // Créer la grille de cellules et effectue des liaisons entre le modèle et la vue (avec 2 listeners)
        this.grid = buildSpreadsheetGrid();
        this.setGrid(this.grid);

        vm.modelStructureChangedProperty().addListener((observableValue, oldVal, newVal) -> {
            GridBase newGrid = buildSpreadsheetGrid();
            this.setGrid(newGrid);
            this.grid = newGrid;
        });

        // Le listener est déclenché quand l’utilisateur commence à éditer une cellule (quand on rentre dans le mode édition) (seulement à ce moment là)
        this.editingCellProperty().addListener((observableValue, oldVal, newVal) -> {
            if (newVal != null) { // Si une cellule est sélectionnée
                 int row = newVal.getRow();
                 int column = newVal.getColumn();
                 SpreadsheetCell cell = this.getGrid().getRows().get(row).get(column); // Récupérer la cellule sélectionnée (objet javafx)

                 if (cell != null) {
                    String expression = vm.getCell(row, column).getExpressionProperty(); // Récupérer l’expression dans le modèle (SpreadsheetCellModel) // si la cellule contient une formule (ex : "=A1 + B1"), alors expression vaut "=A1 + B1" // si la cellule contient une valeur simple (ex : "42"), alors expression vaut ""
                    cellBeingEdited = this.getGrid().getRows().get(newVal.getRow()).get(newVal.getColumn()); // Récupère la cellule qui est en train d’être éditée (objet javafx)
                    if (expression != null && !expression.isEmpty()) {
                        // Dans un tableur, une cellule contient :
                        //	Par défaut, le résultat de la formule (la valeur) (ex :"42" ou "Bonjour")
                        //	Quand l’utilisateur édite la cellule, on veut qu’il voie l’expression (comme =A1 + B1) (et non le résultat)
                        cell.setItem(expression); // remplace le contenu affiché dans la cellule par l’expression (ex : =A1 + B1), au lieu d’afficher le résultat évalué (ex : 42)
                        isEditingExpressionFromCell = true;
                    }
                }
            }
        });

        // Quand un changement de sélection est détecté
        // getSelectionModel().getSelectedCells() : Récupère la liste des cellules sélectionnées dans le tableur
        // .addListener(...) : Ajoute un écouteur qui détecte les changements dans cette liste
        // ListChangeListener<TablePosition> : Chaque TablePosition représente la position d’une cellule sélectionnée
        this.getSelectionModel().getSelectedCells().addListener((ListChangeListener.Change<? extends TablePosition> change) -> {
            if (change.getList().isEmpty()) { // Si la liste est vide => aucune cellule sélectionnée (ex : lorsque l’utilisateur clique à côté)
                vm.selectionManager.clearSelectedCell();
                vm.selectionManager.clearSelectedCells();
                vm.syncInput();
            } else { // Sinon, on récupère la cellule sélectionnée
                TablePosition cell = change.getList().get(0); // Récupérer la (première) cellule sélectionnée
                int row = cell.getRow();
                int col = cell.getColumn();
                vm.selectionManager.selectCell(row,col);
                vm.selectionManager.selectCells(change.getList());
                vm.syncInput();
            }

            // finaliser une édition d’expression commencée dans une cellule lorsqu’on clique sur une autre cellule
            // ex : On clique sur une cellule contenant =A1+B1
            // On modifie : ex : =A1+B1+1
            // On clique sur une autre cellule --> il faut mettre à jour la cellule en cours d'édition
            // Si une édition était en cours
            if (isEditingExpressionFromCell == true) {
                if (cellBeingEdited != null) {
                    updatingFromModel = true; // protège les effets de bords sur ItemProperty
                    cellBeingEdited.itemProperty().setValue(vm.getCell(cellBeingEdited.getRow(), cellBeingEdited.getColumn()).getValueProperty());
                    isEditingExpressionFromCell = false;
                    updatingFromModel = false;
                }
            }

        });

        beautify(); // Configurer l'apparence UI
    }



    private GridBase buildSpreadsheetGrid() {
        GridBase grid = new GridBase(vm.getRowCount(), vm.getColumnCount());
        ObservableList<ObservableList<SpreadsheetCell>> rows = FXCollections.observableArrayList(); // liste observable contenant des listes observable de cellules (objet javafx)

        for (int row = 0; row < grid.getRowCount(); row++) { // Parcours des lignes
            final ObservableList<SpreadsheetCell> rowCells = FXCollections.observableArrayList();

            for (int col = 0; col < grid.getColumnCount(); col++) { // Parcours des colonnes
                // Valeur initiale de la cellule
                String initialValue = vm.getCellValueProperty(row, col).get(); // Récupérer la valeur de la cellule dans le modèle (SpreadsheetCellModel)
                SpreadsheetCell cell = SpreadsheetCellType.STRING.createCell(row, col, 1, 1, initialValue); // Création d'une cellule (objet javafx) contenant cette valeur

                // Récupérer la position de la cellule
                int finalRow = cell.getRow();
                int finalColumn = cell.getColumn();

                // Ajoute un listener sur la cellule
                    // Le listener itemProperty() observe les changements définitifs de itemProperty(), pas le champ de texte temporaire affiché pendant l’édition
                    // pour déclencher ce listener, L’utilisateur doit quitter le mode édition (ex : en cliquant sur une autre cellule ou en appuyant sur ENTER)
                cell.itemProperty().addListener((observableValue, oldVal, newVal) -> {
                    if (updatingFromModel) return;
                    if (newVal == null) newVal = "";
                    vm.updateCell(finalRow, finalColumn, (String) newVal);
                });


                // Ajoute un listener sur la valeur de la cellule dans le modèle
                vm.getCellValueProperty(finalRow, finalColumn).addListener((observableValue, oldVal, newVal) -> {
                    if (!Objects.equals(oldVal, newVal)) { // si la valeur a changé
                        updatingFromModel = true; // corrige des effets de bords
                        cell.itemProperty().set(newVal); // on met à jour la cellule avec la nouvelle valeur
                        updatingFromModel = false;
                    }
                });


                rowCells.add(cell);
            }
            rows.add(rowCells);
        }
        grid.setRows(rows);
        return grid;
    }





    private void beautify() {
        // Rendre le tableur responsive
        this.setMaxWidth(Double.MAX_VALUE);
        this.setMaxHeight(Double.MAX_VALUE);

        // Largeur initiale des colonnes + écouteur pour redimensionnement auto
        setUpColumnWidths();
    }

    private static final int CELL_PREF_WIDTH = 150;
    private void setUpColumnWidths() {
        // Largeur de base
        for (int c = 0; c < grid.getColumnCount(); c++) {
            this.getColumns().get(c).setPrefWidth(CELL_PREF_WIDTH);
        }
        // Ajustement automatique quand la fenêtre est redimensionnée
        this.layoutBoundsProperty().addListener((obs, oldB, newB) -> adjustColumnWidths());
    }

    private void adjustColumnWidths() {
        if (getScene() != null) {
            double availableWidth = getScene().getWidth();
            // 50 px = marge pour les en-têtes
            double columnWidth = (availableWidth - 50) / this.getColumns().size();
            this.getColumns().forEach(col -> {
                col.setPrefWidth(columnWidth);
                col.setResizable(true);
            });
        }
    }


}

