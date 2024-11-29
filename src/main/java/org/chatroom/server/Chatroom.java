package org.chatroom.server;

import java.util.ArrayList;
import java.util.List;
import org.chatroom.server.Client;

public class Chatroom {

    private String name;
    private String owner;
    private List<Client> members;

    public Chatroom(String name, String owner) {
        this.name = name;
        this.owner = owner;
        this.members = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public String getOwner() {
        return owner;
    }

    public List<Client> getMembers() {
        return members;
    }

    // Fügt ein Mitglied zum Chatroom hinzu
    public void addMember(String memberName) {
        Client client = Client.findByUsername(memberName);
        if (client != null && !members.contains(client)) {
            members.add(client);
        }
    }

    // Entfernt ein Mitglied aus dem Chatroom
    public void removeMember(String memberName) {
        members.removeIf(client -> client.getName().equals(memberName));
    }

    // Sendet eine Nachricht an alle Mitglieder des Chatrooms
    public boolean broadcastMessage(String sender, String message) {
        boolean sent = false;
        for (Client member : members) {
            if (Client.findByUsername(member.getName()) != null) { // Ist User online?
                member.send(getName(), sender, message);
                sent = true;
            }
        }

        return sent;
    }


}
