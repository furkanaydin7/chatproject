package org.chatroom.server.handlers;

import com.sun.net.httpserver.HttpExchange;
import org.chatroom.server.Client;
import org.json.JSONObject;

/**
 * Teile dieses Codes wurden aus dem chat-server Repository "https://gitlab.fhnw.ch/bradley.richards/chat-server.git" verwendet
 * und auf das Projekt angepasst.
 */
public class PingHandler extends Handler {

    // Verarbeitet GET-Anfragen
    @Override
    protected void handleGet(HttpExchange httpExchange, HandlerResponse response) {
        response.statusCode = 200;
        response.jsonOut.put("ping", true);
    }

    // Verarbeitet POST-Anfragen
    @Override
    protected void handlePost(HttpExchange httpExchange, JSONObject JSONin, HandlerResponse response) {
        boolean goodToken = false;
        String token = readString(JSONin, "token");
        // Überprüft, ob das Token gültig ist
        if (token != null) {
            goodToken = Client.findByToken(token) != null;
        }
        if (goodToken) {
            response.statusCode = 200;
            response.jsonOut.put("ping", true);
        } else {
            response.statusCode = 200;
            response.jsonOut.put("Error", "Missing or invalid token");
        }
    }
}
