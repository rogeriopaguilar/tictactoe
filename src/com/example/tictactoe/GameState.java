package com.example.tictactoe;

/**
 * Classe sincronizada para gerenciar o estado do jogo.
 * Usa locks internos para garantir thread-safety.
 */
public class GameState {
    private static final int BOARD_SIZE = 3;
    private static final int EMPTY = 0;
    private static final int PLAYER_X = 1;
    private static final int PLAYER_O = 2;
 
    private int[][] board;
    private int currentPlayer;
    private boolean gameOver;
    private int winner;
    private GameStateListener listener;
    private final Object lock = new Object();

    public GameState() {
        initializeBoard();
    }

    private void initializeBoard() {
        board = new int[BOARD_SIZE][BOARD_SIZE];
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                board[i][j] = EMPTY;
            }
        }
        currentPlayer = PLAYER_X;
        gameOver = false;
        winner = EMPTY;
    }

    /**
     * Realiza um movimento no tabuleiro de forma thread-safe
     */
    public boolean makeMove(int row, int col) {
        synchronized (lock) {
            if (gameOver || row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
                return false;
            }

            if (board[row][col] != EMPTY) {
                return false;
            }

            board[row][col] = currentPlayer;
            checkGameStatus();
            switchPlayer();
            notifyListener();
            return true;
        }
    }

    /**
     * Verifica o status do jogo (vitória ou empate)
     */
    private void checkGameStatus() {
        // Verifica linhas
        for (int i = 0; i < BOARD_SIZE; i++) {
            if (board[i][0] != EMPTY && board[i][0] == board[i][1] && board[i][1] == board[i][2]) {
                gameOver = true;
                winner = board[i][0];
                return;
            }
        }

        // Verifica colunas
        for (int j = 0; j < BOARD_SIZE; j++) {
            if (board[0][j] != EMPTY && board[0][j] == board[1][j] && board[1][j] == board[2][j]) {
                gameOver = true;
                winner = board[0][j];
                return;
            }
        }

        // Verifica diagonais
        if (board[0][0] != EMPTY && board[0][0] == board[1][1] && board[1][1] == board[2][2]) {
            gameOver = true;
            winner = board[0][0];
            return;
        }

        if (board[0][2] != EMPTY && board[0][2] == board[1][1] && board[1][1] == board[2][0]) {
            gameOver = true;
            winner = board[0][2];
            return;
        }

        // Verifica empate
        if (isBoardFull()) {
            gameOver = true;
            winner = EMPTY; // Empate
        }
    }

    /**
     * Verifica se o tabuleiro está cheio
     */
    private boolean isBoardFull() {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                if (board[i][j] == EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Alterna entre os jogadores
     */
    private void switchPlayer() {
        if (!gameOver) {
            currentPlayer = (currentPlayer == PLAYER_X) ? PLAYER_O : PLAYER_X;
        }
    }

    /**
     * Reinicia o jogo
     */
    public void resetGame() {
        synchronized (lock) {
            initializeBoard();
            notifyListener();
        }
    }

    /**
     * Obtém o valor de uma célula do tabuleiro
     */
    public synchronized int getCellValue(int row, int col) {
        return board[row][col];
    }

    /**
     * Obtém o jogador atual
     */
    public synchronized int getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Verifica se o jogo acabou
     */
    public synchronized boolean isGameOver() {
        return gameOver;
    }

    /**
     * Obtém o vencedor (0 = empate, 1 = X venceu, 2 = O venceu)
     */
    public synchronized int getWinner() {
        return winner;
    }

    /**
     * Obtém uma cópia do tabuleiro
     */
    public synchronized int[][] getBoardCopy() {
        int[][] copy = new int[BOARD_SIZE][BOARD_SIZE];
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                copy[i][j] = board[i][j];
            }
        }
        return copy;
    }

    /**
     * Define um listener para mudanças no estado do jogo
     */
    public void setGameStateListener(GameStateListener listener) {
        this.listener = listener;
    }

    /**
     * Notifica o listener sobre mudanças
     */
    private void notifyListener() {
        if (listener != null) {
            listener.onGameStateChanged();
        }
    }

    /**
     * Interface para escutar mudanças no estado do jogo
     */
    public interface GameStateListener {
        void onGameStateChanged();
    }

    // Constantes públicas
    public static final int EMPTY_CELL = EMPTY;
    public static final int PLAYER_X_MARK = PLAYER_X;
    public static final int PLAYER_O_MARK = PLAYER_O;
    public static final int BOARD_DIM = BOARD_SIZE;
}
