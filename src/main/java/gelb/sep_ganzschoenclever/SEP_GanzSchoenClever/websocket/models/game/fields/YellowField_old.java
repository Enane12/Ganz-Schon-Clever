package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.fields;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.Bonus;

import java.util.ArrayList;
import java.util.List;


public class YellowField_old {

    /**
     * A list of bonuses that might be unlocked when certain conditions are met.
     */
    private final ArrayList<Bonus> bonuses;

    /**
     * A 4x4 grid representing the numeric values required to fill each cell.
     * For example, if yellowValues[r][c] == 3, the player must use a die showing '3'
     * to fill that cell.
     */
    private final int[][] yellowValues = {
            {3, 6, 5, 7},
            {2, 1, 7, 5},
            {1, 7, 2, 5},
            {7, 3, 4, 6}
    };

    /**
     * A 4x4 boolean array that indicates if a cell is already checked (true) or not (false).
     *  - true means the cell is filled and no longer available
     *  - false means the cell is still available
     */
    private final boolean[][] checked = new boolean[4][4];

   
    public YellowField_old() {
        this.bonuses = new ArrayList<>();
        // For instance, mark (row=3, col=0) as checked
        checked[3][0] = true;

        // Mark (row=2, col=1)
        checked[2][1] = true;

        // Mark (row=1, col=2)
        checked[1][2] = true;

        // Mark (row=0, col=3)
        checked[0][3] = true;
    }

   
    public List<int[]> getAvailablePositionsForValue(int value) {
        List<int[]> availablePositions = new ArrayList<>();
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                // If the cell is not checked and its value matches 'value', it's available
                if (!checked[r][c] && yellowValues[r][c] == value) {
                    availablePositions.add(new int[] {r, c});
                }
            }
        }
        return availablePositions;
    }

    /**
     * fillChosenPosition(row, col, diceValue)
     * ---------------------------------------
     * Attempts to fill the cell at (row, col) if and only if it is available
     * for the given diceValue.
     * 
     * @param row       The row index chosen by the player.
     * @param col       The column index chosen by the player.
     * @param diceValue The value of the die the player wants to use.
     * @return true if the cell was successfully filled, false if it was invalid or not available.
     */
    public boolean fillChosenPosition(int row, int col, int diceValue) {
        // 1) Retrieve all available positions for 'diceValue'
        List<int[]> availablePositions = getAvailablePositionsForValue(diceValue);

        // 2) Check if (row, col) is present in that list
        boolean isValidChoice = false;
        for (int[] pos : availablePositions) {
            if (pos[0] == row && pos[1] == col) {
                isValidChoice = true;
                break;
            }
        }

        // 3) If it is valid, mark the cell as checked
        if (isValidChoice) {
            // Note: no "already checked" verification needed here,
            //       because we already know it's in the available list.
            checked[row][col] = true;
            return true;
        }

        // If not valid, return false
        return false;
    }

    
    public int getScore() {
        int total = 0;
        // Column 1
        if (checked[0][0] && checked[1][0] && checked[2][0] && checked[3][0]) {
            total += 10;
        }
        // Column 2
        if (checked[0][1] && checked[1][1] && checked[2][1] && checked[3][1]) {
            total += 14;
        }
        // Column 3
        if (checked[0][2] && checked[1][2] && checked[2][2] && checked[3][2]) {
            total += 16;
        }
        // Column 4
        if (checked[0][3] && checked[1][3] && checked[2][3] && checked[3][3]) {
            total += 20;
        }
        return total;
    }

   
    public void checkForBonus() {
        // Row 1 completion => add BLUE_CROSS bonus
        if (checked[0][0] && checked[0][1] && checked[0][2] && checked[0][3]) {
            bonuses.add(Bonus.BLUE_CROSS);
        }
        // Row 2 => add ORANGE_FOUR
        if (checked[1][0] && checked[1][1] && checked[1][2] && checked[1][3]) {
            bonuses.add(Bonus.ORANGE_FOUR);
        }
        // Row 3 => add GREEN_CROSS
        //  instead of [2][3], but we keep it as is.)
        if (checked[2][0] && checked[2][1] && checked[2][2] && checked[2][3]) {
            bonuses.add(Bonus.GREEN_CROSS);
        }
        // Row 4 => add FOX
        if (checked[3][0] && checked[3][1] && checked[3][2] && checked[3][3]) {
            bonuses.add(Bonus.FOX);
        }
        // Diagonal => add PLUS_ONE
        if (checked[0][0] && checked[1][1] && checked[2][2] && checked[3][3]) {
            bonuses.add(Bonus.PLUS_ONE);
        }
    }
}
