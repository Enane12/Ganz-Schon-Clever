package gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.responses;

import gelb.sep_ganzschoenclever.SEP_GanzSchoenClever.websocket.models.messages.Message;

public class ChatFromServer extends Message {
    private final String chatContent;
    private final String username;

    public ChatFromServer (String username, String chatContent) {
        this.username = username;
        this.chatContent = chatContent;
    }

    public String getType() { return "ChatFromServer"; }

    public String getChatContent() { return chatContent; }
    public String getUsername() { return this.username; }
}
