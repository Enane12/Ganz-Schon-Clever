package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.fields;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.Bonus;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class GreenField {
    private int filledFields = 0;
    private int score = 0;
    private final List<Integer> values;
    private final List<Bonus> bonuses;

    // minimals values for case 1 - 11 (index 0 - 10)
    private static final int[] FIELD_MINIMUMS = {1, 2, 3, 4, 5, 1, 2, 3, 4, 5, 6};

    // values in star for 1 - 11 (index 0 - 10)
    private static final int[] FIELD_POINTS = {1, 3, 6, 10, 15, 21, 28, 36, 45, 55, 66};


    public GreenField() {
        values = new ArrayList<>();
        bonuses = new ArrayList<>();
    }


    public void addValue(Integer value) {
        if (filledFields >= 11) {
            throw new IllegalArgumentException("Maximal number of filled fields exceededs.");
        }

        // Retrieves the minimum value required for the current field
        int minRequired = FIELD_MINIMUMS[filledFields];
        if (value < minRequired) {
            throw new IllegalArgumentException("the value dice muss be minimal  " + minRequired +
                    " for this field " + (filledFields + 1) + ".");
        }

        values.add(value);
        filledFields++;

        //bonuses
        switch (filledFields) {
            case 4:
                bonuses.add(Bonus.PLUS_ONE);
                break;
            case 6:
                bonuses.add(Bonus.BLUE_CROSS);
                break;
            case 7:
                bonuses.add(Bonus.FOX);
                break;
            case 9:
                bonuses.add(Bonus.PURPLE_SIX);
                break;
            case 10:
                bonuses.add(Bonus.RETHROW);
                break;
            default:
                // no modification for another fields
                break;
        }
    }

    // Calculates and updates the total score based on the last field completed.

    public Integer updateScore() {
        if (filledFields == 0) {
            score = 0;
        } else {
            score = FIELD_POINTS[filledFields - 1];
        }
        //@return The total score based on the last field marked
        return score;
    }


    public Integer getScore() {
        return updateScore() ;
    }


    public List<Integer> getValues() {
        return Collections.unmodifiableList(values);
    }


    public List<Bonus> getBonuses() {
        return Collections.unmodifiableList(bonuses);
    }

    public String toJson() {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(values);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize GreenField to JSON", e);
        }
    }
}
