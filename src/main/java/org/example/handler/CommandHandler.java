package org.example.handler;

import org.example.server.ChatServer;
import org.example.server.UserThread;


public class CommandHandler {


    private final ChatServer server;
    boolean commandPermission;

    public CommandHandler(ChatServer server) {
        this.server = server;
    }

    public boolean handle(String message, UserThread senderThread, boolean isAdmin) {
        if (!message.startsWith("/")) return false;

        String[] parts = message.split(" ");
        String command = parts[0].substring(1);

        switch (command) {
            case "help" -> senderThread.sendMessage("List of commands: ...");
            case "users" -> senderThread.sendMessage(server.getUserNames().toString());
            case "clear" -> {
                if (isAdmin) {
                    server.broadcastClear();
                } else {
                    senderThread.sendMessage("No permission: admin only");
                }
            }
            case "stats" -> {
                if (isAdmin) {
                    senderThread.sendMessage("Total messages: " + server.getMessageCount());
                }
                else {
                    senderThread.sendMessage("No permission: admin only");
                }
            }

            default -> senderThread.sendMessage("Unknown command: " + command);

        }
        return true;
    }
}
