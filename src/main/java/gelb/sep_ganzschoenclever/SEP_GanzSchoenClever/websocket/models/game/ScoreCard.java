package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.fields.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ScoreCard {
    private int rounds;
    private int amountRethrows;
    private int amountPlusOnes;

    private final ArrayList<Die> pickedDice;

    private final YellowField yellowField;
    private final BlueField blueField;
    private final GreenField greenField;
    private final OrangeField orangeField;
    private final PurpleField purpleField;

    public ScoreCard() {
        rounds = 1;
        pickedDice = new ArrayList<>();

        yellowField = new YellowField();
        blueField = new BlueField();
        greenField = new GreenField();
        orangeField = new OrangeField();
        purpleField = new PurpleField();
    }

    public int getRounds() { return rounds; }
    public void incrementRounds() { rounds++; }
    public void resetRounds() { rounds = 0; }

    public int getAmountRethrows() { return amountRethrows; }
    public void incrementRethrows() { amountRethrows++; }
    public void resetAmountRethrows() { amountRethrows = 0; }

    public int getAmountPlusOnes() { return amountPlusOnes; }
    public void incrementAmountPlusOnes() { amountPlusOnes++; }
    public void resetAmountPlusOnes() { amountPlusOnes = 0; }

    public ArrayList<Die> getPickedDice() { return pickedDice; }

    public void resetDice() { pickedDice.clear(); }

    public boolean pickDie(Die die) {
        if (pickedDice.size() == 3 || pickedDice.contains(die)) {
            return false;
        }
        pickedDice.add(die);
        return true;
    }

    public YellowField getYellowField() { return this.yellowField; }
    public BlueField getBlueField() { return this.blueField; }
    public GreenField getGreenField() { return this.greenField; }
    public OrangeField getOrangeField() { return this.orangeField; }
    public PurpleField getPurpleField() { return this.purpleField; }

    public String toJson() {
        Map<String, Object> JsonScoreCard = new HashMap<>();

        JsonScoreCard.put("yellowField", yellowField.toJson());
        JsonScoreCard.put("blueField", blueField.toJson());
        JsonScoreCard.put("greenField", greenField.toJson());
        JsonScoreCard.put("orangeField", orangeField.toJson());
        JsonScoreCard.put("purpleField", purpleField.toJson());

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(JsonScoreCard);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize ScoreCard to JSON", e);
        }
    }
    public int getTotalScore() {
        int yellowScore = yellowField.getScore();
        int blueScore = blueField.getScore();
        int greenScore = greenField.getScore();
        int orangeScore = orangeField.getScore();
        int purpleScore = purpleField.getScore();

        System.out.println("Score Breakdown:");
        System.out.println("Yellow: " + yellowScore);
        System.out.println("Blue: " + blueScore);
        System.out.println("Green: " + greenScore);
        System.out.println("Orange: " + orangeScore);
        System.out.println("Purple: " + purpleScore);
        return yellowField.getScore() + blueField.getScore() + greenField.getScore() + orangeField.getScore() + purpleField.getScore();
    }
}
