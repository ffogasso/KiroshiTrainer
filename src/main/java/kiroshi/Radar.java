package kiroshi;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.util.Vector;

/** Mostra apenas os participantes selecionados pela arena para este observador. */
final class Radar {
    private static final String[] DIRECTIONS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};
    private final Player viewer;
    private final Scoreboard original;
    private final Scoreboard board;
    private final Objective distances;

    Radar(Player viewer) {
        this.viewer = viewer;
        original = viewer.getScoreboard();
        board = Bukkit.getScoreboardManager().getNewScoreboard();
        distances = board.registerNewObjective("kt_radar", "dummy");
        distances.setDisplayName("§bKiroshi §7/ blocos");
        distances.setDisplaySlot(DisplaySlot.SIDEBAR);
        viewer.setScoreboard(board);
    }

    static String bearing(double dx, double dz, float yaw) {
        if (dx == 0 && dz == 0) return "•";
        double relative = Math.toDegrees(Math.atan2(-dx, dz)) - yaw;
        return DIRECTIONS[Math.floorMod((int) Math.round(relative / 45.0), 8)];
    }

    void update(List<Player> rivals) {
        Location origin = viewer.getLocation();
        Set<String> old = new HashSet<>(board.getEntries());
        for (Player other : rivals) {
            Location loc = other.getLocation();
            Vector delta = loc.toVector().subtract(origin.toVector());
            String arrow = bearing(delta.getX(), delta.getZ(), origin.getYaw());
            String height = delta.getY() > 2 ? " §a+" : delta.getY() < -2 ? " §c-" : "";
            String row = "§b" + arrow + " §f" + other.getName() + height;
            old.remove(row);
            distances.getScore(row).setScore((int) Math.round(delta.length()));
            // A partícula indica a direção na tela, sem alterar blocos ou entidades.
            Location eye = viewer.getEyeLocation();
            Vector ray = other.getEyeLocation().toVector().subtract(eye.toVector());
            if (ray.lengthSquared() > 0.01 && ray.dot(eye.getDirection()) > 0) {
                Location mark = eye.add(ray.normalize().multiply(1.3));
                viewer.spigot().playEffect(mark, Effect.COLOURED_DUST, 0, 0,
                        0, 0, 0, 0, 1, 8);
            }
        }
        for (String row : old) board.resetScores(row);
    }

    void close() {
        if (viewer.getScoreboard() == board) viewer.setScoreboard(original);
    }
}
