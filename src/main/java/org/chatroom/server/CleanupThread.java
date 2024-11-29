package org.chatroom.server;

import java.util.logging.Logger;

/**
 * Teile dieses Codes wurden aus dem chat-server Repository "https://gitlab.fhnw.ch/bradley.richards/chat-server.git" verwendet
 * und auf das Projekt angepasst.
 */
public class CleanupThread extends Thread {
    private static Logger logger = Logger.getLogger("");

    public CleanupThread() {
        super();
        this.setName("CleanupThread");
    }

    @Override
    public void run() {
        while (true) {
            logger.info("Cleanup process triggered");

            // Bereinigt inaktive Clients
            Client.cleanupClients();

            // Bereinigt alte Accounts
            Account.cleanupAccounts();

            System.gc();

            // Loggt den Status nach der Bereinigung
            long freeMemory = Runtime.getRuntime().freeMemory();
            freeMemory /= (1024 * 1024);
            logger.info("Cleanup process complete; " + freeMemory + "MB available, " +
                    Thread.activeCount() + " threads running");

            try {
                Thread.sleep(300000); //Wartet 5 Minuten
            } catch (InterruptedException e) {
            }
        }
    }
}
