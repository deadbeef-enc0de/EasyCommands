package net.mctitan.commands.completers;

import net.mctitan.commands.TabCompleter;

import java.util.LinkedList;
import java.util.List;

public class IntegerCompleter implements TabCompleter {
    public List<String> getPossibleEntries(String argument) {
        // make sure that the input is an integer
        for(int index = 0; index < argument.length(); ++index) {
            char c = argument.charAt(index);
            if(c < '0' || c > '9') { return List.of(); }
        }
        List<String> ret = new LinkedList<>();

        // add argument if it isn't empty
        if(!argument.isEmpty()) { ret.add(argument); }

        // add digits
        for(int digit = (argument.isEmpty() ? 1 : 0); digit <= 9; ++digit) {
            ret.add(String.format("%s%d", argument, digit));
        }

        return ret;
    }
}
