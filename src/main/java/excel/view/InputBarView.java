package excel.view;

import excel.viewmodel.SpreadsheetViewModel;
import javafx.geometry.Insets;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

public class InputBarView extends HBox {

    public InputBarView(SpreadsheetViewModel vm) {
        TextField input = new TextField();
        this.getChildren().addAll(input);

        // responsive input bar horizontalement
        HBox.setHgrow(input, Priority.ALWAYS);

        // Gérer l'activation/désactivation du champ
        input.disableProperty().bindBidirectional(vm.inputDisabledProperty());

        // Lier l'input à la propriété inputValue du viewModel
        input.textProperty().bindBidirectional(vm.inputValueProperty());

        // Quand l'utilisateur appuie sur "Enter", on applique la modification à la cellule correspondante
        input.setOnAction(event -> {
            // setOnAction(...) est utilisé pour définir un événement qui se déclenche lorsqu’une action est réalisée sur un composant
            // Dans le cas d’un TextField, l’action par défaut est l’appui sur la touche “Enter”
            vm.applyInputToCell();
        });

        this.setPadding(new Insets(10.0));
    }




}