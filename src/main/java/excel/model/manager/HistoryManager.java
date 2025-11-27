package excel.model.manager;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Encapsule la pile d'Undo/Redo et expose deux flags bindables.
 */
public class HistoryManager {

    private final Deque<HistoryEntry> undoStack = new ArrayDeque<>();
    private final Deque<HistoryEntry> redoStack = new ArrayDeque<>();

    private final BooleanProperty canUndo = new SimpleBooleanProperty(false);
    private final BooleanProperty canRedo = new SimpleBooleanProperty(false);

    public BooleanProperty canUndoProperty() { return canUndo; }
    public BooleanProperty canRedoProperty() { return canRedo; }



    /** Enregistre une nouvelle modification. */
    public void push(HistoryEntry change) {
        if (change == null) return;
        undoStack.push(change);
        redoStack.clear();            // toute nouvelle action invalide le redo
        refreshFlags();
    }

    /** @return le dernier changement à ANNULER ou null si rien. */
    public HistoryEntry undo() {
        if (undoStack.isEmpty()) return null;
        HistoryEntry change = undoStack.pop();
        redoStack.push(change);
        refreshFlags();
        return change;
    }

    /** @return le prochain changement à RÉ-APPLIQUER ou null si rien. */
    public HistoryEntry redo() {
        if (redoStack.isEmpty()) return null;
        HistoryEntry change = redoStack.pop();
        undoStack.push(change);
        refreshFlags();
        return change;
    }

    /** Vide tout l’historique */
    public void clear() {
        undoStack.clear();
        redoStack.clear();
        refreshFlags();
    }


    private void refreshFlags() {
        canUndo.set(!undoStack.isEmpty());
        canRedo.set(!redoStack.isEmpty());
    }
}
