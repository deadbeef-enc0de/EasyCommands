package net.mctitan.commands.arguments;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

import net.mctitan.commands.completers.EmptyCompleter;
import net.mctitan.commands.completers.EnumerationTabCompleter;
import net.mctitan.commands.TabCompleter;
import net.mctitan.commands.completers.FloatingPointCompleter;
import net.mctitan.commands.completers.IntegerCompleter;

public class Argument<T> {
    String name;
    Class type;
    String str;
    T value;
    TabCompleter completer;
    
    public Argument(String name, Class<T> type) {
        this.name = name;
        this.type = type;
        
        if(this.type.isEnum()) {
            completer = new EnumerationTabCompleter<T>(type);
        } else if(type == Long.class || type == Integer.class || type == Short.class) {
            completer = new IntegerCompleter();
        } else if(type == Float.class || type == Double.class) {
            completer = new FloatingPointCompleter();
        } else {
            completer = new EmptyCompleter();
        }
    }
    
    public String name() {
        return name;
    }
    
    public Class type() {
        return type;
    }
    
    public String str() { return this.str; }
    
    public void set(String str) {
        this.str = str;
    }
    
    public boolean isSet() {
        return str != null;
    }
    
    public List<String> complete(String argument) {
        if(completer == null) {
            return null;
        }
        
        return completer.getPossibleEntries(argument);
    }
    
    public void completer(TabCompleter completer) { this.completer = completer; }
    
    public void clear() {
        this.str = null;
        this.value = null;
    }
    
    public T value() {
        if(this.value != null)
            return this.value;
        
        if(type == String.class) {
            this.value = (T)str;
            return this.value;
        }

        Object _value = null;
        try {
            Method method = type.getMethod("valueOf", String.class);
            _value = method.invoke(null, str);
        } catch(NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {}
        
        this.value = (T)_value;
        return this.value;
    }
}
