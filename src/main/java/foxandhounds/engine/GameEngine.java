package foxandhounds.engine;

import foxandhounds.command.Command;
import foxandhounds.command.CommandRegistry;
import foxandhounds.model.GamePhase;
import foxandhounds.model.GameState;

import java.util.List;
import java.util.Scanner;

public class GameEngine implements Runnable{

    private final Scanner scanner = new Scanner(System.in);
    private final GameState state;
    private final List<Command> commands;

    public GameEngine(GameState state) {
        this.state = state;
        this.commands = new CommandRegistry().getAllCommands();
    }

    @Override
    public void run() {
        System.out.println("=== Fox and Hounds Game Engine Started ===");
        System.out.println("Current phase: " + state.getPhase());

        while (!state.isExitRequested() ) {

            showPossibleCommands();

            System.out.print("> ");
            String input = scanner.nextLine().trim();

            Command matching = findMatchingCommand(input);

            if (matching == null) {
                System.out.println("Invalid command or not allowed in this phase. Try again.");
                continue;
            }

            // Execute command
            matching.apply(state, matching.match(input));

            // === NEW: Auto GAME_ENDED detection ===
            autoDetectEndOfGame();
        }

        System.out.println("=== Game terminated ===");
    }


    /**
     * Auto game-end detection after each command execution.
     * Only active in PLAYING phase.
     */
    private void autoDetectEndOfGame() {
        if (state.getPhase() != GamePhase.PLAYING) return;
        if (state.getBoardService() == null) return;

        var bs = state.getBoardService();

        if (bs.winFox()) {
            System.out.println("FOX wins! Game over.");
            state.setPhase(GamePhase.GAME_ENDED);
        } else if (bs.winHounds()) {
            System.out.println("HOUNDS win! Game over.");
            state.setPhase(GamePhase.GAME_ENDED);
        }
    }


    private void showPossibleCommands() {
        System.out.println();
        System.out.println("Phase: " + state.getPhase());
        System.out.println("Available commands:");

        commands.stream()
                .filter(cmd -> cmd.isApplicableInPhase(state.getPhase()))
                .forEach(cmd -> System.out.println(" - " + cmd.getName()));
    }




    private Command findMatchingCommand(String input) {
        for (Command cmd : commands) {
            if (cmd.isApplicableInPhase(state.getPhase()) && cmd.match(input) != null) {
                return cmd;
            }
        }
        return null;
    }
}
