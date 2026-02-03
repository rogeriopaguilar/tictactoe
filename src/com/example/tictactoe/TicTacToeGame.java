package com.example.tictactoe;

import javax.swing.*;

/**
 * Classe principal que inicializa e executa o jogo Tic-Tac-Toe.
 * Cria a janela principal e inicia a interface gráfica.
 */
public class TicTacToeGame extends JFrame {
    private GameState gameState;
    private GamePanel gamePanel;

    public TicTacToeGame() {
        // Configurações da janela
        setTitle("Tic-Tac-Toe Multiplayer - Java Swing");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // Criar estado do jogo
        gameState = new GameState();

        // Criar painel do jogo
        gamePanel = new GamePanel(gameState);
        add(gamePanel);

        // Ajustar tamanho e centralizar
        pack();
        setLocationRelativeTo(null);

        // Exibir janela
        setVisible(true);
    }

    /**
     * Método principal para iniciar o jogo
     */
    public static void main(String[] args) {
        // Executar na thread de eventos do Swing
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new TicTacToeGame();
            }
        });
    }
}
