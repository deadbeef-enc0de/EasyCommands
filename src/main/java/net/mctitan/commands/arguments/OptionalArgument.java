package net.mctitan.commands.arguments;

import net.mctitan.commands.arguments.defaults.SpecialDefaultArgument;

public class OptionalArgument<T> extends Argument<T> {
    T defaultValue;
    SpecialDefaultArgument special;
    
    public OptionalArgument(String name, Class type, T defaultValue) {
        super(name,type);
        this.defaultValue = defaultValue;
        this.special = null;
    }
    
    public OptionalArgument(String name, Class type, SpecialDefaultArgument special) {
        super(name,type);
        this.defaultValue = null;
        this.special = special;
    }
    
    public void setSpecialValue(org.bukkit.entity.Player player) {
        if(special == null)
            return;
        
        this.defaultValue = (T)special.getValue(player);
    }
    
    public T defaultValue() {
        return defaultValue;
    }
    
    public SpecialDefaultArgument special() {
        return special;
    }
    
    @Override
    public void clear() {
        super.clear();
        if(special != null) {
            this.defaultValue = null;
        }
    }
    
    @Override
    public T value() {
        if(this.value != null)
            return this.value;
        
        if(this.str == null)
            return this.defaultValue;
        
        return super.value();
    }
    
    @Override
    public boolean isSet() {
        return true;
    }
}
