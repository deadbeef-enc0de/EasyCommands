package net.mctitan.commands.arguments.defaults;

import org.bukkit.entity.Player;

/**
 * SelfPlayer
 *
 * [insert description here]
 *
 * @author Colin Barr <colin.a.barr@mctitan.net>
 */
public class SelfPlayer extends SpecialDefaultArgument {
    @Override
    public <T> T getValue(Player player) {
        return (T)player;
    }
}
