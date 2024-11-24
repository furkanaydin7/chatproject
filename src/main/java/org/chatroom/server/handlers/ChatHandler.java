package org.chatroom.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import org.chatroom.server.Client;
import org.json.JSONObject;
import org.chatroom.server.Chatroom;
import org.chatroom.server.Server;

public class ChatHandler extends Handler {
    @Override
    protected void handlePost(HttpExchange httpExchange, JSONObject JSONin, HandlerResponse response) {
        String mapping = httpExchange.getRequestURI().getPath();

        String username = readString(JSONin, "username");
        String message = readString(JSONin, "message");
        String token = readString(JSONin, "token");

        // If anything at all goes wrong, we throw an exception and return an error
        try {
            switch (mapping) {

                case "/chatroom/create" -> {
                    String chatroomName = readString(JSONin, "chatroom");
                    if (chatroomName == null) throw new Exception("Invalid parameters");

                    Chatroom existingChatroom = Server.findChatroom(chatroomName);
                    if (existingChatroom != null) throw new Exception("Chatroom already exists");

                    Chatroom newChatroom = new Chatroom(chatroomName, "public");
                    Server.addChatroom(newChatroom);

                    response.jsonOut.put("created", true);
                }


                case "/chatroom/join" -> {
                    String chatroomName = readString(JSONin, "chatroom");
                    if (chatroomName == null) throw new Exception("Invalid parameters");

                    Chatroom chatroom = Server.findChatroom(chatroomName);
                    if (chatroom == null) throw new Exception("Chatroom does not exist");

                    response.jsonOut.put("joined", true);
                }
                case "/chatroom/leave" -> {
                    String chatroomName = readString(JSONin, "chatroom");
                    if (chatroomName == null) throw new Exception("Invalid parameters");

                    Chatroom chatroom = Server.findChatroom(chatroomName);
                    if (chatroom == null) throw new Exception("Chatroom does not exist");

                    chatroom.removeMember("Anonymous");
                    response.jsonOut.put("left", true);
                }

                case "/chatroom/send" -> {
                    String chatroomName = readString(JSONin, "chatroom");
                    if (chatroomName == null || message == null) throw new Exception("Invalid parameters");

                    Chatroom chatroom = Server.findChatroom(chatroomName);
                    if (chatroom == null) throw new Exception("Chatroom does not exist");

                    chatroom.broadcastMessage("Anonymous", message);
                    response.jsonOut.put("sent", true);
                }

                default -> {
                    throw new Exception("No such mapping");
                }
            }
        } catch (Exception e) {
            response.jsonOut.put("Error", e.getMessage());
        }
    }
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
