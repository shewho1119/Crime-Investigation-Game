package nz.ac.auckland.se206.controllers;

public class ChatMessageData {
  private String message;
    private boolean isUser;

    public ChatMessageData(String message, boolean isUser) {
        this.message = message;
        this.isUser = isUser;
    }

    public String getMessage() {
        return message;
    }

    public boolean isUser() {
        return isUser;
    }
}
