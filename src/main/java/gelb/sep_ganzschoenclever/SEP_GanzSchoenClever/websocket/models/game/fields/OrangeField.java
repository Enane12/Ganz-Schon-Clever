package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.fields;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.Bonus;

import java.util.ArrayList;

public class OrangeField {
    private int filledFields = 0;
    private int score = 0;
    private final ArrayList<Integer> values;
    private final ArrayList<Bonus> bonuses;

    public OrangeField() {
        values = new ArrayList<>();
        bonuses = new ArrayList<>();
    }

    public void addValue(Integer value) {
        int modifiedValue = value;
        filledFields++;

        switch (filledFields) {
            case 3:
                bonuses.add(Bonus.RETHROW);
                break;

            case 5:
                bonuses.add(Bonus.YELLOW_CROSS);
                break;

            case 6:
                bonuses.add(Bonus.PLUS_ONE);
                break;

            case 8:
                bonuses.add(Bonus.FOX);
                break;

            case 10:
                bonuses.add(Bonus.PURPLE_SIX);
                break;

            case 4, 7, 9:
                modifiedValue = value * 2;
                break;

            case 11:
                modifiedValue = value * 3;
                break;
        }
        values.add(modifiedValue);
        updateScore();
    }

    public Integer updateScore() {
        Integer sum = 0;

        for(Integer e: values) {
            sum += e;
        }
        score = sum;
        return score;
    }

    public Integer getScore() { return score; }

    public ArrayList<Bonus> getBonuses() { return bonuses; }

    public String toJson() {

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(values);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize OrangeField to JSON", e);
        }
    }
}
