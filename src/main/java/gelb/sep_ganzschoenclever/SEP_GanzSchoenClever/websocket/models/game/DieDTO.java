package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.game;

public class DieDTO {

    private String color;
    private int value;
    private boolean picked;
    private boolean selected;

    public DieDTO() {}

    public DieDTO(String color, int value, boolean picked, boolean selected) {
        this.color = color;
        this.value = value;
        this.picked = picked;
        this.selected = selected;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public boolean isPicked() {
        return picked;
    }

    public void setPicked(boolean picked) {
        this.picked = picked;
    }

    public boolean isSelected() { return selected; }

    public void setSelected(boolean selected) { this.selected = selected; }
}

