package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.util;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game.Die;

import java.util.ArrayList;

public class DiceUtil {

    private ArrayList<Die> dice;

    private ArrayList<Die> pickedDice;

    private ArrayList<Die> unpickedDice;

    private ArrayList<Die> selectedDice;

    public DiceUtil() {}

    public ArrayList<Die> filterPicked(ArrayList<Die> dice) {

        for (Die die: dice) {
            if (die.isPicked()) {
                pickedDice.add(die);
            }
        }
        return pickedDice;
    }

    public ArrayList<Die> filterUnPicked(ArrayList<Die> dice) {

        for (Die die: dice) {
            if (!die.isPicked()) {
                unpickedDice.add(die);
            }
        }

        return unpickedDice;
    }
}
