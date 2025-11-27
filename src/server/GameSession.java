package server;

import common.*;
import java.io.Serializable;
import java.util.ArrayList; 

public class GameSession implements Serializable {
    private static final long serialVersionUID = 1L;

    private Player player1;
    private Player player2;
    private String currentTurnPlayerId;
    private boolean gameStarted;
    private boolean gameFinished;
    private String winner;

    public GameSession(Player player1, Player player2) {
        this.player1 = player1;
        this.player2 = player2;
        this.currentTurnPlayerId = player1.getId(); // Jugador1 empieza
        this.gameStarted = false;
        this.gameFinished = false;
    }

    public boolean isGameReady() {
        return player1.isReady() && player2.isReady();
    }

    public boolean isPlayerTurn(String playerId) {
        if (!isGameReady() || !gameStarted) {
            // If the game is ready but not started, the first player can start the game.
            if (isGameReady()) {
                return playerId.equals(player1.getId());
            }
            return false;
        }
        return playerId.equals(currentTurnPlayerId);
    }

    public boolean isGameFinished() {
        return gameFinished;
    }

    public String getWinner() {
        return winner;
    }

    public GameState getGameState(String playerId) {
        GameState state = new GameState();
        state.setCurrentTurn(currentTurnPlayerId);
        state.setGameStarted(isGameReady());
        state.setGameFinished(gameFinished);
        state.setWinner(winner);

        // Establish opponent information
        Player opponent = playerId.equals(player1.getId()) ? player2 : player1;
        state.setOpponent(opponent);

        return state;
    }

    public GameResult processMove(String playerId, Position position) {
        if (!isGameReady()) {
            return new GameResult(GameResult.ResultType.INVALID_MOVE,
                    "Esperando a que ambos jugadores coloquen sus barcos");
        }

        if (!gameStarted) {
            gameStarted = true;
            System.out.println("¡Batalla iniciada! Turno de: "
                    + (currentTurnPlayerId.equals(player1.getId()) ? player1.getName() : player2.getName()));
        }

        if (!isPlayerTurn(playerId)) {
            return new GameResult(GameResult.ResultType.INVALID_MOVE, "No es tu turno");
        }

        Player currentPlayer = playerId.equals(player1.getId()) ? player1 : player2;
        Player targetPlayer = playerId.equals(player1.getId()) ? player2 : player1;

        // Check if this position has already been triggered
        if (currentPlayer.getHits()[position.getX()][position.getY()]) {
            return new GameResult(GameResult.ResultType.ALREADY_SHOT, "Ya disparaste a esta posición");
        }

        // Marking the shot
        currentPlayer.markHit(position.getX(), position.getY());

        // Check if there is a ship in position
        boolean hit = targetPlayer.hasShipAt(position.getX(), position.getY());

        System.out.println(
                "Disparo de " + currentPlayer.getName() + " a " + position + " - " + (hit ? "IMPACTO" : "AGUA"));

        GameResult result;
        if (hit) {
            // Search for the impacted ship
            Ship hitShip = null;
            for (Ship ship : targetPlayer.getShips()) {
                if (ship.occupiesPosition(position)) {
                    ship.addHit(position);
                    hitShip = ship;
                    break;
                }
            }

            if (hitShip != null && hitShip.isSunk()) {
                result = new GameResult(GameResult.ResultType.SUNK,
                        "¡Hundiste el " + hitShip.getName() + "!", position);
                result.setSunkShip(hitShip);

                // Verify if all ships have sunk
                if (targetPlayer.areAllShipsSunk()) {
                    gameFinished = true;
                    winner = currentPlayer.getId();
                    result = new GameResult(GameResult.ResultType.WIN,
                            "¡Ganaste! Hundiste todos los barcos enemigos", position);
                    System.out.println("¡JUEGO TERMINADO! Ganador: " + currentPlayer.getName());
                }
            } else {
                result = new GameResult(GameResult.ResultType.HIT, "¡Impacto!", position);
            }

            // The player continues his turn after a hit
            System.out.println("Impacto - " + currentPlayer.getName() + " sigue jugando");
        } else {
            result = new GameResult(GameResult.ResultType.MISS, "Agua", position);
            // Change shift
            switchTurn();
            System.out.println("Agua - Cambio de turno a: "
                    + (currentTurnPlayerId.equals(player1.getId()) ? player1.getName() : player2.getName()));
        }

        return result;
    }

    private void switchTurn() {
        currentTurnPlayerId = currentTurnPlayerId.equals(player1.getId()) ? player2.getId() : player1.getId();
    }

    public boolean restartGame() {
        // Reset game status
        gameStarted = false;
        gameFinished = false;
        winner = null;
        currentTurnPlayerId = player1.getId(); // Player1 starts over

        // Clean boards of both players
        player1.setReady(false);
        player1.setShips(new ArrayList<>());
        player1.setBoard(new boolean[10][10]);
        player1.setHits(new boolean[10][10]);

        player2.setReady(false);
        player2.setShips(new ArrayList<>());
        player2.setBoard(new boolean[10][10]);
        player2.setHits(new boolean[10][10]);

        System.out.println("Juego reiniciado entre " + player1.getName() + " y " + player2.getName());
        return true;
    }
}