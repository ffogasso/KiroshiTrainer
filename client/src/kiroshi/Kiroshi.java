package kiroshi;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import static kiroshi.Options.Feature.*;
import static kiroshi.Options.Control.*;

@Mod(modid = "kiroshitrainer", name = "Kiroshi Trainer", version = "0.3.0",
        acceptedMinecraftVersions = "[1.8.9]", clientSideOnly = true, acceptableRemoteVersions = "*")
public final class Kiroshi {
    final Options options = new Options();
    private final KeyBinding menu = new KeyBinding("Kiroshi  /  Menu", Keyboard.KEY_K, "Kiroshi");
    private final Minecraft mc = Minecraft.func_71410_x();
    private final List<EntityPlayer> visible = new ArrayList<>();
    private final Movement movement = new Movement();
    private NetHandlerPlayClient connection;
    private Path file;
    private int cooldown;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        file = mc.field_71412_D.toPath().resolve("config/kiroshi.properties");
        try { options.load(file); }
        catch (IOException | IllegalArgumentException e) {
            System.err.println("[Kiroshi] Erro ao ler preferências: " + e.getMessage());
        }
        ClientRegistry.registerKeyBinding(menu);
        MinecraftForge.EVENT_BUS.register(this);
    }

    void save() {
        try { options.save(file); }
        catch (IOException e) {
            if (mc.field_71439_g != null) mc.field_71439_g.func_145747_a(
                    new ChatComponentText("§cKiroshi: falha ao salvar preferências."));
        }
    }

    private boolean playing() {
        return mc.field_71439_g != null && mc.field_71441_e != null && mc.field_71442_b != null
                && mc.field_71439_g.func_70089_S() && !mc.field_71439_g.func_175149_v()
                && mc.field_71462_r == null && mc.field_71415_G;
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            if (connection != mc.func_147114_u()) {
                movement.reset();
                connection = mc.func_147114_u();
                options.disconnect();
                cooldown = 0;
                visible.clear();
            }
            if (playing()) movement.beforeTick(mc, options);
            else movement.reset();
            return;
        }
        movement.release();
        if (cooldown > 0) cooldown--;
        visible.clear();
        if (menu.func_151468_f() && playing()) {
            mc.func_147108_a(new Menu(this));
            return;
        }
        if (!playing() || options.rivals.isEmpty() || (!options.on(AURA) && !options.on(ESP))) return;
        EntityPlayerSP self = mc.field_71439_g;
        for (EntityPlayer other : mc.field_71441_e.field_73010_i) {
            if (other == self || !options.rivals.contains(other.func_110124_au())) continue;
            if (!other.func_70089_S() || other.func_175149_v() || other.func_98034_c(self)
                    || self.func_142014_c(other) || !self.func_70685_l(other)) continue;
            visible.add(other);
        }
        visible.sort(Comparator.comparingDouble(self::func_70068_e));
        if (!options.on(AURA) || cooldown > 0 || self.func_71039_bw()
                || mc.field_71474_y.field_74312_F.func_151470_d()) return;
        for (EntityPlayer rival : visible) {
            if (!self.func_96122_a(rival)) continue;
            if (!Duel.inRange(options, self.func_70068_e(rival), rival.field_70165_t - self.field_70165_t,
                    rival.field_70161_v - self.field_70161_v, self.field_70177_z)) continue;
            self.func_71038_i();
            mc.field_71442_b.func_78764_a(self, rival);
            cooldown = options.get(DELAY);
            break;
        }
    }

    @SubscribeEvent
    public void overlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || !playing()
                || mc.field_71474_y.field_74319_N || options.enabled.isEmpty()) return;
        Radar.draw(mc, options, visible, event.resolution.func_78326_a());
    }
}
