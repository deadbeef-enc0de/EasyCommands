package net.mctitan.commands.arguments.defaults;

import org.bukkit.entity.Player;

/**
 * AmountInHand
 *
 * [insert description here]
 *
 * @author Colin Barr <colin.a.barr@mctitan.net>
 */
public class AmountInHand extends SpecialDefaultArgument {
    @Override
    public <T> T getValue(Player player) {
        return (T)(Integer)player.getInventory().getItemInHand().getAmount();
    }
}
