package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

public class ErrorMessage extends Message {
    private String message;

    public ErrorMessage(String message) {
        this.message = message;
    }

    public String getType() { return "error"; }
    public String getMessage() { return message; }
}