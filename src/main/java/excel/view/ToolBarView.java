package excel.view;

import excel.viewmodel.SpreadsheetViewModel;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;

/**
 * Barre d'outils contenant :
 * - Un menu "File" avec "Open" et "Save"
 * - Un menu "Edit" avec "Undo" et "Redo"
 * - Des raccourcis clavier Ctrl+Z (Undo) et Ctrl+Y (Redo)
 * - L'intégration d'un FileChooser pour ouvrir/sauvegarder des fichiers .e4e
 */
public class ToolBarView extends ToolBar {
    public ToolBarView(SpreadsheetViewModel vm) {
    // MENU FILE (Open/Save)
        Menu fileMenu = new Menu("File");
        MenuItem openItem = new MenuItem("Open");
        MenuItem saveItem = new MenuItem("Save");
        fileMenu.getItems().addAll(openItem, saveItem);

        // Configuration du FileChooser
        FileChooser fileChooser = new FileChooser();
        FileChooser.ExtensionFilter e4eFilter = new FileChooser.ExtensionFilter("Excel 4 EPFC Files (*.e4e)", "*.e4e");
        fileChooser.getExtensionFilters().add(e4eFilter);

        // Gestionnaire d'événement pour le bouton Save
        saveItem.setOnAction(event -> {
            Window window = this.getScene().getWindow();
            fileChooser.setTitle("Save Spreadsheet");
            File file = fileChooser.showSaveDialog(window);

            if (file != null) {
                try {
                    // Ajouter l'extension .e4e si elle n'est pas présente
                    String path = file.getPath();
                    if (!path.toLowerCase().endsWith(".e4e")) {
                        path += ".e4e";
                    }
                    vm.saveToFile(path);
                } catch (IOException e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Error");
                    alert.setHeaderText("Save Error");
                    alert.setContentText("Failed to save file: " + e.getMessage());
                    alert.showAndWait();
                }
            }
        });

        // Gestionnaire d'événement pour le bouton Open
        openItem.setOnAction(event -> {
            Window window = this.getScene().getWindow();
            fileChooser.setTitle("Open Spreadsheet");
            File file = fileChooser.showOpenDialog(window);

            if (file != null) {
                try {
                    vm.loadFromFile(file.getPath());
                } catch (IOException e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Error");
                    alert.setHeaderText("Open Error");
                    alert.setContentText("Failed to open file: " + e.getMessage());
                    alert.showAndWait();
                }
            }
        });



    // MENU EDIT (Undo/Redo)
        Menu editMenu = new Menu("Edit");
        MenuItem undoItem = new MenuItem("Undo");
        MenuItem redoItem = new MenuItem("Redo");
        editMenu.getItems().addAll(undoItem, redoItem);

        // Activation / désactivation des boutons Undo/Redo
            // Désactiver les éléments Undo/Redo par défaut
            undoItem.setDisable(true);
            redoItem.setDisable(true);

            // Binder les disableProperty avec les propriétés du ViewModel
            undoItem.disableProperty().bind(vm.canUndoProperty().not());
            redoItem.disableProperty().bind(vm.canRedoProperty().not());

        // Gestion des clics sur les boutons Undo/Redo
        undoItem.setOnAction(e -> {
            vm.undo();
        });
        redoItem.setOnAction(e -> {
            vm.redo();
        });

        // Gestion des raccourcis clavier Ctrl + Z (Undo) et Ctrl + Y (Redo)
        this.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.getAccelerators().put(
                        new KeyCodeCombination(KeyCode.Z, KeyCombination.CONTROL_DOWN),
                        vm::undo // méthode qui sera appelée plus tard // C’est comme dire : “Voici la méthode à appeler quand l’utilisateur appuie sur Ctrl+Z
                );
                newScene.getAccelerators().put(
                        new KeyCodeCombination(KeyCode.Y, KeyCombination.CONTROL_DOWN),
                        vm::redo
                );
                newScene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
                    if (event.isControlDown()) {
                        if (event.getCode() == KeyCode.Z) {
                            vm.undo(); // exécution immédiate
                            event.consume();
                        } else if (event.getCode() == KeyCode.Y) {
                            vm.redo();
                            event.consume();
                        }
                    }
                });
            }
        });


    // Création de la barre de menu
        MenuBar menuBar = new MenuBar();
        menuBar.getMenus().addAll(fileMenu, editMenu);

    // Ajout de la barre de menu à un HBox pour l'intégrer dans la ToolBar
        HBox menuContainer = new HBox(menuBar);
        HBox.setHgrow(menuBar, Priority.ALWAYS);
        this.getItems().add(menuContainer);

    }
}
