package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.fields;

import com.fasterxml.jackson.databind.ObjectMapper;
import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.Bonus;

import java.util.*;

public class YellowField {
    private int score;
    private final Set<Bonus> bonuses;

    // the values will be represented as booleans.
    private ArrayList<Boolean> values;

    // the fieldmap will map the name of each single field to the index of values, for example left three = lth, left six = ls and so on.
    private final Map<String, Integer> fieldMap;

    public YellowField() {
        score = 0;
        bonuses = new HashSet<>();
        values = new ArrayList<>();

        for (int i = 0; i < 12; i++) {
            values.add(false);
        }

        fieldMap = new HashMap<>();
        fieldMap.put("lth", 0);
        fieldMap.put("ls", 1);
        fieldMap.put("lf", 2);

        fieldMap.put("lt", 3);
        fieldMap.put("ro", 4);
        fieldMap.put("rf", 5);

        fieldMap.put("lo", 6);
        fieldMap.put("rt", 7);
        fieldMap.put("rfo", 8);

        fieldMap.put("rth", 9);
        fieldMap.put("lfo", 10);
        fieldMap.put("rs", 11);
    }

    public boolean addCross(String position) {

        if(!fieldMap.containsKey(position))
            return false;

        if (values.get(fieldMap.get("lth")) && values.get(fieldMap.get("ls")) && values.get(fieldMap.get("lf")))
            bonuses.add(Bonus.BLUE_CROSS);

        if(values.get(fieldMap.get("lt")) && values.get(fieldMap.get("ro")) && values.get(fieldMap.get("rf")))
            bonuses.add(Bonus.ORANGE_FOUR);

        if(values.get(fieldMap.get("lo")) && values.get(fieldMap.get("rt")) && values.get(fieldMap.get("rfo")))
            bonuses.add(Bonus.GREEN_CROSS);

        if(values.get(fieldMap.get("rth")) && values.get(fieldMap.get("lfo")) && values.get(fieldMap.get("rs")))
            bonuses.add(Bonus.FOX);

        if (values.get(fieldMap.get("lth")) && values.get(fieldMap.get("ro")) && values.get(fieldMap.get("rt")) && values.get(fieldMap.get("rs")))
            bonuses.add(Bonus.PLUS_ONE);

        if(values.get(fieldMap.get(position)))
            return false;

        values.set(fieldMap.get(position), true);
        calculateScore();
        return true;
    }

    public void  calculateScore() {
        int temp = 0;

        if(values.get(fieldMap.get("lth")) &&values.get( fieldMap.get("lt") )&&values.get( fieldMap.get("lo")))
            temp += 10;

        if(values.get(fieldMap.get("ls") )&&values.get( fieldMap.get("ro") )&&values.get( fieldMap.get("rth")))
            temp += 14;

        if (values.get(fieldMap.get("lf") )&&values.get( fieldMap.get("rt") )&&values.get( fieldMap.get("lfo")))
            temp += 16;

        if (values.get(fieldMap.get("rf") )&&values.get( fieldMap.get("rfo")) &&values.get( fieldMap.get("rs")))
            temp += 20;

        score = temp;

    }
    public int getScore() {
        return score;
    }
    public Set<Bonus> getBonuses() { return bonuses; }

    public ArrayList<Boolean> getValues() { return values; }

    public String toJson() {
        Map<String, Boolean> fieldStates = new HashMap<>();

        for (Map.Entry<String, Integer> entry: fieldMap.entrySet()) {
            String fieldName = entry.getKey();
            int index = entry.getValue();
            fieldStates.put(fieldName, values.get(index));
        }

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(fieldStates);
        }
        catch (Exception e) {
            throw new RuntimeException("Failed to serialize YellowField to JSON", e);
        }

    }

}
