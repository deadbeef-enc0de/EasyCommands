package net.mctitan.commands.completers;

import net.mctitan.commands.TabCompleter;
import net.mctitan.commands.data.Trie;

import java.lang.reflect.Method;
import java.util.List;

public class EnumerationTabCompleter<T> implements TabCompleter {
    private Method values = null;
    private Method name = null;
    private Trie choices = new Trie();
    
    public EnumerationTabCompleter(Class<T> clazz) {
        try {
            values = clazz.getMethod("values");
            name = clazz.getMethod("name");
        } catch(Exception e) {
            e.printStackTrace();
        }
        
        try {
            for(T value : (T[])values.invoke(null)) {
                String str = (String)name.invoke(value);
                choices.add(str);
            }
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
    
    public List<String> getPossibleEntries(String argument) {
        return choices.match(argument);
    }
}
