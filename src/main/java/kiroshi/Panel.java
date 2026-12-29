package kiroshi;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.UUID;

final class Panel implements InventoryHolder {
    static final int EXIT = 22;
    final UUID owner;
    private final Inventory inventory;

    Panel(Fighter fighter) {
        owner = fighter.player.getUniqueId();
        inventory = Bukkit.createInventory(this, 27, "§8Kiroshi §3/ §8Habilidades");
        ItemStack frame = item(Material.STAINED_GLASS_PANE, " ");
        frame.setDurability((short) 15);
        for (int i = 0; i < 27; i++) inventory.setItem(i, frame);
        inventory.setItem(4, item(Material.NAME_TAG, "§b" + fighter.player.getName(),
                "§7Clique para ligar ou desligar.", "§7Use /kt ou agache duas vezes."));
        inventory.setItem(EXIT, item(Material.BARRIER, "§cSair da arena", "§7Desliga as habilidades."));
        refresh(fighter);
    }

    void refresh(Fighter fighter) {
        for (Ability a : Ability.values()) {
            String state = fighter.has(a) ? "§aLIGADO" : "§7DESLIGADO";
            inventory.setItem(a.slot, item(a.icon, "§f" + a.title + "  " + state, "§7" + a.hint));
        }
    }

    private static ItemStack item(Material material, String title, String... lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.setDisplayName(title);
        meta.setLore(Arrays.asList(lore));
        stack.setItemMeta(meta);
        return stack;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
