package com.example.tictactoe;

import java.util.*;
import java.util.concurrent.*;

/**
 * Gerenciador de sessões de jogo para suportar múltiplos jogos em concorrência.
 * Utiliza sincronização thread-safe para permitir múltiplas partidas simultâneas.
 */
public class GameSessionManager {
    private final ConcurrentHashMap<String, GameSession> activeSessions;
    private final ExecutorService executorService;
    private final Object sessionLock = new Object();

    public GameSessionManager(int maxThreads) {
        this.activeSessions = new ConcurrentHashMap<>();
        this.executorService = Executors.newFixedThreadPool(maxThreads);
    }

    /**
     * Cria uma nova sessão de jogo
     */
    public GameSession createSession(String sessionId) {
        synchronized (sessionLock) {
            if (activeSessions.containsKey(sessionId)) {
                throw new IllegalArgumentException("Sessão já existe: " + sessionId);
            }
            GameSession session = new GameSession(sessionId);
            activeSessions.put(sessionId, session);
            return session;
        }
    }

    /**
     * Obtém uma sessão de jogo existente
     */
    public GameSession getSession(String sessionId) {
        return activeSessions.get(sessionId);
    }

    /**
     * Remove uma sessão de jogo
     */
    public void removeSession(String sessionId) {
        activeSessions.remove(sessionId);
    }

    /**
     * Lista todas as sessões ativas
     */
    public Collection<GameSession> getActiveSessions() {
        return new ArrayList<>(activeSessions.values());
    }

    /**
     * Executa uma tarefa de jogo em uma thread do pool
     */
    public Future<?> submitGameTask(Runnable task) {
        return executorService.submit(task);
    }

    /**
     * Encerra o gerenciador
     */
    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Classe interna que representa uma sessão de jogo
     */
    public static class GameSession {
        private final String sessionId;
        private final GameState gameState;
        private final List<Player> players;
        private final long createdAt;
        private final Object playerLock = new Object();

        public GameSession(String sessionId) {
            this.sessionId = sessionId;
            this.gameState = new GameState();
            this.players = Collections.synchronizedList(new ArrayList<>());
            this.createdAt = System.currentTimeMillis();
        }

        /**
         * Adiciona um jogador à sessão
         */
        public void addPlayer(Player player) {
            synchronized (playerLock) {
                if (players.size() >= 2) {
                    throw new IllegalStateException("Sessão cheia (máximo 2 jogadores)");
                }
                players.add(player);
            }
        }

        /**
         * Remove um jogador da sessão
         */
        public void removePlayer(String playerId) {
            synchronized (playerLock) {
                players.removeIf(p -> p.getId().equals(playerId));
            }
        }

        /**
         * Obtém lista de jogadores
         */
        public List<Player> getPlayers() {
            return new ArrayList<>(players);
        }

        /**
         * Realiza um movimento
         */
        public synchronized boolean makeMove(int row, int col) {
            return gameState.makeMove(row, col);
        }

        /**
         * Reinicia o jogo
         */
        public synchronized void resetGame() {
            gameState.resetGame();
        }

        public GameState getGameState() {
            return gameState;
        }

        public String getSessionId() {
            return sessionId;
        }

        public long getCreatedAt() {
            return createdAt;
        }
    }

    /**
     * Classe que representa um jogador
     */
    public static class Player {
        private final String id;
        private final String name;
        private final long joinedAt;
        private int wins;
        private int losses;

        public Player(String id, String name) {
            this.id = id;
            this.name = name;
            this.joinedAt = System.currentTimeMillis();
            this.wins = 0;
            this.losses = 0;
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public long getJoinedAt() {
            return joinedAt;
        }

        public int getWins() {
            return wins;
        }

        public int getLosses() {
            return losses;
        }

        public void addWin() {
            this.wins++;
        }

        public void addLoss() {
            this.losses++;
        }

        @Override
        public String toString() {
            return String.format("%s (V: %d, L: %d)", name, wins, losses);
        }
    }
}
