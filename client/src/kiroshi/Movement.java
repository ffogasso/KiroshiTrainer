package kiroshi;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import static kiroshi.Options.Feature.*;
import static kiroshi.Options.Control.*;

final class Movement {
    private KeyBinding pressed;
    private EntityPlayerSP owner;
    private float original, applied;
    private int hurt, remaining;

    void release() {
        if (pressed != null) {
            KeyBinding.func_74510_a(pressed.func_151463_i(), GameSettings.func_100015_a(pressed));
            pressed = null;
        }
    }

    private void restoreSpeed() {
        if (owner != null && owner.field_71075_bZ.func_75093_a() == applied) {
            owner.field_71075_bZ.func_75092_a(original);
        }
        owner = null;
    }

    void reset() {
        release();
        restoreSpeed();
        remaining = hurt = 0;
    }

    void beforeTick(Minecraft mc, Options o) {
        EntityPlayerSP p = mc.field_71439_g;
        if (o.on(FLY) && p.field_71075_bZ.field_75101_c && p.field_71075_bZ.field_75100_b) {
            if (owner != p) restoreSpeed();
            float current = p.field_71075_bZ.func_75093_a();
            if (owner == null || current != applied) original = current;
            owner = p;
            applied = Duel.flight(original, o);
            p.field_71075_bZ.func_75092_a(applied);
        } else restoreSpeed();

        // O contrapasso usa a tecla normal de movimento. Nunca reescreve o impulso recebido.
        if (p.field_70737_aN > hurt && o.on(STEP)) remaining = o.get(DURATION);
        hurt = p.field_70737_aN;
        if (!o.on(STEP) || remaining <= 0) return;
        remaining--;
        GameSettings g = mc.field_71474_y;
        if (p.field_71075_bZ.field_75100_b || p.func_70115_ae() || p.func_70093_af()
                || g.field_74351_w.func_151470_d() || g.field_74368_y.func_151470_d()
                || g.field_74370_x.func_151470_d() || g.field_74366_z.func_151470_d()) return;
        double x = p.field_70159_w, z = p.field_70179_y;
        if (Math.hypot(x, z) < o.get(RESPONSE) * 0.05) return;
        double side = Duel.right(x, z, p.field_70177_z), front = Duel.forward(x, z, p.field_70177_z);
        KeyBinding direction = Math.abs(front) >= Math.abs(side)
                ? (front > 0 ? g.field_74368_y : g.field_74351_w)
                : (side > 0 ? g.field_74370_x : g.field_74366_z);
        if (direction.func_151463_i() > 0) {
            pressed = direction;
            KeyBinding.func_74510_a(direction.func_151463_i(), true);
        }
    }
}
