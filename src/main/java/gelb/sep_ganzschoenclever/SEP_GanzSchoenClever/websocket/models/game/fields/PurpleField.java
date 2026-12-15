package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.fields;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.Bonus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PurpleField {
    private int filledFields = 0;
    private int score = 0;
    private final ArrayList<Integer> values;
    private final ArrayList<Bonus> bonuses;

    public PurpleField() {
        values = new ArrayList<>();
        bonuses = new ArrayList<>();
    }

    public void addValue(Integer value) {
        if (filledFields >= 11) {
            throw new IllegalArgumentException("Maximal number of filled fields exceededs.");
        }

        //check that the new value upper that the old value
        if (!values.isEmpty()) {
            Integer lastValue = values.get(values.size() - 1);
            if (lastValue != 6 && value <= lastValue) {
                throw new IllegalArgumentException("the value muss be upper that the old value.");
            }
        }

        filledFields++;

        switch (filledFields) {
            case 3:
                bonuses.add(Bonus.RETHROW);
                break;

            case 4:
                bonuses.add(Bonus.BLUE_CROSS);
                break;

            case 5:
                bonuses.add(Bonus.PLUS_ONE);
                break;

            case 6:
                bonuses.add(Bonus.YELLOW_CROSS);
                break;

            case 7:
                bonuses.add(Bonus.FOX);
                break;

            case 8:
                bonuses.add(Bonus.RETHROW);
                break;

            case 9:
                bonuses.add(Bonus.GREEN_CROSS);
                break;

            case 10:
                bonuses.add(Bonus.ORANGE_SIX);
                break;

            case 11:
                bonuses.add(Bonus.PLUS_ONE);
                break;

            default:
                // for case 1 and 2
                break;
        }

        values.add(value);
    }


    public Integer updateScore() {
        Integer sum = 0;

        for (Integer e : values) {
            sum += e;
        }
        score = sum;
        return score;
    }


    public Integer getScore() {
        return updateScore();
    }


    public ArrayList<Bonus> getBonuses() {
        return bonuses;
    }

    public String toJson() {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(values);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize PurpleField to JSON", e);
        }
    }
}
