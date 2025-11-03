package foxandhounds.command;

import foxandhounds.model.GamePhase;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;

/**
 * Central registry for all commands in the Fox and Hounds game.
 *
 * This class:
 *  - Stores all command objects.
 *  - Determines which commands are available in the current phase.
 *  - Finds which command matches user input.
 */
public class CommandRegistry {

    private final List<Command> commands = new ArrayList<>();

    public CommandRegistry() {

        // ========= GLOBAL commands =========
        commands.add(new ExitCommand());
        commands.add(new RestartCommand());
        commands.add(new PrintCommand());

        // ========= DATABASE / LOAD commands =========
        commands.add(new ListCommand());
        commands.add(new LoadCommand());

        // ========= EDITING commands =========
        commands.add(new SetFoxCommand());
        commands.add(new AddHoundCommand());
        commands.add(new RemoveFoxCommand());
        commands.add(new RemoveHoundCommand());
        commands.add(new ResetCommand());          // RESET <size>
        commands.add(new NewUsualStartBoardCommand());

        // ========= SIDE SELECTION / STARTING GAME =========
        commands.add(new PlayFoxCommand());
        commands.add(new PlayHoundCommand());

        // ========= PLAYING commands =========
        commands.add(new MoveFoxCommand());
        commands.add(new MoveHoundCommand());
        commands.add(new MachineMoveCommand());

        // ========= SAVE command =========
        commands.add(new SaveCommand());
    }

    /** Returns all commands (mainly for debugging or listing). */
    public List<Command> getAllCommands() {
        return commands;
    }

    /**
     * Returns all commands that are legal in the given game phase.
     */
    public List<Command> getCommandsForPhase(GamePhase phase) {
        List<Command> result = new ArrayList<>();
        for (Command c : commands) {
            if (c.isApplicableInPhase(phase)) {
                result.add(c);
            }
        }
        return result;
    }

    /**
     * Finds a matching command: regex + allowed in phase.
     */
    public MatchResult findMatchingCommand(String input, GamePhase phase) {

        for (Command cmd : commands) {
            if (!cmd.isApplicableInPhase(phase)) continue;

            Matcher m = cmd.match(input);
            if (m != null) {
                return new MatchResult(cmd, m);
            }
        }
        return null;
    }

    /**
     * Bundles a matched command with its regex matcher.
     */
    public static class MatchResult {
        public final Command command;
        public final Matcher matcher;

        public MatchResult(Command command, Matcher matcher) {
            this.command = command;
            this.matcher = matcher;
        }
    }
}
