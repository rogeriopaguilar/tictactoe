package com.example.tictactoe;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Interface gráfica do jogo Tic-Tac-Toe usando Swing.
 * Atualiza em tempo real com suporte a múltiplos jogadores.
 */
public class GamePanel extends JPanel {
    private GameState gameState;
    private GameButton[][] buttons;
    private JLabel statusLabel;
    private JButton resetButton;
    private static final int BUTTON_SIZE = 100;
    private static final int PADDING = 10;

    public GamePanel(GameState gameState) {
        this.gameState = gameState;
        this.buttons = new GameButton[GameState.BOARD_DIM][GameState.BOARD_DIM];

        setLayout(new BorderLayout(PADDING, PADDING));
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        setBackground(new Color(240, 240, 240));

        // Painel superior com status
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        // Painel central com o tabuleiro
        JPanel boardPanel = createBoardPanel();
        add(boardPanel, BorderLayout.CENTER);

        // Painel inferior com botão de reset
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);

        // Registra listener para mudanças de estado
        gameState.setGameStateListener(this::updateUI);

        updateStatusLabel();
    }

    /**
     * Cria o painel superior com o label de status
     */
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setBackground(new Color(230, 230, 250));

        statusLabel = new JLabel();
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(statusLabel);

        return panel;
    }

    /**
     * Cria o painel do tabuleiro com os botões
     */
    private JPanel createBoardPanel() {
        JPanel panel = new JPanel(new GridLayout(GameState.BOARD_DIM, GameState.BOARD_DIM, PADDING, PADDING));
        panel.setBackground(new Color(200, 200, 200));
        panel.setPreferredSize(new Dimension(
            GameState.BOARD_DIM * BUTTON_SIZE + (GameState.BOARD_DIM - 1) * PADDING,
            GameState.BOARD_DIM * BUTTON_SIZE + (GameState.BOARD_DIM - 1) * PADDING
        ));

        for (int i = 0; i < GameState.BOARD_DIM; i++) {
            for (int j = 0; j < GameState.BOARD_DIM; j++) {
                buttons[i][j] = new GameButton(i, j);
                buttons[i][j].setFont(new Font("Arial", Font.BOLD, 32));
                buttons[i][j].setBackground(Color.WHITE);
                buttons[i][j].setFocusPainted(false);

                int finalI = i;
                int finalJ = j;
                buttons[i][j].addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        handleButtonClick(finalI, finalJ);
                    }
                });

                panel.add(buttons[i][j]);
            }
        }

        return panel;
    }

    /**
     * Cria o painel inferior com botão de reset
     */
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setBackground(new Color(240, 240, 240));

        resetButton = new JButton("Novo Jogo");
        resetButton.setFont(new Font("Arial", Font.BOLD, 14));
        resetButton.setPreferredSize(new Dimension(150, 40));
        resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gameState.resetGame();
            }
        });

        panel.add(resetButton);

        return panel;
    }

    /**
     * Manipula o clique em um botão do tabuleiro
     */
    private synchronized void handleButtonClick(int row, int col) {
        if (!gameState.isGameOver()) {
            gameState.makeMove(row, col);
        }
    }

    /**
     * Atualiza a interface gráfica
     */
    public synchronized void updateUI() {
        if(gameState == null)
            return;
        // Atualizar botões
        int[][] board = gameState.getBoardCopy();
        for (int i = 0; i < GameState.BOARD_DIM; i++) {
            for (int j = 0; j < GameState.BOARD_DIM; j++) {
                int cellValue = board[i][j];
                if (cellValue == GameState.PLAYER_X_MARK) {
                    buttons[i][j].setText("X");
                    buttons[i][j].setForeground(new Color(0, 100, 200));
                } else if (cellValue == GameState.PLAYER_O_MARK) {
                    buttons[i][j].setText("O");
                    buttons[i][j].setForeground(new Color(200, 0, 0));
                } else {
                    buttons[i][j].setText("");
                }
                buttons[i][j].setEnabled(cellValue == GameState.EMPTY_CELL && !gameState.isGameOver());
            }
        }

        updateStatusLabel();
    }

    /**
     * Atualiza o label de status
     */
    private void updateStatusLabel() {
        if (gameState.isGameOver()) {
            int winner = gameState.getWinner();
            if (winner == GameState.EMPTY_CELL) {
                statusLabel.setText("🤝 Empate! Ninguém venceu.");
                statusLabel.setForeground(new Color(100, 100, 100));
            } else if (winner == GameState.PLAYER_X_MARK) {
                statusLabel.setText("✓ Jogador X (Azul) venceu!");
                statusLabel.setForeground(new Color(0, 100, 200));
            } else {
                statusLabel.setText("✓ Jogador O (Vermelho) venceu!");
                statusLabel.setForeground(new Color(200, 0, 0));
            }
        } else {
            int currentPlayer = gameState.getCurrentPlayer();
            if (currentPlayer == GameState.PLAYER_X_MARK) {
                statusLabel.setText("Jogador X (Azul) - Sua Vez");
                statusLabel.setForeground(new Color(0, 100, 200));
            } else {
                statusLabel.setText("Jogador O (Vermelho) - Sua Vez");
                statusLabel.setForeground(new Color(200, 0, 0));
            }
        }
    }

    /**
     * Classe interna para representar um botão do tabuleiro
     */
    private static class GameButton extends JButton {
        private int row;
        private int col;

        public GameButton(int row, int col) {
            this.row = row;
            this.col = col;
            setPreferredSize(new Dimension(BUTTON_SIZE, BUTTON_SIZE));
        }

        public int getRow() {
            return row;
        }

        public int getCol() {
            return col;
        }
    }
}
