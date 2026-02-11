package net.mctitan.commands.completers;

import net.mctitan.commands.TabCompleter;

import java.util.LinkedList;
import java.util.List;

public class FloatingPointCompleter implements TabCompleter {
    public List<String> getPossibleEntries(String argument) {
        // make sure that the input is aa floating point
        boolean haspoint = false;
        for (int index = 0; index < argument.length(); ++index) {
            char c = argument.charAt(index);
            if ((c < '0' || c > '9') && c != '.') { return List.of(); }
            if(c == '.') {
                if(haspoint) { return List.of(); }
                haspoint = true;
            }
        }
        List<String> ret = new LinkedList<>();

        // add argument if it isn't empty
        if(!argument.isEmpty()) { ret.add(argument); }

        // add digits
        for(int digit = 0; digit <= 9; ++digit) {
            ret.add(String.format("%s%d", argument, digit));
        }

        // if argument 1is not empty and argument doesn't have a point
        if(!argument.isEmpty() && !haspoint) { ret.add(String.format("%s.", argument)); }

        return ret;
    }
}
