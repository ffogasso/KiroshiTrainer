package kiroshi;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.player.EntityPlayer;
import static kiroshi.Options.Control.*;
import static kiroshi.Options.Feature.*;

final class Radar extends Gui {
    static void draw(Minecraft mc, Options opts, List<EntityPlayer> visible, int width) {
        FontRenderer font = mc.field_71466_p;
        int mint = 0xff69f3ca, white = 0xffedf5ff;
        StringBuilder modes = new StringBuilder("Kiroshi");
        if (opts.on(AURA)) modes.append("  Aura");
        if (opts.on(STEP)) modes.append("  Passo");
        if (opts.on(FLY)) modes.append(mc.field_71439_g.field_71075_bZ.field_75101_c ? "  Fly" : "  Fly N/D");
        if (opts.on(ESP)) modes.append("  ESP");
        font.func_175063_a(modes.toString(), 7, 7, mint);
        if (!opts.on(ESP)) return;
        int size = opts.get(SIZE), range = opts.get(RANGE), mode = opts.get(SHOW);
        int cx = width - 8 - size / 2, cy = 8 + size / 2;
        boolean map = mode != 1;
        if (map) {
            func_73734_a(width - 8 - size, 8, width - 8, 8 + size, 0xc8101821);
            func_73734_a(cx, 8, cx + 1, 8 + size, 0xff354459);
            func_73734_a(width - 8 - size, cy, width - 8, cy + 1, 0xff354459);
            func_73734_a(cx - 1, cy - 1, cx + 2, cy + 2, mint);
            func_73734_a(cx, cy - 4, cx + 1, cy, mint);
        }
        EntityPlayer me = mc.field_71439_g;
        int line = map ? 14 + size : 20;
        for (EntityPlayer p : visible) {
            double distance = me.func_70032_d(p);
            if (distance > range) continue;
            if (map) {
                double dx = p.field_70165_t - me.field_70165_t, dz = p.field_70161_v - me.field_70161_v;
                double scale = (size / 2 - 3.0) / range;
                int x = cx + (int) Math.round(scale * Duel.right(dx, dz, me.field_70177_z));
                int y = cy - (int) Math.round(scale * Duel.forward(dx, dz, me.field_70177_z));
                func_73734_a(x - 1, y - 1, x + 2, y + 2, 0xffff886f);
            }
            if (mode != 0 && line < (map ? 14 + size : 20) + 60) {
                String row = p.func_70005_c_() + "  " + Math.round(distance) + " m";
                font.func_175063_a(row, width - 8 - font.func_78256_a(row), line, white);
                line += 10;
            }
        }
    }
}
