package model;

import persistence.annotations.JsonDeserializable;
import persistence.annotations.JsonSerializable;

/**
 * The positon of the caret on the screen
 */
public class Selection {
    int column;
    int row;

    public Selection() {
        this(0, 0);
    }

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
    @JsonSerializable(key = "column")
    public int getColumn() {
        return column;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Sets the column of the caret
     */
    @JsonDeserializable(key = "column")
    public void setColumn(int column) {
        EventLog.getInstance().logEvent(new Event("Set selection column to " + column));

        this.column = column;
    }

    /**
     * EFFECTS: Gets the row of the caret
     */
    @JsonSerializable(key = "row")
    public int getRow() {
        return row;
    }

    /**
     * MODIFIES: this
     * EFFECTS: Sets the row of the caret
     */
    @JsonDeserializable(key = "row")
    public void setRow(int row) {
        EventLog.getInstance().logEvent(new Event("Set selection row to " + row));

        this.row = row;
    }
}
