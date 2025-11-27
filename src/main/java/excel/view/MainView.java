package excel.view;

import excel.viewmodel.SpreadsheetViewModel;
import javafx.scene.layout.VBox;

public class MainView extends VBox {

    public MainView(SpreadsheetViewModel vm) {
        ToolBarView toolBarView = new ToolBarView(vm);
        InputBarView inputView = new InputBarView(vm);
        VBox header = new VBox(toolBarView, inputView);

        SpreadsheetView sheet = new SpreadsheetView(vm);
        FooterView expo = new FooterView(vm);

        this.getChildren().addAll(header, sheet, expo);
    }
}
