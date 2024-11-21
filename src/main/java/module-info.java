module ChatProject {
    requires java.logging;
    requires jdk.httpserver;
    requires org.json;
    exports org.chatroom.server;
}