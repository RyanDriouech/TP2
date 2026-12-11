package com.example.tp2;

import com.example.tp2.game.GameController;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Server {
    private static final int PORT = 5555;
    private boolean gameOver = false;
    private final ArrayList<PlayerConnection> players = new ArrayList<>();
    public Gson gson = new Gson();


    public Server() {
        //Placeholder
    }

    public static void main(String[] args) throws IOException {
        new Server().start();
    }

    public void start() throws IOException {
        System.out.println("TicTacToeServer listening on port " + PORT + "...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                int slot = assignSlot();
                if (slot == -1) {
                    try (PrintWriter tempOut = new PrintWriter(socket.getOutputStream(), true)) {
                        tempOut.println("ERROR:Game is already full.");
                    }
                    socket.close();
                    continue;
                }

                PlayerConnection conn = new PlayerConnection(socket, slot);
                players.add(slot, conn);

                Thread clientThread = new Thread(conn);
                clientThread.setDaemon(true);
                clientThread.start();
            }
        }
    }

    private synchronized int assignSlot() {
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i) == null || players.get(i).isClosed()) {
                return i;
            }
        }
        return players.size();
    }

    private void handleMove(PlayerConnection playerConnection, String line) {
        broadcast("JSON:"+line);
    }

    private synchronized void handleDisconnect(PlayerConnection player) {
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i) == player) {
                players.set(i, null);
            }
        }
        broadcast("INFO:Player " + player.slot + " disconnected.");
    }

    private void broadcast(String msg) {
        for (PlayerConnection p : players) {
            if (p != null && !p.isClosed()) {
                p.send(msg);
            }
        }
    }

    private class PlayerConnection implements Runnable {
        private final Socket socket;
        private final int slot;
        private PrintWriter out;
        private volatile boolean closed = false;

        PlayerConnection(Socket socket, int slot) {
            System.out.println(socket+" is filled");
            this.socket = socket;
            this.slot = slot;
        }

        void send(String msg) {
            if (out != null && !closed) {
                out.println(msg);
            } else {
                System.out.println("false : "+msg);
            }
        }

        boolean isClosed() {
            return closed || socket.isClosed();
        }

        private synchronized void handlePlayerReady(PlayerConnection player) {
            player.send("INIT:"+player.slot);
            player.send("You're connected to the server !");
            //broadcast("HOST:"+player.slot);
        }

        @Override
        public void run() {
            try (socket;
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                this.out = new PrintWriter(socket.getOutputStream(), true);
                handlePlayerReady(this);

                String line;
                while ((line = in.readLine()) != null) {
                    if (line.startsWith("GAME:")) {
                        try {
                            handleMove(this, line.substring("GAME:".length()));
                        } catch (NumberFormatException e) {
                            send("ERROR:Invalid pos.");
                        }
                    }
                }
            } catch (IOException ignored) {
            } finally {
                closed = true;
                handleDisconnect(this);
            }
        }
    }
}
