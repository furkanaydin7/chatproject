package org.chatroom.server;

import com.sun.net.httpserver.HttpServer;
import org.chatroom.server.handlers.ChatHandler;
import org.chatroom.server.handlers.PingHandler;
import org.chatroom.server.handlers.UserHandler;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Teile dieses Codes wurden aus dem chat-server Repository "https://gitlab.fhnw.ch/bradley.richards/chat-server.git" verwendet
 * und auf das Projekt angepasst.
 */
public class Server {
    private static final Logger logger = Logger.getLogger("");
    private static int port = 50001;
    private static final List<Chatroom> chatrooms = new ArrayList<>();


    public static void main(String[] args) {
        // Setup logging, including a file handler
        setupLogging();

        try {
            // Read command-line parameter, if present
            if (args.length > 0) {
                logger.info("Process command-line parameter");
                int intValue = Integer.parseInt(args[0]);
                if (intValue > 0 && intValue < 65536) port = intValue;
            }
            logger.info("Port is " + port);

            // Start the clean-up thread: periodically delete accounts and chatrooms
            CleanupThread ct = new CleanupThread();
            ct.start();

            // Create the server and all valid mappings
            HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
            server.createContext("/ping", new PingHandler()); // ping with (POST) and without (GET) a token
            server.createContext("/chat", new ChatHandler()); // send and receive messages
            server.createContext("/user", new UserHandler()); // user online
            server.createContext("/chatroom", new ChatHandler()); // Chatroom-Operationen


            // If desired, use multiple threads for processing (here, with 4 threads)
            server.setExecutor(Executors.newFixedThreadPool(4));

            // Start the server
            server.start();
        } catch (IOException e) {
            logger.info(e.toString());
        }
    }

    private static void setupLogging() {
        logger.setLevel(Level.FINE);
        logger.getHandlers()[0].setLevel(Level.INFO); // Standard (console) handler
        try {
            FileHandler fh = new FileHandler("%h/ChatroomServer_%u_%g.log", 10000000, 2);
            fh.setFormatter(new SimpleFormatter());
            fh.setLevel(Level.FINE);
            logger.addHandler(fh);
        } catch (Exception e) {
            logger.severe("Unable to create file handler for logging: " + e);
            throw new RuntimeException("Unable to initialize log files: " + e);
        }
    }
    public static void addChatroom(Chatroom chatroom) {
        chatrooms.add(chatroom);
    }

    public static Chatroom findChatroom(String name) {
        synchronized (chatrooms) {
            for (Chatroom chatroom : chatrooms) {
                if (chatroom.getName().equalsIgnoreCase(name)) {
                    return chatroom;
                }
            }
        }
        return null;
    }

    public static List<Chatroom> getChatrooms() {
        return chatrooms;
    }

    public static List<String> listChatrooms() {
        List<String> chatroomNames = new ArrayList<>();
        for (Chatroom chatroom : chatrooms) {
            chatroomNames.add(chatroom.getName());
        }
        return chatroomNames;
    }

    public static void removeChatroom(Chatroom chatroom) {
        synchronized (chatrooms) {
            if (chatrooms.contains(chatroom)) {
                chatroom.getMembers().clear();
                chatrooms.remove(chatroom);
                System.out.println("Chatroom removed: " + chatroom.getName());
            } else {
                System.out.println("Chatroom not found: " + chatroom.getName());
            }
        }
    }

}
