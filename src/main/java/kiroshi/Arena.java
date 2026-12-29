package kiroshi;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;

final class Arena {
    final Map<UUID, Fighter> members = new LinkedHashMap<>();
    private final Location center;
    private final int radius;
    private final int capacity;
    private final double range;
    private final double damage;

    Arena(Location center, int radius, int capacity, double range, double damage) {
        this.center = center.clone();
        this.radius = radius;
        this.capacity = capacity;
        this.range = range;
        this.damage = damage;
    }

    String status() {
        return "§b" + center.getWorld().getName() + " §f(" + center.getBlockX() + ", "
                + center.getBlockY() + ", " + center.getBlockZ() + ") §7| Raio " + radius
                + " | " + members.size() + "/" + capacity + " jogadores";
    }

    boolean inside(Location point) {
        return point != null && center.getWorld().equals(point.getWorld())
                && center.distanceSquared(point) <= radius * radius;
    }

    boolean eligible(Player p) {
        return p.isOnline() && !p.isDead() && p.getGameMode() == GameMode.SURVIVAL
                && p.hasPermission("kiroshi.jogar") && inside(p.getLocation());
    }

    Fighter find(Player player) {
        return members.get(player.getUniqueId());
    }

    boolean join(Player player) {
        if (!eligible(player) || find(player) != null || members.size() >= capacity) return false;
        members.put(player.getUniqueId(), new Fighter(player));
        return true;
    }

    void leave(Player player) {
        Fighter removed = members.remove(player.getUniqueId());
        if (removed != null) removed.clear();
    }

    List<Player> rivals(Player p) {
        List<Player> rivals = new ArrayList<>();
        if (find(p) == null || !eligible(p)) return rivals;
        for (Fighter fighter : members.values()) {
            Player other = fighter.player;
            if (!p.getUniqueId().equals(other.getUniqueId()) && eligible(other)
                    && p.canSee(other) && other.canSee(p)) rivals.add(other);
        }
        return rivals;
    }

    Player nearest(Player p, List<Player> rivals) {
        Location origin = p.getLocation();
        Player target = null;
        double best = range * range;
        for (Player other : rivals) {
            double distance = origin.distanceSquared(other.getLocation());
            if (distance <= best && p.hasLineOfSight(other)) {
                target = other;
                best = distance;
            }
        }
        return target;
    }

    void pulse(Fighter fighter, boolean updateRadar, boolean attack) {
        Player p = fighter.player;
        if (find(p) != fighter) return;
        boolean scan = updateRadar && fighter.has(Ability.ESP);
        boolean strike = attack && fighter.has(Ability.AURA) && p.getWorld().getPVP();
        if (!scan && !strike) return;
        List<Player> others = rivals(p);
        if (scan) fighter.radar.update(others);
        if (strike) {
            Player target = nearest(p, others);
            if (target != null) target.damage(damage, p);
        }
    }
}
