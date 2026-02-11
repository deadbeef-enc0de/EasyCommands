package net.mctitan.commands.arguments.defaults;

/**
 * SpecialDefaultArgument
 *
 * Base class for special default arguments
 *
 * @author Colin Barr <colin.a.barr@mctitan.net>
 */
public abstract class SpecialDefaultArgument {
    public abstract <T> T getValue(org.bukkit.entity.Player player);
}
