package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SelectionTest {
    private Selection selection;

    @BeforeEach
    public void beforeEach() {
        selection = new Selection();
    }

    @Test
    public void testEmptyConstructor() {
        assertEquals(0, selection.getColumn(), "Column should be initialized to 0");
        assertEquals(0, selection.getRow(), "Row should be initialized to 0");
    }

    @Test
    public void testPopulatedConstructor() {
        Selection populatedSelection = new Selection(5, 15);

        assertEquals(5, populatedSelection.getColumn(), "Column should be initialized to 5");
        assertEquals(15, populatedSelection.getRow(), "Row should be initialized to 15");
    }

    @Nested
    class GetterAndSetterTests {
        @Test
        public void testGetSetColumn() {
            selection.setColumn(15);
            assertEquals(15, selection.getColumn(), "Column should be updated to 15");

            selection.setColumn(20);
            assertEquals(20, selection.getColumn(), "Column should be updated to 20");

        }

        @Test
        public void testGetSetRow() {
            selection.setRow(20);
            assertEquals(20, selection.getRow(), "Row should be updated to 20");

            selection.setRow(15);
            assertEquals(15, selection.getRow(), "Row should be updated to 15");
        }
    }
}
