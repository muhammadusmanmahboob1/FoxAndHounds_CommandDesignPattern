package foxandhounds.command;

import foxandhounds.model.GamePhase;
import foxandhounds.model.GameState;

import java.util.EnumSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Base class for all user commands in the Fox and Hounds game.
 * Commands:
 *  - define in which phases they are available,
 *  - provide a regex pattern describing the textual input format,
 *  - and implement an apply() method that modifies the GameState.
 */
public abstract class Command {

    /** Regex pattern for matching user input */
    private final Pattern pattern;
    private final String name;

    /** Set of phases in which the command is allowed to run */
    protected final Set<GamePhase> allowedPhases;

    /**
     * Constructor.
     * @param regex the allowed textual pattern for this command
     * @param allowedPhases the set of game phases in which this command can be executed
     */
    protected Command(String name, String regex, Set<GamePhase> allowedPhases) {
        this.pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        this.allowedPhases = EnumSet.copyOf(allowedPhases);
        this.name = name;
    }

    /**
     * Check if the user's text matches this command's regex.
     * @param input user text
     * @return a Matcher object if matching, null if not
     */
    public Matcher match(String input) {
        Matcher m = pattern.matcher(input.trim());
        return m.matches() ? m : null;
    }

    /**
     * Check if this command can be executed in the current phase.
     * @param phase the current game phase
     * @return true if allowed, false otherwise
     */
    public boolean isApplicableInPhase(GamePhase phase) {
        return allowedPhases.contains(phase);
    }

    /**
     * Execute this command.
     * The Matcher contains the parsed argument groups from the user's input.
     *
     * @param state the game state to update
     * @param matcher regex matcher with parsed arguments
     */
    public abstract void apply(GameState state, Matcher matcher);

    /**
     * @return text description for help or debugging
     */
    public String getSyntax() {
        return pattern.pattern();
    }

    public String getName() {return name;}

}
