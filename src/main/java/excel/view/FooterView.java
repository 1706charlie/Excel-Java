package excel.view;

import excel.model.SpreadsheetCellModel;
import excel.viewmodel.SpreadsheetViewModel;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import static javafx.beans.binding.Bindings.createStringBinding;

public class FooterView extends VBox {
    SpreadsheetViewModel vm;
    private Label sumExponentLabel = new Label(); // cpt sum / exposant
    private Label expressionLabel = new Label(); // cpt expression


    // cpt exposant cellule(s) courante(s)
    private final Label cellExpLabel = new Label();
    private final Label selExpLabel= new Label();

    public FooterView(SpreadsheetViewModel vm) {
        this.vm = vm;

        sumExponentLabel.textProperty().bind(
                createStringBinding(
                        () -> {
                            int sum = vm.globalSumCounter().get();
                            int exp = vm.globalExponentCounter().get();
                            String sumText = (sum == 0) ? "Il n'y a aucune opération sum" :
                                    (sum == 1) ? "Il y a une opération sum" :
                                            "Il y a " + sum + " opérations sum";
                            String expText = (exp == 0) ? "il n'y a aucune opération exposant." :
                                    (exp == 1) ? "il y a une opération exposant." :
                                            "il y a " + exp + " opérations exposant.";
                            return sumText + " et " + expText;
                        },
                        vm.globalSumCounter(),
                        vm.globalExponentCounter()
                )
        );

        expressionLabel.textProperty().bind(
                createStringBinding(
                        () -> {
                            int expr = vm.globalExpressionCounter().get();
                            return (expr == 0)
                                    ? "Il n'y a aucune expression."
                                    : (expr == 1)
                                    ? "Il y a une expression."
                                    : "Il y a " + expr + " expressions.";
                        },
                        vm.globalExpressionCounter()
                )
        );

        changeSumExpColor(); // appel initial
        changeExpressionColor(); // appel initial

        // On écoute les changements pour ré-appeler changeColor()
        vm.globalExponentCounter().addListener((obs, oldV, newV) -> changeSumExpColor());
        vm.globalSumCounter().addListener((obs, oldV, newV) -> changeSumExpColor());
        vm.globalExpressionCounter().addListener((obs, oldV, newV) -> changeExpressionColor());



        /* ----------------------------------------------------------------------------------
                               exposant cellule(s) courante(s)
        ----------------------------------------------------------------------------------- */

        /* ----------------- exposant cellule courante --------------------- */
        cellExpLabel.textProperty().bind(
                createStringBinding(() -> {
                    var cell = vm.selectionManager.getSelectedCell();

                    if (cell == null) {
                        return "Aucune cellule sélectionnée";
                    }

                    int n = cell.localExponentCounter();
                    return (n == 0)
                            ? "Cellule courante : aucune opération exposant"
                            : "Cellule courante : " + n + " opération" + (n > 1 ? "s" : "") + " exposant";
                }, vm.selectionManager.selectedCell())
        );

        /* ---------- nouveau label : exposant dans la sélection ---------- */
        selExpLabel.textProperty().bind(
                createStringBinding(() -> {
                    int nbCells = vm.selectionManager.selectedCells().size();


                    if (nbCells == 0) {
                        return "Sélection : aucune cellule sélectionnée";
                    }

                    int totalExp = vm.selectionManager.selectedExponentCount();
                    String prefix = (nbCells == 1)
                            ? "Sélection : 1 cellule – "
                            : "Sélection : " + nbCells + " cellules – ";

                    return (totalExp == 0)
                            ? prefix + "aucune opération exposant"
                            : prefix + totalExp + " opération" + (totalExp > 1 ? "s" : "")
                            + " exposant au total";
                }, vm.selectionManager.selectedCells())
        );

        updateExpColors();

        vm.selectionManager.selectedCell().addListener((o, ov, nv) -> updateExpColors());
        vm.selectionManager.selectedCells().addListener((ListChangeListener<? super SpreadsheetCellModel>) c -> updateExpColors());


        this.getChildren().addAll(sumExponentLabel, expressionLabel, cellExpLabel, selExpLabel);
        this.setPadding(new Insets(10.0));
    }

    private void changeSumExpColor() {
        if (vm.globalExponentCounter().get() == 0 && vm.globalSumCounter().get() == 0) {
            sumExponentLabel.setTextFill(Color.RED);
        } else {
            sumExponentLabel.setTextFill(Color.GREEN);
        }
    }

    private void changeExpressionColor() {
        if (vm.globalExpressionCounter().get() == 0) {
            expressionLabel.setTextFill(Color.RED);
        } else {
            expressionLabel.setTextFill(Color.GREEN);
        }
    }

    private void updateExpColors() {
        cellExpLabel.setTextFill(
                vm.selectionManager.getSelectedCell() == null
                        || vm.selectionManager.getSelectedCell().localExponentCounter() == 0
                        ? Color.RED : Color.GREEN);

        selExpLabel.setTextFill(
                vm.selectionManager.selectedCells().isEmpty()
                        || vm.selectionManager.selectedExponentCount() == 0
                        ? Color.RED : Color.GREEN);
    }

}
