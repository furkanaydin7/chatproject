package org.chatroom.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import org.chatroom.server.Client;
import org.json.JSONArray;
import org.json.JSONObject;
import org.chatroom.server.Chatroom;
import org.chatroom.server.Server;

/**
 * Teile dieses Codes wurden aus dem chat-server Repository "https://gitlab.fhnw.ch/bradley.richards/chat-server.git" verwendet
 * und auf das Projekt angepasst.
 */
public class ChatHandler extends Handler {

    // Verarbeitet POST-Anfragen basierend auf dem Mapping
    @Override
    protected void handlePost(HttpExchange httpExchange, JSONObject JSONin, HandlerResponse response) {
        String mapping = httpExchange.getRequestURI().getPath();

        String username = readString(JSONin, "username");
        String message = readString(JSONin, "message");
        String token = readString(JSONin, "token");

        // If anything at all goes wrong, we throw an exception and return an error
        try {
            switch (mapping) {
                case "/chat/send" -> {
                    if (token == null || username == null || message == null) throw new Exception("Invalid parameters");
                    sendMessage(token, username, message, response);
                }

                case "/chat/poll" -> {
                    if (token == null) throw new Exception("Invalid parameters");
                    receiveMessages(token, response);
                }

                case "/chatroom/create" -> {
                    String chatroomName = readString(JSONin, "chatroom");
                    if (chatroomName == null || username == null) throw new Exception("Invalid parameters");

                    Chatroom existingChatroom = Server.findChatroom(chatroomName);
                    if (existingChatroom != null) throw new Exception("Chatroom already exists");

                    Chatroom newChatroom = new Chatroom(chatroomName, username); // Besitzer ist der Ersteller
                    Server.addChatroom(newChatroom);

                    response.jsonOut.put("created", true);
                }

                case "/chatroom/join" -> {
                    String chatroomName = readString(JSONin, "chatroom");
                    if (chatroomName == null) throw new Exception("Invalid parameters");

                    Client client = Client.findByToken(token);
                    if (client == null || !client.getName().equals(username)) throw new Exception("Invalid or expired token");

                    Chatroom chatroom = Server.findChatroom(chatroomName);
                    if (chatroom == null) throw new Exception("Chatroom does not exist");

                    chatroom.addMember(username);

                    response.jsonOut.put("joined", true);
                    response.jsonOut.put("chatroom", chatroomName);
                }

                case "/chatroom/send" -> {
                    String chatroomName = readString(JSONin, "chatroom");

                    if (chatroomName == null || username == null || message == null || token == null) {
                        throw new Exception("Invalid parameters");
                    }

                    Client sender = Client.findByToken(token);
                    if (sender == null || !sender.getName().equals(username)) {
                        throw new Exception("Invalid or expired token");
                    }

                    Chatroom chatroom = Server.findChatroom(chatroomName);
                    if (chatroom == null) throw new Exception("Chatroom does not exist");

                    if (!chatroom.getMembers().contains(sender)) throw new Exception("User is not a member of the chatroom");

                    boolean sent = chatroom.broadcastMessage(username, message);
                    if (!sent) throw new Exception("No users in the chatroom are online");

                    response.jsonOut.put("sent", true);
                    response.jsonOut.put("chatroom", chatroomName);
                }

                case "/chatroom/leave" -> {
                    String chatroomName = readString(JSONin, "chatroom");
                    if (chatroomName == null) throw new Exception("Invalid parameters");

                    Chatroom chatroom = Server.findChatroom(chatroomName);
                    if (chatroom == null) throw new Exception("Chatroom does not exist");

                    boolean isMember = chatroom.getMembers().stream()
                                    .anyMatch(client -> client.getName().equals(username));
                    if (!isMember) throw new Exception("User is not in this chatroom");

                    chatroom.removeMember(username);
                    response.jsonOut.put("left", true);
                    response.jsonOut.put("chatroom", chatroomName);
                }

                case "/chatroom/users" -> {
                    String chatroomName = readString(JSONin, "chatroom");
                    if (chatroomName == null) throw new Exception("Invalid parameters");

                    Chatroom chatroom = Server.findChatroom(chatroomName);
                    if (chatroom == null) throw new Exception("Chatroom does not exist");

                    JSONArray members = new JSONArray();
                    for (Client member : chatroom.getMembers()) {
                        members.put(member.getName());
                    }

                    response.jsonOut.put("users", members);
                }

                case "/chatroom/delete" -> {
                    String chatroomName = readString(JSONin, "chatroom");
                    if (chatroomName == null || username == null) throw new Exception("Invalid parameters");

                    Chatroom chatroom = Server.findChatroom(chatroomName);
                    if (chatroom == null) throw new Exception("Chatroom does not exist");

                    if (!chatroom.getOwner().equals(username)) throw new Exception("Only the owner can delete this chatroom");

                    Server.removeChatroom(chatroom); // Entferne den Chatroom
                    response.jsonOut.put("deleted", true);
                    response.jsonOut.put("chatroom", chatroomName);
                }

                default -> {
                    throw new Exception("No such mapping");
                }
            }
        } catch (Exception e) {
            response.jsonOut.put("Error", e.getMessage());
        }
    }

    // Sendet eine Nachricht
    private void sendMessage(String token, String username, String message, HandlerResponse response) throws Exception {
        boolean success = false;
        Client sender = Client.findByToken(token);
        if (sender == null) throw new Exception("Invalid token");
        Client recipient = Client.findByUsername(username);
        if (recipient != null) {
            recipient.send(null, sender.getName(), message);
            success = true;
        }
        response.jsonOut.put("send", success);
    }

    // Empfängt eine Nachricht
    private void receiveMessages(String token, HandlerResponse response) throws Exception {
        Client client = Client.findByToken(token);
        if (client == null) throw new Exception("Invalid token");
        response.jsonOut.put("messages", client.getMessages());
    }

    // Verarbeitet GET-Anfragen
    @Override
    protected void handleGet(HttpExchange httpExchange, HandlerResponse response) {
        String mapping = httpExchange.getRequestURI().getPath();
        System.out.println("GET request received for: " + mapping);

        if (mapping.equals("/chatrooms")) {

            response.jsonOut.put("chatrooms", Server.listChatrooms());
            response.statusCode = 200;

        } else {

            response.jsonOut.put("Error", "Invalid request");
            response.statusCode = 404; // Nicht gefunden
        }
    }

}
