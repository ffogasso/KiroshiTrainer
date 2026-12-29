package kiroshi;

import java.util.ArrayList;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerVelocityEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

public final class KiroshiPlugin extends JavaPlugin implements Listener {
    private static final String TAG = "§3[Kiroshi] §f";
    private Arena arena;
    private long tick;
    private int interval;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        interval = bounded("aura.intervalo-ticks", 12, 10, 200);
        Bukkit.getPluginManager().registerEvents(this, this);
        Bukkit.getScheduler().runTaskTimer(this, this::update, 1L, 1L);
    }

    private int bounded(String path, int fallback, int min, int max) {
        return Math.min(max, Math.max(min, getConfig().getInt(path, fallback)));
    }

    @Override
    public void onDisable() {
        closeArena();
    }

    private void update() {
        tick++;
        Arena current = arena;
        if (current == null || current.members.isEmpty()) return;
        // Um ataque pode disparar PlayerDeathEvent e remover alguém durante a rodada.
        for (Fighter f : new ArrayList<>(current.members.values())) {
            if (arena != current) return;
            if (!current.eligible(f.player)) leave(f.player);
            else current.pulse(f, tick % 5 == 0, tick % interval == 0);
        }
    }

    private void leave(Player player) {
        if (arena == null || arena.find(player) == null) return;
        arena.leave(player);
        if (player.getOpenInventory().getTopInventory().getHolder() instanceof Panel) {
            player.closeInventory();
        }
        player.sendMessage(TAG + "Você saiu da arena.");
    }

    private void closeArena() {
        if (arena == null) return;
        for (Fighter fighter : new ArrayList<>(arena.members.values())) leave(fighter.player);
        arena = null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String action = args.length == 0 ? "menu" : args[0].toLowerCase(Locale.ROOT);
        if (args.length > 1) return false;
        if (("abrir".equals(action) || "fechar".equals(action))
                && !sender.hasPermission("kiroshi.admin")) {
            sender.sendMessage(TAG + "Somente o administrador pode abrir ou fechar a arena.");
            return true;
        }
        if ("fechar".equals(action)) {
            closeArena();
            sender.sendMessage(TAG + "Arena fechada.");
            return true;
        }
        if ("status".equals(action)) {
            sender.sendMessage(TAG + (arena == null ? "Arena fechada." : arena.status()));
            return true;
        }
        if (!(sender instanceof Player)) {
            sender.sendMessage(TAG + "Use esse comando dentro do jogo.");
            return true;
        }
        Player p = (Player) sender;
        if ("abrir".equals(action)) {
            if (arena != null) {
                p.sendMessage(TAG + "Já existe uma arena. Use /kt status.");
            } else if (!p.getWorld().getPVP()) {
                p.sendMessage(TAG + "O PvP está desligado neste mundo.");
            } else {
                arena = new Arena(p.getLocation(), bounded("raio", 32, 5, 128),
                        bounded("limite-jogadores", 12, 2, 16),
                        Math.max(1, Math.min(5, getConfig().getDouble("aura.alcance", 3))),
                        Math.max(0.5, Math.min(10, getConfig().getDouble("aura.dano", 2))));
                p.sendMessage(TAG + arena.status());
                p.sendMessage(TAG + "Arena aberta. Para jogar, cada pessoa usa /kt entrar.");
            }
            return true;
        }
        if (arena == null) {
            p.sendMessage(TAG + "Arena fechada. Um administrador pode usar /kt abrir.");
        } else if ("sair".equals(action)) {
            if (arena.find(p) == null) p.sendMessage(TAG + "Você já está fora.");
            else leave(p);
        } else if ("entrar".equals(action) || "menu".equals(action)) {
            if (!arena.eligible(p)) {
                p.sendMessage(TAG + "Entre no raio em Sobrevivência com permissão para jogar.");
                p.sendMessage(TAG + arena.status());
            } else if (arena.find(p) == null && !"entrar".equals(action)) {
                p.sendMessage(TAG + "Use /kt entrar para participar do PvP com habilidades.");
            } else if (arena.find(p) == null && !arena.join(p)) {
                p.sendMessage(TAG + "Arena lotada.");
            } else {
                p.openInventory(new Panel(arena.find(p)).getInventory());
            }
        } else return false;
        return true;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSneak(PlayerToggleSneakEvent e) {
        Player p = e.getPlayer();
        if (!e.isSneaking() || arena == null) return;
        Fighter f = arena.find(p);
        if (f == null || !f.doubleSneak(tick)) return;
        Bukkit.getScheduler().runTask(this, () -> {
            if (arena != null && arena.find(p) == f && arena.eligible(p)
                    && p.getOpenInventory().getType() == InventoryType.CRAFTING) {
                p.openInventory(new Panel(f).getInventory());
            }
        });
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof Panel) e.setCancelled(true);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        InventoryHolder holder = e.getView().getTopInventory().getHolder();
        if (!(holder instanceof Panel)) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player) || arena == null) return;
        Player p = (Player) e.getWhoClicked();
        Panel panel = (Panel) holder;
        Fighter f = arena.find(p);
        if (f == null || !panel.owner.equals(p.getUniqueId())) return;
        int slot = e.getRawSlot();
        if (slot != Panel.EXIT && Ability.at(slot) == null) return;
        // A API de inventário exige adiar o fechamento até o próximo tick.
        Bukkit.getScheduler().runTask(this, () -> {
            if (arena == null || arena.find(p) != f) return;
            if (slot == Panel.EXIT || !arena.eligible(p)) {
                leave(p);
                return;
            }
            Ability ability = Ability.at(slot);
            if (ability == null || p.getOpenInventory().getTopInventory().getHolder() != panel) return;
            f.toggle(ability);
            panel.refresh(f);
            p.sendMessage(TAG + ability.title + (f.has(ability) ? " §aligado" : " §7desligado"));
        });
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void separatePlayers(EntityDamageByEntityEvent e) {
        if (arena == null || !(e.getEntity() instanceof Player)) return;
        Object source = e.getDamager();
        if (source instanceof Projectile) source = ((Projectile) source).getShooter();
        if (!(source instanceof Player)) return;
        Player attacker = (Player) source;
        Player victim = (Player) e.getEntity();
        if (arena.find(attacker) == null && arena.find(victim) == null) return;
        if (arena.find(attacker) == null || arena.find(victim) == null
                || !arena.eligible(attacker) || !arena.eligible(victim)) e.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent e) {
        if (arena == null || !(e.getEntity() instanceof Player) || !(e.getDamager() instanceof Player)
                || e.getCause() != DamageCause.ENTITY_ATTACK || e.getFinalDamage() <= 0) return;
        Fighter target = arena.find((Player) e.getEntity());
        if (target != null && arena.find((Player) e.getDamager()) != null) target.hit(tick);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onVelocity(PlayerVelocityEvent e) {
        if (arena == null) return;
        Fighter f = arena.find(e.getPlayer());
        if (f != null && arena.eligible(f.player) && f.consumeKnockback(tick)) {
            e.setVelocity(new Vector());
        }
    }

    @EventHandler public void onQuit(PlayerQuitEvent e) { leave(e.getPlayer()); }
    @EventHandler public void onDeath(PlayerDeathEvent e) { leave(e.getEntity()); }
    @EventHandler public void onWorld(PlayerChangedWorldEvent e) { leave(e.getPlayer()); }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMode(PlayerGameModeChangeEvent e) { leave(e.getPlayer()); }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent e) {
        if (arena != null && !arena.inside(e.getTo())) leave(e.getPlayer());
    }
}
