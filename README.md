# Tic-Tac-Toe Multiplayer - Java Swing

Um jogo de Tic-Tac-Toe (Jogo da Velha) implementado em Java com suporte a **multiplayer** e **concorrência**, utilizando a biblioteca **Java Swing** para a interface gráfica desktop.

## ✨ Características

- **Interface Gráfica Moderna**: Desenvolvida com Java Swing
- **Thread-Safe**: Sincronização completa para operações concorrentes
- **Multiplayer**: Suporte para múltiplas sessões de jogo simultâneas
- **Pool de Threads**: Gerenciamento eficiente de múltiplas partidas
- **Listener Pattern**: Atualização em tempo real da interface
- **Registro de Estatísticas**: Rastreamento de vitórias e derrotas

## 📁 Estrutura do Projeto

```
src/
├── App.java                              # Ponto de entrada
└── com/example/tictactoe/
    ├── TicTacToeGame.java               # Janela principal do Swing
    ├── GamePanel.java                   # Painel do jogo com UI
    ├── GameState.java                   # Lógica sincronizada do jogo
    └── GameSessionManager.java          # Gerenciador de sessões multiplayer
```

## 🚀 Como Executar

### Compilar
```bash
javac -d bin src/App.java src/com/example/tictactoe/*.java
```

### Executar
```bash
java -cp bin App
```

## 🎮 Como Jogar

1. Execute a aplicação
2. Clique nos botões para fazer seu movimento
3. Os jogadores alternam entre **X (Azul)** e **O (Vermelho)**
4. Ganhe formando uma linha, coluna ou diagonal com suas marcas
5. Clique em "Novo Jogo" para reiniciar

## 🔒 Sincronização e Concorrência

### GameState
- Usa `synchronized` para garantir thread-safety
- Lock interno (`Object lock`) para operações críticas
- Atomic state transitions

### GameSessionManager
- `ConcurrentHashMap` para armazenar sessões
- `ExecutorService` (Thread Pool) para gerenciar múltiplos jogos
- Sincronização de acesso aos jogadores

### Listener Pattern
- Notificações assíncronas de mudanças de estado
- Atualização segura da UI em tempo real

## 📊 Classes Principais

### GameState
Gerencia a lógica do jogo com thread-safety:
- Validação de movimentos
- Detecção de vitória/empate
- Alternância de jogadores
- Listener para notificações

### GamePanel
Interface gráfica com componentes Swing:
- Grid 3x3 de botões
- Label de status do jogo
- Botão de reset
- Atualização em tempo real

### TicTacToeGame
Janela principal da aplicação:
- Frame do Swing
- Inicialização da UI
- Execução na thread de eventos do Swing

### GameSessionManager
Gerenciamento de múltiplas sessões:
- Criação e remoção de sessões
- Pool de threads para execução
- Rastreamento de jogadores
- Estatísticas de vitórias/derrotas

## 🔧 Padrões de Design Utilizados

1. **Model-View Pattern**: Separação entre GameState e GamePanel
2. **Listener Pattern**: GameStateListener para notificações
3. **Thread Pool Pattern**: ExecutorService para gerenciamento de threads
4. **Singleton Pattern**: Uma única instância de GameState por partida
5. **Synchronized Collections**: ConcurrentHashMap para thread-safety

## 📝 Exemplo de Uso para Múltiplas Sessões

```java
// Criar gerenciador com pool de 10 threads
GameSessionManager manager = new GameSessionManager(10);

// Criar uma sessão de jogo
GameSessionManager.GameSession session = manager.createSession("game-001");

// Adicionar jogadores
GameSessionManager.Player player1 = new GameSessionManager.Player("p1", "Alice");
GameSessionManager.Player player2 = new GameSessionManager.Player("p2", "Bob");
session.addPlayer(player1);
session.addPlayer(player2);

// Submeter tarefa de jogo
manager.submitGameTask(() -> {
    session.makeMove(0, 0); // Alice joga em (0,0)
    session.makeMove(1, 1); // Bob joga em (1,1)
});

// Encerrar quando concluído
manager.shutdown();
```

## 🎯 Aspectos de Concorrência Implementados

- ✅ **Mutual Exclusion**: Locks para operações críticas
- ✅ **Thread Safety**: Synchronized methods e blocks
- ✅ **Atomic Operations**: Transições de estado garantidas
- ✅ **Concurrent Collections**: ConcurrentHashMap
- ✅ **Thread Pools**: ExecutorService para gerenciamento
- ✅ **Event Listeners**: Notificações assíncronas

## 📋 Requisitos

- Java 8 ou superior
- Nenhuma dependência externa (apenas Java Swing nativo)

## 🎨 Cores e Temas

- **Jogador X (Azul)**: `RGB(0, 100, 200)`
- **Jogador O (Vermelho)**: `RGB(200, 0, 0)`
- **Fundo**: Cinza claro `RGB(240, 240, 240)`
- **Status**: Fundo azulado `RGB(230, 230, 250)`

## 🔄 Fluxo de Atualização

1. Usuário clica em um botão
2. `makeMove()` é chamado (thread-safe)
3. Estado do jogo é validado e atualizado
4. Listener é notificado
5. UI atualiza com o novo estado
6. Próximo jogador pode fazer seu movimento
