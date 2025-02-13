package model;

/**
 * The positon of the caret on the screen
 */
public class Selection {
    int column;
    int row;

    /**
     * EFFECTS: Construct a new Selection at a given position
     */
    public Selection(int column, int row) {
        this.column = column;
        this.row = row;
    }

    /**
     * EFFECTS: Gets the column of the caret
     */
    public int getColumn() {
        return column;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Sets the column of the caret
     */
    public void setColumn(int column) {
        this.column = column;
    }

    /**
     * EFFECTS: Gets the row of the caret
     */
    public int getRow() {
        return row;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Sets the row of the caret
     */
    public void setRow(int row) {
        this.row = row;
    }
}
