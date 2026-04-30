package org.example.server;


import org.example.auth.AuthService;
import org.example.db.DbManager;
import org.example.db.UserRepository;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class ChatServer {


    //TODO LOGGER
    //private static final Logger log = (Logger) LoggerFactory.getLogger(ChatServer.class);

    private final int port;
    private final Set<String> userNames = ConcurrentHashMap.newKeySet();
    private final Set<UserThread> userThreads = ConcurrentHashMap.newKeySet();
    private final AtomicInteger messageCount = new AtomicInteger(0);

    // DB
    private final DbManager databaseManager = new DbManager();
    private final UserRepository userRepository = new UserRepository(databaseManager);
    private final AuthService authService = new AuthService(userRepository);


    public ChatServer(int port) {
        this.port = port;
    }

    public void execute() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println("Chat Server is listening on port " + port);

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("New user connected");

                UserThread newUser = new UserThread(socket, this, authService);
                userThreads.add(newUser);
                newUser.start();
            }

        } catch (IOException ex) {
            System.out.println("Error in the server: " + ex.getMessage());
//            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {

        if (args.length < 1) {
            System.out.println("Syntax: java ChatServer <port-number>");
            System.exit(0);
        }

        int port = Integer.parseInt(args[0]);

        ChatServer server = new ChatServer(port);
        server.execute();
    }

    public void broadcast(String message, UserThread excludeUser) {
        for (UserThread aUser : userThreads) {
            if (aUser != excludeUser) {
                aUser.sendMessage(message);
            }
        }
    }

    void addUserName(String userName) {
        userNames.add(userName);
    }

    void removeUser(String userName, UserThread aUser) {
        boolean removed = userNames.remove(userName);
        if (removed) {
            userThreads.remove(aUser);
            System.out.println("The user " + userName + " quitted");
        }
    }

    public Set<String> getUserNames() {
        return this.userNames;
    }
    /**
     * Returns true if there are other users connected (not count the currently connected user)
     */

    boolean hasUsers() {
        return !this.userNames.isEmpty();
    }

    public void broadcastClear() {
        for (UserThread user : userThreads) {
            user.clearScreen();
        }
    }

    public void incrementMessageCount() {
        messageCount.incrementAndGet();
    }

    public int getMessageCount() {
        return messageCount.get();
    }
}
