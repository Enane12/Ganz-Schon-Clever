package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.fields.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ScoreCard_old {
    private ArrayList<Die> pickedDices;
    private HashMap<Die, Object> fieldMap;

    private YellowField_old yellowField;
    private BlueField blueField;
    private GreenField greenField;
    private OrangeField orangeField;
    private PurpleField purpleField;

    public ScoreCard_old() {
        pickedDices = new ArrayList<>();
        fieldMap = new HashMap<>();

        yellowField = new YellowField_old();
        blueField = new BlueField();
        greenField = new GreenField();
        orangeField = new OrangeField();
        purpleField = new PurpleField();

        // Map each dice to its corresponding field
        fieldMap.put(Die.YELLOW, yellowField);
        fieldMap.put(Die.BLUE, blueField);
        fieldMap.put(Die.GREEN, greenField);
        fieldMap.put(Die.ORANGE, orangeField);
        fieldMap.put(Die.PURPLE, purpleField);

        // Associate the white dice with all fields
        fieldMap.put(Die.WHITE, null); // Special case
    }

    public void pickDie(Die die) {
        if (die.isPicked()) {
            throw new IllegalArgumentException("This die is already picked.");
        }

        die.setPicked(true);
        pickedDices.add(die);
    }

    public List<int[]> getAvailableFields(Die die) {
        if (!fieldMap.containsKey(die)) {
            throw new IllegalArgumentException("Invalid die: No field associated.");
        }

        if (die == Die.WHITE) {
            // The white die can be used in any field
            List<int[]> availablePositions = new ArrayList<>();
            availablePositions.addAll(yellowField.getAvailablePositionsForValue(die.getValue()));
            // For other fields like BlueField, GreenField, etc., add their logic if needed
            return availablePositions;
        }

        Object field = fieldMap.get(die);
        if (field instanceof YellowField_old) {
            return ((YellowField_old) field).getAvailablePositionsForValue(die.getValue());
        }
        return new ArrayList<>();
    }

    public boolean useDiceOnField(Die die, int row, int col) {
        if (!fieldMap.containsKey(die)) {
            throw new IllegalArgumentException("Invalid die: No field associated.");
        }

        if (die == Die.WHITE) {
            // Allow the white die to be used on any field
            boolean used = false;

            used |= yellowField.fillChosenPosition(row, col, die.getValue());
            return used;
        }

        Object field = fieldMap.get(die);
        if (field instanceof YellowField_old) {
            return ((YellowField_old) field).fillChosenPosition(row, col, die.getValue());
        }
        throw new IllegalArgumentException("This field does not support positional input.");
    }

    public void addValueToField(Die die, int value) {
        if (!fieldMap.containsKey(die)) {
            throw new IllegalArgumentException("Invalid die: No field associated.");
        }

        if (die == Die.WHITE) {
            // Allow the white die to be added to any field
            blueField.addCross(value);
            greenField.addValue(value);
            orangeField.addValue(value);
            purpleField.addValue(value);
            // YellowField is position-specific; no generic add.
            return;
        }

        Object field = fieldMap.get(die);
        if (field instanceof BlueField) {
            ((BlueField) field).addCross(value);
        } else if (field instanceof GreenField) {
            ((GreenField) field).addValue(value);
        } else if (field instanceof OrangeField) {
            ((OrangeField) field).addValue(value);
        } else if (field instanceof PurpleField) {
            ((PurpleField) field).addValue(value);
        } else {
            throw new IllegalArgumentException("This field does not support value input.");
        }
    }

    public int getTotalScore() {
        int total = 0;
        total += yellowField.getScore();
        total += blueField.getScore();
        total += greenField.getScore();
        total += orangeField.getScore();
        total += purpleField.getScore();
        return total;
    }

    public HashMap<Die, Object> getFieldMap() {
        return fieldMap;
    }
}
