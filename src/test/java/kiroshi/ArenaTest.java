package kiroshi;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.UUID;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArenaTest {
    // Substitutos locais para testar a lógica sem iniciar um servidor de Minecraft.
    private static World world() {
        return (World) Proxy.newProxyInstance(World.class.getClassLoader(),
                new Class<?>[]{World.class}, (self, method, args) -> {
                    if (method.getName().equals("equals")) return self == args[0];
                    if (method.getName().equals("getPVP")) return true;
                    throw new AssertionError(method.getName());
                });
    }

    private final World map = world();
    private final Arena arena = new Arena(new Location(map, 0, 0, 0), 32, 4, 3, 2);

    private class User {
        final UUID id = UUID.randomUUID();
        final Location location;
        boolean allowed, flying, hidden, dead;
        Player blocked;
        double damage;
        final Player player;

        User(int x) {
            location = new Location(map, x, 0, 0);
            player = (Player) Proxy.newProxyInstance(Player.class.getClassLoader(),
                    new Class<?>[]{Player.class}, (self, method, args) -> {
                switch (method.getName()) {
                    case "getUniqueId": return id;
                    case "isOnline":
                    case "hasPermission": return true;
                    case "getGameMode": return GameMode.SURVIVAL;
                    case "getWorld": return location.getWorld();
                    case "getLocation": return location.clone();
                    case "isDead": return dead;
                    case "equals": return self == args[0];
                    case "canSee": return !hidden;
                    case "hasLineOfSight": return blocked != args[0];
                    case "damage": damage += (double) args[0]; return null;
                    case "getAllowFlight": return allowed;
                    case "isFlying": return flying;
                    case "setFlying": flying = (boolean) args[0]; return null;
                    case "setAllowFlight": allowed = (boolean) args[0]; return null;
                    case "setFallDistance": return null;
                    default: throw new AssertionError(method.getName());
                }
            });
        }
    }

    @Test public void membershipAndBoundaries() {
        User atEdge = new User(32);
        assertTrue(arena.join(atEdge.player));
        assertFalse(arena.join(atEdge.player));
        assertFalse(arena.join(new User(33).player));
        assertFalse(arena.inside(new Location(world(), 0, 0, 0)));
        assertFalse(arena.inside(null));
        atEdge.dead = true;
        assertFalse(arena.eligible(atEdge.player));
    }

    @Test public void admissionLimitAndReentry() {
        User first = new User(0);
        assertTrue(arena.join(first.player));
        for (int i = 1; i <= 3; i++) assertTrue(arena.join(new User(i).player));
        assertFalse(arena.join(new User(4).player));
        arena.find(first.player).toggle(Ability.AURA);
        arena.leave(first.player);
        assertTrue(arena.join(first.player));
        for (Ability a : Ability.values()) assertFalse(arena.find(first.player).has(a));
    }

    @Test public void auraSelectsOnlyNearestEligibleOpponent() {
        User self = new User(0), outside = new User(1), close = new User(2), far = new User(3);
        arena.join(self.player);
        arena.join(close.player);
        arena.join(far.player);
        assertTrue(arena.rivals(outside.player).isEmpty());
        List<Player> others = arena.rivals(self.player);
        assertEquals(2, others.size());
        assertFalse(others.contains(outside.player));
        Fighter fighter = arena.find(self.player);
        arena.pulse(fighter, false, true);
        assertEquals(0, close.damage, 0);
        fighter.toggle(Ability.AURA);
        arena.pulse(fighter, false, false);
        assertEquals(0, close.damage, 0);
        arena.pulse(fighter, false, true);
        assertEquals(2, close.damage, 0);
        assertEquals(0, far.damage, 0);
        self.blocked = close.player;
        arena.pulse(fighter, false, true);
        assertEquals(2, far.damage, 0);
        far.location.setX(3.01);
        assertNull(arena.nearest(self.player, arena.rivals(self.player)));
        assertEquals(0, outside.damage, 0);
    }

    @Test public void onlyActiveVisibleRivalsAppear() {
        User self = new User(0), rival = new User(1);
        arena.join(self.player);
        arena.join(rival.player);
        rival.hidden = true;
        assertTrue(arena.rivals(self.player).isEmpty());
        rival.hidden = false;
        rival.location.setX(40);
        assertTrue(arena.rivals(self.player).isEmpty());
        rival.location.setX(2);
        arena.leave(rival.player);
        assertTrue(arena.rivals(self.player).isEmpty());
    }

    @Test public void flightIsRestoredOnExit() {
        User user = new User(0);
        arena.join(user.player);
        Fighter f = arena.find(user.player);
        f.toggle(Ability.FLY);
        assertTrue(user.allowed);
        user.flying = true;
        arena.leave(user.player);
        assertFalse(user.allowed);
        assertFalse(user.flying);
        user.allowed = user.flying = true;
        arena.join(user.player);
        arena.find(user.player).toggle(Ability.FLY);
        arena.leave(user.player);
        assertTrue(user.allowed && user.flying);
    }

    @Test public void knockbackIsSingleUseAndExpires() {
        Fighter f = new Fighter(new User(0).player);
        f.hit(0);
        assertFalse(f.consumeKnockback(0));
        f.toggle(Ability.ANTI_KB);
        f.hit(9);
        assertTrue(f.consumeKnockback(10));
        assertFalse(f.consumeKnockback(10));
        f.hit(11);
        assertFalse(f.consumeKnockback(13));
        f.hit(15);
        f.toggle(Ability.ANTI_KB);
        assertFalse(f.consumeKnockback(15));
    }

    @Test public void radarUsesRelativeBearing() {
        assertEquals("↑", Radar.bearing(0, 1, 0));
        assertEquals("←", Radar.bearing(1, 0, 0));
        assertEquals("→", Radar.bearing(-1, 0, 0));
        assertEquals("↓", Radar.bearing(0, -1, 0));
        assertEquals("↑", Radar.bearing(1, 0, -90));
        assertEquals("•", Radar.bearing(0, 0, 45));
    }

    @Test public void menuSlotsAndShortcut() {
        for (Ability a : Ability.values()) assertSame(a, Ability.at(a.slot));
        assertNull(Ability.at(Panel.EXIT));
        assertNull(Ability.at(-999));
        Fighter f = new Fighter(new User(0).player);
        assertFalse(f.doubleSneak(1));
        assertFalse(f.doubleSneak(12));
        assertTrue(f.doubleSneak(17));
        assertFalse(f.doubleSneak(18));
    }
}
