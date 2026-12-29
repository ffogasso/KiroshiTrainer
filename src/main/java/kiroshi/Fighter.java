package kiroshi;

import java.util.EnumSet;
import org.bukkit.entity.Player;

final class Fighter {
    final Player player;
    private final EnumSet<Ability> enabled = EnumSet.noneOf(Ability.class);
    private boolean allowedBefore, flyingBefore;
    // O Spigot 1.8 não informa a origem no evento de velocidade.
    private long lastMelee = -1;
    private long lastSneak = -1;
    Radar radar;

    boolean doubleSneak(long tick) {
        if (lastSneak >= 0 && tick - lastSneak <= 8) {
            lastSneak = -1;
            return true;
        }
        lastSneak = tick;
        return false;
    }

    Fighter(Player player) {
        this.player = player;
    }

    boolean has(Ability ability) {
        return enabled.contains(ability);
    }

    void toggle(Ability ability) {
        if (enabled.remove(ability)) {
            if (ability == Ability.FLY) {
                if (allowedBefore) player.setAllowFlight(true);
                player.setFlying(flyingBefore && allowedBefore);
                if (!allowedBefore) player.setAllowFlight(false);
                player.setFallDistance(0);
            } else if (ability == Ability.ESP) {
                radar.close();
                radar = null;
            } else if (ability == Ability.ANTI_KB) {
                lastMelee = -1;
            }
        } else {
            if (ability == Ability.FLY) {
                allowedBefore = player.getAllowFlight();
                flyingBefore = player.isFlying();
                player.setAllowFlight(true);
            } else if (ability == Ability.ESP) {
                radar = new Radar(player);
            }
            enabled.add(ability);
        }
    }

    void hit(long tick) {
        if (has(Ability.ANTI_KB)) lastMelee = tick;
    }

    boolean consumeKnockback(long tick) {
        if (lastMelee < 0 || tick < lastMelee || tick - lastMelee > 1) return false;
        lastMelee = -1;
        return true;
    }

    void clear() {
        for (Ability ability : enabled.clone()) toggle(ability);
    }
}
