package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.fields;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.Bonus;

import java.util.ArrayList;
import java.util.HashMap;

public class BlueField {
    private int filledFields;
    private int score;
    private final HashMap<Integer, Boolean> values;
    private final ArrayList<Bonus> bonuses;
    private final HashMap<Integer, Boolean> cols;
    private final HashMap<Integer, Boolean> rows;

    /*

    Layout:
    | 1 |  2 |  3 |  4 |
    | 5 |  6 |  7 |  8 |
    | 9 | 10 | 11 | 12 |

    the Hashmap values represents this layout
     */

    public BlueField() {
        filledFields = 0;
        score = 0;
        bonuses = new ArrayList<>();
        values = new HashMap<>();

        rows = new HashMap<>();
        for (int i = 0; i < 3; i++) {
            rows.put(i, false);
        }

        cols = new HashMap<>();
        for (int i = 0; i < 4; i++) {
            cols.put(i, false);
        }

        values.put(1, true);
        for (int i = 2; i <= 12; i++) {
            values.put(i, false);
        }
    }

    public void addCross(Integer value) {

        filledFields++;
        values.replace(value, true);
       /* checkRows();
        checkCols();*/
    }

    private void checkRow(Integer row) {
        // check if the given row has already been checked before in order not to duplicate bonuses
        if(rows.get(row)) return;

        // temporary assignment
        rows.replace(row, true);

        // for the row given check if its fields are crossed
        switch (row) {
            case 0:
                for (int i = 2; i <= 4; i++) {
                    if (!values.get(i)) {
                        rows.replace(row, false);
                        return;
                    }
                }
                break;

            case 1:
                for (int i = 5; i <= 8; i++) {
                    if (!values.get(i)) {
                        rows.replace(row, false);
                        return;
                    }
                }
                break;

            case 2:
                for (int i = 9; i <= 12; i++) {
                    if (!values.get(i)) {
                        rows.replace(row, false);
                        return;
                    }
                }
                break;
        }

        // if all the fields of the given row are indeed crossed then add the corresponding bonuses
        if (rows.get(row)) {
            switch (row) {
                case 0:
                    bonuses.add(Bonus.ORANGE_FIVE);
                    break;

                case 1:
                    bonuses.add(Bonus.YELLOW_CROSS);
                    break;

                case 2:
                    bonuses.add(Bonus.FOX);
                    break;
            }
        }
    }

    /*private void checkCol(Integer col) {
        // check if the given column has already been checked before in order not to duplicate bonuses
        if(cols.get(col)) return;

        // temporary assignment
        cols.replace(col, true);

        // for the column given check if its fields are crossed
        for (int i = col; i <= cols.size(); i += 4) {
            if (!values.get(i)){
                cols.replace(col, false);
                return;
            }
        }

        // if all the fields of the given column are indeed crossed then add the corresponding bonuses
        if (cols.get(col)){
            switch (col) {
                case 0:
                    bonuses.add(Bonus.RETHROW);
                    break;

                case 1:
                    bonuses.add(Bonus.GREEN_CROSS);
                    break;

                case 2:
                    bonuses.add(Bonus.PURPLE_SIX);
                    break;

                case 3:
                    bonuses.add(Bonus.PLUS_ONE);
                    break;
            }
        }
    }

    // checks all rows
    public void checkRows() {
        for (int i = 0; i < 3; i++) {
            checkRow(i);
        }
    }

    // checks all columns
    public void checkCols() {
        for (int i = 0; i < 4; i++) {
            checkCol(i);
        }
    }*/

    public ArrayList<Bonus> getBonuses() { return bonuses; }

    public int getScore() {
        switch (filledFields) {
            case 1:
                score = 1;
                break;
            case 2:
                score = 2;
                break;
            case 3:
                score = 4;
                break;
            case 4:
                score = 7;
                break;
            case 5:
                score = 11;
                break;
            case 6:
                score = 16;
                break;
            case 7:
                score = 22;
                break;
            case 8:
                score = 29;
                break;
            case 9:
                score = 37;
                break;
            case 10:
                score = 46;
                break;
            case 11:
                score = 56;
                break;
        }
        return score;
    }

    public String toJson() {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(values);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize BlueField to JSON", e);
        }
    }
}
