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

    public void addMember(String memberName) {
        Client client = Client.findByUsername(memberName);
        if (client != null && !members.contains(client)) {
            members.add(client);
        }
    }

    public void removeMember(String memberName) {
        members.removeIf(client -> client.getName().equals(memberName));
    }

    public void broadcastMessage(String sender, String message) {
        for (Client member : members) {
            member.send(sender, message);
        }
    }

}
