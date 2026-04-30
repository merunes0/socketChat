package org.example.server;

import org.example.auth.AuthService;
import org.example.db.UserRecord;
import org.example.handler.CommandHandler;

import java.io.*;
import java.net.Socket;
import java.sql.SQLException;

public class UserThread extends Thread {

    private final Socket socket;
    private final ChatServer server;
    private PrintWriter writer;
    private final CommandHandler commandHandler;
    private final AuthService authService;
    private BufferedReader reader;


    public UserThread(Socket socket, ChatServer chatServer, AuthService authService) {
        this.socket = socket;
        this.server = chatServer;
        this.commandHandler = new CommandHandler(chatServer);
        this.authService = authService;

    }


    public void run() {

        try {
            InputStream input = socket.getInputStream();
            reader = new BufferedReader(new InputStreamReader(input));

            OutputStream output = socket.getOutputStream();
            writer = new PrintWriter(output, true);

            printUsers();

            UserRecord user = authenticate();
            String userName = user.username();
            boolean isAdmin = user.role().equals("ADMIN");

            String serverMessage = "New user connected: " + userName;
            server.broadcast(serverMessage, this);

            String clientMessage;

            while ((clientMessage = reader.readLine()) != null) {
                if (!commandHandler.handle(clientMessage, UserThread.this, isAdmin)) {
                    serverMessage = "[" + userName + "]: " + clientMessage;
                    server.broadcast(serverMessage, this);
                    server.incrementMessageCount(); // +1 только за реальные сообщения

                }
            }


            String serverMessage2 = userName + " has quitted.";
            server.removeUser(userName, this);
            server.broadcast(serverMessage2, this);
            socket.close();

            serverMessage = userName + " has quitted.";
            server.broadcast(serverMessage, this);

        } catch (IOException ex) {
            System.out.println("Error in UserThread: " + ex.getMessage());
//            ex.printStackTrace();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void printUsers() {
        if(server.hasUsers()) {
            writer.println("Connected users: " + server.getUserNames());
        }
        else {
            writer.println("No other users connected");
        }
    }

    public void sendMessage(String message){
        writer.println(message);
    }

    void clearScreen() {
        writer.println("\033[2J\033[H");
    }

    private UserRecord authenticate() throws IOException, SQLException {
        while (true) {
            writer.println("1 - login, 2 - register");
            String choice = reader.readLine();

            writer.println("Enter username: ");
            String username = reader.readLine();

            writer.println("Enter password: ");
            String password = reader.readLine();

            if (choice.equals("1")) {
                UserRecord user = authService.login(username, password);
                if (user != null) {
                    writer.println("Welcome, " + username + "!");
                    return user;
                } else {
                    writer.println("Wrong username or password, try again");
                }
            } else if (choice.equals("2")) {
                boolean registered = authService.register(username, password);
                if (registered) {
                    writer.println("Registered successfully, welcome " + username + "!");
                    return authService.login(username, password);
                } else {
                    writer.println("Username already taken, try again");
                }
            }
        }
    }
}


