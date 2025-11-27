package excel.model.manager;

import excel.model.SpreadsheetCellModel;

public class HistoryEntry {
    private final SpreadsheetCellModel stateBefore; // État avant la modification
    private final SpreadsheetCellModel stateAfter; // État après la modification
    private HistoryEntry prev; // Entrée précédente dans l'historique
    private HistoryEntry next; // Entrée suivante dans l'historique


    // Constructeur qui initialise les deux états : avant et après
    public HistoryEntry(SpreadsheetCellModel stateBefore, SpreadsheetCellModel stateAfter) {
        this.stateBefore = stateBefore;
        this.stateAfter = stateAfter;
    }


    public SpreadsheetCellModel getStateBefore() { return stateBefore; }

    public SpreadsheetCellModel getStateAfter() { return stateAfter; }

    public HistoryEntry getPrev() { return prev; }

    public HistoryEntry getNext() { return next; }

    public void setPrev(HistoryEntry prev) { this.prev = prev; }

    public void setNext(HistoryEntry next) { this.next = next; }
}
