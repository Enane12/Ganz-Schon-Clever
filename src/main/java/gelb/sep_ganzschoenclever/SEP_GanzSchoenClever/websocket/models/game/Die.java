package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game;

import java.util.Random;

public enum Die {
    BLUE, GREEN, ORANGE, PURPLE, YELLOW, WHITE;

    private static final Random RANDOM = new Random();
    private int value;
    private boolean picked = false;
    private boolean selected = false;

    public void rollDie() {
        value = RANDOM.nextInt(6) + 1;
    }

    public int getValue() { return value; }

    public boolean isPicked() {
        return picked;
    }

    public boolean isSelected() { return selected; }

    public void setPicked(boolean picked) {
        this.picked = picked;
    }

    public void setSelected(boolean selected) { this.selected = selected; }

    public DieDTO toDTO() {
        return new DieDTO(this.name(), this.value, this.picked, this.selected);
    }

    public static Die fromDTO(DieDTO dto) {
        return Die.valueOf(dto.getColor()); // Convert string color to Die enum
    }
}
