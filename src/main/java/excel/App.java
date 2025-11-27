package excel;

import com.tangorabox.componentinspector.fx.FXComponentInspectorHandler;
import excel.model.SpreadsheetModel;
import excel.view.MainView;
import excel.viewmodel.SpreadsheetViewModel;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        SpreadsheetModel model = new SpreadsheetModel(10, 4);
        SpreadsheetViewModel viewModel = new SpreadsheetViewModel(model);
        MainView root = new MainView(viewModel);

        FXComponentInspectorHandler.handleAll();

        Scene scene = new Scene(root, 633, 315);

        // permet de redimensionner la fenêtre
        primaryStage.setResizable(true);

        //taille min de la fenêtre
        primaryStage.setMinWidth(400);
        primaryStage.setMinHeight(300);

        primaryStage.setTitle("Spreadsheet");
        primaryStage.setScene(scene);
        primaryStage.show();

    }

    public static void main(String[] args) {
        launch(args);
    }



}