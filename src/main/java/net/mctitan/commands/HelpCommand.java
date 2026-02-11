package net.mctitan.commands;

import net.mctitan.commands.arguments.Argument;
import net.mctitan.commands.arguments.OptionalArgument;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.LinkedList;

/**
 *
 * @author Colin Barr <colin.a.barr@mctitan.net>
 */
public class HelpCommand extends BaseCommand {
    private static final ChatColor GENERIC_COLOR = ChatColor.LIGHT_PURPLE;
    private static final ChatColor HELP_COLOR = ChatColor.GOLD;
    private static final ChatColor EXTENDED_HELP_COLOR = ChatColor.RED;
    private static final ChatColor COMMAND_COLOR = ChatColor.GOLD;
    private static final ChatColor SUB_COMMAND_COLOR = ChatColor.AQUA;
    private static final ChatColor ARGUMENT_COLOR = ChatColor.GREEN;
    private static final ChatColor OPTIONAL_COLOR = ChatColor.GRAY;
    private static final int COMMANDS_PER_PAGE = 5;
    
    private BaseCommand command;
    
    private OptionalArgument<Integer> page = new OptionalArgument<>("page", Integer.class, 1);
    
    public HelpCommand(BaseCommand command) {
        super("help");
        server(true);
        this.command = command;
        
        this.add(page);
    }
    
    @Override
    public boolean runCommand(Player player) {
        return runServerCommand(player);
    }
    
    @Override
    public boolean runServerCommand(CommandSender sender) {
        LinkedList<String> commands = help(sender);
        commands.removeFirst();
        int pages = (commands.size() + COMMANDS_PER_PAGE - 1) / COMMANDS_PER_PAGE;
        int page = this.page.value();
        if(page > pages) { page = pages; }
        if(page < 1) { page = 1; }
        
        String base = getBaseCommand();
        sender.sendMessage(" ");
        sender.sendMessage(String.format("%s======= Help (%s%d%s/%s%d%s) - [%s%s] =======",
            GENERIC_COLOR,
            HELP_COLOR, page, GENERIC_COLOR,
            HELP_COLOR, pages, GENERIC_COLOR,
            base, GENERIC_COLOR
        ));
        
        if(this.command.helpInfo != null && this.command.helpInfo.length > 0) {
            sender.sendMessage(String.format("%sHelp: %s%s",
                GENERIC_COLOR,
                HELP_COLOR, this.command.helpInfo[0]
            ));
            for(int i = 1; i < this.command.helpInfo.length; ++i) {
                sender.sendMessage(String.format("%s%s", EXTENDED_HELP_COLOR, this.command.helpInfo[i]));
            }
        }
        
        for(int i = 0; i < COMMANDS_PER_PAGE; ++i) {
            int index = (page - 1) * COMMANDS_PER_PAGE + i;
            if(index >= commands.size()) {
                break;
            }
            sender.sendMessage(commands.get(index));
        }
        
        return true;
    }
    
    public String usage() {
        String command = getBaseCommand();
        
        for(Argument arg : this.command.arguments.values()) {
            String argument;
            if(arg instanceof OptionalArgument) {
                String value = "";
                OptionalArgument oarg = (OptionalArgument)arg;
                if(oarg.defaultValue() != null) {
                    value += oarg.defaultValue();
                } else {
                    if(oarg.special() != null) {
                        value += oarg.special().getClass().getSimpleName();
                    }
                }

                if(!value.isEmpty()) {
                    argument = OPTIONAL_COLOR + "[" + arg.name() + "<" + arg.type().getSimpleName() + ">=" + value + "]";
                } else {
                    argument = OPTIONAL_COLOR + "[" + arg.name() + "<" + arg.type().getSimpleName() + ">]";
                }
            } else if(arg instanceof Argument) {
                argument = ARGUMENT_COLOR+arg.name()+"<"+arg.type().getSimpleName()+">";
            } else {
                throw new UnsupportedOperationException();
            }
            
            command += " " + argument;
        }
        
        return command;
    }
    
    public LinkedList<String> help(CommandSender sender) {
        LinkedList<String> ret = new LinkedList<>();
        
        ret.add(usage());
        for(BaseCommand sub : this.command.subCommands.values()) {
            if(sub.help == null || !sub.hasPermission(sender)) {
                continue;
            }
            
            ret.addAll(sub.help.help(sender));
        }
        
        return ret;
    }
    
    public String getBaseCommand() {
        String ret = (command.parent == null ? COMMAND_COLOR : SUB_COMMAND_COLOR) + command.name;
        BaseCommand current = command.parent;
        
        while(current != null) {
            ret = (current.parent == null ? COMMAND_COLOR : SUB_COMMAND_COLOR) + current.name + " " + ret;
            current = current.parent;
        }
        
        ret = COMMAND_COLOR+"/" + ret;
        return ret;
    }
}
