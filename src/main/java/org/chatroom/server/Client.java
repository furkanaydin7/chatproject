package org.chatroom.server;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * This class represents a client, from the perspective of the server. A client
 * is a user with a currently valid token. We record here the username, the token
 * and an array of messages that need to be sent to the user.
 */
/**
 * Teile dieses Codes wurden aus dem chat-server Repository "https://gitlab.fhnw.ch/bradley.richards/chat-server.git" verwendet
 * und auf das Projekt angepasst.
 */
public class Client {
    private static final Logger logger = Logger.getLogger("");
    private static final ArrayList<Client> clients = new ArrayList<>();

    private final String username;
    private final String token;
    private final List<Message> messages = new ArrayList<>();
    private Instant lastUsage = Instant.now();

    // Nachrichtendatensatz: enthält Chatroom, Absender und Nachrichtentext
    private record Message(String chatroom, String username, String message) {}

    // Fügt einen neuen Client der Liste aktiver Clients hinzu
    public static void add(String username, String token) {
        synchronized (clients) {
            clients.add(new Client(username, token));
        }
    }

    // Entfernt einen Client aus der Liste
    public static void remove(String token) {
        synchronized (clients) {
            clients.removeIf(c -> c.token.equals(token));
        }
    }

    // Sucht und gibt einen Client anhand des Benutzernamens zurück
    public static Client findByUsername(String username) {
        synchronized (clients) {
            for (Client c : clients) {
                if (c.username.equals(username)) return c;
            }
        }
        return null;
    }

    // Sucht und gibt einen Client anhand des Tokens zurück
    public static Client findByToken(String token) {
        synchronized (clients) {
            for (Client c : clients) {
                if (c.token.equals(token)) return c;
            }
        }
        return null;
    }

    // Bereinigt inaktive Clients (nicht genutzt innerhalb der letzten Stunde)
    public static void cleanupClients() {
        synchronized (clients) {
            Instant expiry = Instant.now().minusSeconds(3600); // Expiry one hour
            logger.fine("Cleanup clients: " + clients.size() + " clients registered");
            clients.removeIf( c -> c.lastUsage.isBefore(expiry));
            logger.fine("Cleanup clients: " + clients.size() + " clients registered");
        }
    }

    // Gibt eine Liste aller Client-Benutzernamen zurück
    public static List<String> listClients() {
        return clients.stream().map( c -> c.username ).collect(Collectors.toList());
    }

    public Client(String username, String token) {
        this.username = username;
        this.token = token;
    }

    public String getName() {
        return username;
    }

    public String getToken() {
        return token;
    }

    public Instant getLastUsage() {
        return lastUsage;
    }

    // Aktualisiert den Zeitpunkt der letzten Nutzung
    private void updateLastUsage() {
        this.lastUsage = Instant.now();
    }

    // Sendet eine Nachricht an diesen Client
    public void send(String chatroom, String username, String message) {
        synchronized (messages) {
            messages.add(new Message(chatroom, username, message));
        }
    }

    // Ruft alle Nachrichten für diesen Client ab und löscht die Liste danach
    public JSONArray getMessages() {
        JSONArray jsonMessages = new JSONArray();
        synchronized (messages) {
            for (Message msg : messages) {
                JSONObject jsonMsg = (new JSONObject())
                        .put("username", msg.username)
                        .put("message", msg.message);
                if (msg.chatroom != null) { // Chatroom-Nachrichten hinzufügen
                    jsonMsg.put("chatroom", msg.chatroom);
                }
                jsonMessages.put(jsonMsg);
            }
            messages.clear();
        }
        updateLastUsage();
        return jsonMessages;
    }
}
