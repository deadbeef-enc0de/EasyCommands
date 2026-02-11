package net.mctitan.commands;

import java.util.Arrays;
import java.util.LinkedHashMap;

import net.mctitan.commands.arguments.Argument;
import net.mctitan.commands.arguments.OptionalArgument;

import java.util.LinkedList;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public abstract class BaseCommand implements CommandExecutor,TabCompleter {
    protected final LinkedHashMap<Integer,Argument<?>> arguments = new LinkedHashMap<>();
    protected final LinkedHashMap<String,BaseCommand> subCommands = new LinkedHashMap<>();
    protected HelpCommand help;
    protected String[] helpInfo = null;
    protected BaseCommand parent = null;
    protected final String name;
    protected boolean server = false;
    
    public BaseCommand() {
        name = null;
    }
    
    public BaseCommand(String name) {
        if(!(this instanceof HelpCommand)) {
            this.help = new HelpCommand(this);
            this.add(help);
        }
        this.name = name;
    }
    
    public final boolean server() { return server; }
    public final void server(boolean server) { this.server = server; }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Player player = null;
        if(sender instanceof org.bukkit.entity.Player) {
            player = (org.bukkit.entity.Player)sender;
        } else if(!server) {
            sender.sendMessage(ChatColor.RED+"This command is for players only!");
            return true;
        }
        
        // clear arguments before anything else since there is a return statement inbound
        for(int key : arguments.keySet()) {
            arguments.get(key).clear();
        }
        
        // check for permission to run command
        if(!hasPermission(sender)) {
            sender.sendMessage(ChatColor.RED+"You do not have permission for this command");
            return true;
        }
        
        for(int i = 0; i < args.length; ++i) {
            if(subCommands.containsKey(args[i])) {
                BaseCommand subCommand = subCommands.get(args[i]);
                args = Arrays.copyOfRange(args, i + 1, args.length);
                return subCommand.onCommand(sender, command, subCommand.name, args);
            }
            
            Argument a = arguments.get(i);
            if(a instanceof Argument) {
                a.set(args[i]);
            } else if(a instanceof OptionalArgument) {
                OptionalArgument o = (OptionalArgument)a;
                if(o.special() == null) {
                    o.set(args[i]);
                }
            }
        }
        
        // make sure all arguments have a value
        for(int key : this.arguments.keySet()) {
            Argument arg = this.arguments.get(key);
            if(!arg.isSet()) {
                sender.sendMessage(ChatColor.LIGHT_PURPLE+"Usage: "+help.usage());
                sender.sendMessage(ChatColor.GOLD+arg.name()+ChatColor.RED+" must have a value");
                return true;
            }
            
            if((arg instanceof OptionalArgument) &&
               ((OptionalArgument)arg).special() != null &&
               arg.value() == null) {
                if(player == null) {
                    sender.sendMessage(ChatColor.GOLD+arg.name()+ChatColor.RED+" must have a value");
                    return true;
                }
                ((OptionalArgument)arg).setSpecialValue(player);
            }
        }
        
        // try to run the command, and if there is an exception yell at the user
        boolean ret = true;
        try {
            if(player != null) {
                ret = runCommand(player, args);
            } else if(server) {
                ret = runServerCommand(sender, args);
            }
        } catch(Exception e) {
            sender.sendMessage(ChatColor.RED+"An internal error occured, please tell the administrative staff");
            e.printStackTrace();
        }
        
        return true;
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        Argument a = null;
        for(int i = 0; i < args.length; ++i) {
            if(subCommands.containsKey(args[i])) {
                BaseCommand subCommand = subCommands.get(args[i]);
                args = Arrays.copyOfRange(args, i + 1, args.length);
                return subCommand.onTabComplete(sender, command, subCommand.name, args);
            }
            
            a = arguments.get(i);
        }
        
        if(args.length == 0) {
            return new java.util.LinkedList<>();
        }
        
        List<String> completions = new LinkedList<>();
        for(String substr : subCommands.keySet()) {
            BaseCommand sub = subCommands.get(substr);
            if(sub instanceof HelpCommand) {
                continue;
            }
            
            if(sub.hasPermission(sender) && sub.name.startsWith(args[args.length - 1])) {
                completions.add(sub.name);
            }
        }
        
        if(a == null) {
            return completions;
        }
        
        List<String> completion = a.complete(args[args.length - 1]);
        if(completion != null) {
            completions.addAll(completion);
        }
        
        if(completions.isEmpty()) {
            return null;
        }
      
        return completions;
    }
    
    public void add(Argument argument) {
        arguments.put(arguments.size(), argument);
    }
    
    public void add(BaseCommand command) {
        command.parent = this;
        if(command.name == null || command.name.equals("")) {
            throw new NullPointerException();
        }
        subCommands.put(command.name, command);
    }
    
    public void setHelpInfo(String info) {
        this.helpInfo = new String[]{info};
    }
    
    public void setHelpInfo(String[] info) {
        this.helpInfo = info;
    }
    
    public boolean runCommand(Player player, String[] args) {
        return runCommand(player);
    }
    
    public abstract boolean runCommand(Player player);
    
    public boolean runServerCommand(CommandSender sender, String[] args) {
        return runServerCommand(sender);
    }
    
    public boolean runServerCommand(CommandSender sender) {
        return true;
    }
    
    public String permissionNode() { return null; }
    
    public boolean hasPermission(CommandSender sender) {
        return (permissionNode() == null) || sender.hasPermission(permissionNode());
    }
}
