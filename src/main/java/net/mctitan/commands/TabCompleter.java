package net.mctitan.commands;

import java.util.List;

/**
 *
 * @author colin
 */
public interface TabCompleter {
    abstract public List<String> getPossibleEntries(String argument);
}
