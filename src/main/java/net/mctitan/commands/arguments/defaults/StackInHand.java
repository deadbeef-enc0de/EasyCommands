package net.mctitan.commands.arguments.defaults;

import org.bukkit.entity.Player;

/**
 * StackInHand
 *
 * [insert description here]
 *
 * @author Colin Barr <colin.a.barr@mctitan.net>
 */
public class StackInHand extends SpecialDefaultArgument {
    @Override
    public <T> T getValue(Player player) {
        return (T)player.getInventory().getItemInHand();
    }
}
