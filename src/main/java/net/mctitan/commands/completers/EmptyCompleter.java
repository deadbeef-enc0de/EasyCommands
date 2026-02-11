package net.mctitan.commands.completers;

import net.mctitan.commands.TabCompleter;

import java.util.List;

public class EmptyCompleter implements TabCompleter {
    public List<String> getPossibleEntries(String argument) { return List.of(argument); }
}
