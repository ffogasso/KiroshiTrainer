package kiroshi;

import org.bukkit.Material;

enum Ability {
    AURA(10, "KillAura", Material.IRON_SWORD, "Ataca o rival visível mais próximo."),
    ANTI_KB(12, "AntiKB", Material.ANVIL, "Bloqueia o recuo de golpes diretos."),
    ESP(14, "ESP", Material.COMPASS, "Mostra direção e distância dos rivais."),
    FLY(16, "Fly", Material.FEATHER, "Toque duas vezes no pulo para voar.");

    final int slot;
    final String title;
    final Material icon;
    final String hint;

    Ability(int slot, String title, Material icon, String hint) {
        this.slot = slot;
        this.title = title;
        this.icon = icon;
        this.hint = hint;
    }

    static Ability at(int slot) {
        for (Ability a : values()) {
            if (a.slot == slot) return a;
        }
        return null;
    }
}
