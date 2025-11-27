package excel.model.manager;

import excel.model.SpreadsheetCellModel;
import excel.model.SpreadsheetModel;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Sauvegarde / chargement d’un tableur.
 */
public final class FileManager {

    /* ===================================================================
                              SAUVEGARDE
       =================================================================== */
    public static void saveToFile(SpreadsheetModel model, String filePath) throws IOException {
        StringBuilder sb = new StringBuilder();

        // dimensions ligne 0
        sb.append(model.getRowCount()).append(',').append(model.getColumnCount()).append('\n');

        // cellules non vides
        for (int r = 0; r < model.getRowCount(); r++) {
            for (int c = 0; c < model.getColumnCount(); c++) {
                SpreadsheetCellModel cell = model.getCell(r, c);
                String expr = cell.getExpressionProperty();
                String val  = cell.getValueProperty();

                if ((expr != null && !expr.isBlank()) || (val != null && !val.isBlank())) {
                    sb.append(r).append(',').append(c).append(';')
                            .append(expr != null && !expr.isBlank() ? expr : val)
                            .append('\n');
                }
            }
        }
        Files.writeString(Paths.get(filePath), sb.toString(), StandardCharsets.UTF_8);
    }

    /* ===================================================================
                              CHARGEMENT
       =================================================================== */
    public static SpreadsheetModel loadFromFile(String filePath) throws IOException {

        List<String> lines = Files.readAllLines(Paths.get(filePath), StandardCharsets.UTF_8);
        if (lines.isEmpty()) throw new IOException("Le fichier est vide");

        /* ---------- dimensions ---------- */
        String[] dims = lines.get(0).split(",");
        if (dims.length != 2) throw new IOException("Dimensions manquantes");
        int rows = Integer.parseInt(dims[0].trim());
        int cols = Integer.parseInt(dims[1].trim());
        SpreadsheetModel model = new SpreadsheetModel(rows, cols);

        /* ----------  1er passe : valeurs simples ---------- */
        record CellData(int row, int col, String value) {}
        List<CellData> formulas = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(";", 2);
            if (parts.length != 2) throw new IOException("Ligne " + (i + 1) + " invalide");

            String[] rc = parts[0].split(",", 2);
            int r = Integer.parseInt(rc[0]);
            int c = Integer.parseInt(rc[1]);
            String content = parts[1].trim();

            if (content.startsWith("=")) {
                formulas.add(new CellData(r, c, content));      // sera traitée 2ᵉ passe
            } else {
                model.getCell(r, c).updateValue(content);       // pas de listener à créer
            }
        }

        /* ----------  2e passe : formules ---------- */
        for (CellData cd : formulas) {
            model.getCell(cd.row(), cd.col()).updateExpression(cd.value()); // crée les bindings
        }

        return model;
    }
}