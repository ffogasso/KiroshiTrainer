package kiroshi;

import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.network.NetworkPlayerInfo;
import org.lwjgl.input.Keyboard;
import kiroshi.Options.Control;
import kiroshi.Options.Feature;

final class Menu extends GuiScreen {
    private static final int MINT = 0xff69f3ca, TEXT = 0xfff1f6fb, MUTED = 0xffa0b3c9;
    private static final int BASE = 0xff101821, CARD = 0xff1b2938, SELECT = 0xff20413f;
    private static final int WIDTH = 310, HEIGHT = 218, PER_PAGE = 6;
    private final Kiroshi app;
    private final Options options;
    private final List<GameProfile> roster = new ArrayList<>();
    private int left, top, page;
    private Feature selected;
    private Control dragging;

    Menu(Kiroshi app) {
        this.app = app;
        this.options = app.options;
    }

    @Override public void func_73866_w_() {
        left = (field_146294_l - WIDTH) / 2;
        top = (field_146295_m - HEIGHT) / 2;
        roster.clear();
        if (field_146297_k.func_147114_u() == null || field_146297_k.field_71439_g == null) return;
        for (NetworkPlayerInfo player : field_146297_k.func_147114_u().func_175106_d()) {
            GameProfile profile = player.func_178845_a();
            if (profile.getId() != null && profile.getName() != null
                    && !profile.getId().equals(field_146297_k.field_71439_g.func_110124_au())) roster.add(profile);
        }
        roster.sort(Comparator.comparing(GameProfile::getName, String.CASE_INSENSITIVE_ORDER));
        page = Math.min(page, lastPage());
    }

    private int lastPage() { return Math.max(0, (roster.size() - 1) / PER_PAGE); }
    private void box(int x, int y, int w, int h, int color) {
        func_73734_a(left + x, top + y, left + x + w, top + y + h, color);
    }
    private void label(String text, int x, int y, int color) {
        field_146289_q.func_78276_b(text, left + x, top + y, color);
    }
    private void right(String s, int x, int y, int color) {
        label(s, x - field_146289_q.func_78256_a(s), y, color);
    }

    @Override public void func_73863_a(int mx, int my, float partial) {
        int x = mx - left, y = my - top;
        func_73734_a(0, 0, field_146294_l, field_146295_m, 0x99030910);
        box(0, 0, WIDTH, HEIGHT, BASE);
        box(0, 0, WIDTH, 2, MINT);
        box(0, 2, WIDTH, 26, 0xff182432);
        label("§lKIROSHI", 10, 11, MINT);
        label("1.8.9", 68, 11, MUTED);
        if (field_146297_k.field_71439_g != null)
            right(field_146297_k.field_71439_g.func_70005_c_(), 299, 11, TEXT);
        sidebar("Rivais", 0, selected == null, x, y, Integer.toString(options.rivals.size()));
        for (Feature f : Feature.values())
            sidebar(f.title, f.ordinal() + 1, selected == f, x, y, options.on(f) ? "ON" : "-");
        if (selected == null) list(x, y);
        else editor();
        box(0, 196, WIDTH, 1, CARD);
        label("ESC  Voltar ao jogo", 10, 204, MUTED);
        right("Ajustes salvos ao fechar", 299, 204, MUTED);
    }

    private void sidebar(String title, int i, boolean active, int x, int y, String value) {
        int pos = 36 + i * 31;
        boolean over = x >= 8 && x < 101 && y >= pos && y < pos + 26;
        box(8, pos, 93, 26, active ? SELECT : over ? 0xff29394b : CARD);
        if (active) box(8, pos, 2, 26, MINT);
        label(title, 15, pos + 9, active ? MINT : TEXT);
        right(value, 95, pos + 9, value.equals("-") ? MUTED : MINT);
    }

    private void list(int x, int y) {
        label("§lRivais da partida", 111, 39, TEXT);
        label("Clique para marcar ou desmarcar.", 111, 53, MUTED);
        if (roster.isEmpty()) label("Nenhum outro jogador online.", 111, 80, MUTED);
        for (int row = 0; row < PER_PAGE && page * PER_PAGE + row < roster.size(); row++) {
            GameProfile p = roster.get(page * PER_PAGE + row);
            boolean marked = options.rivals.contains(p.getId());
            int line = 67 + row * 17;
            box(111, line, 190, 15, marked ? SELECT :
                    x >= 111 && x < 301 && y >= line && y < line + 15 ? 0xff29394b : CARD);
            label(p.getName(), 117, line + 4, TEXT);
            right(marked ? "OK" : "+", 293, line + 4, marked ? MINT : MUTED);
        }
        label("<", 114, 177, page > 0 ? MINT : MUTED);
        label((page + 1) + " / " + (lastPage() + 1), 134, 177, TEXT);
        label(">", 181, 177, page < lastPage() ? MINT : MUTED);
        right("Limpar", 299, 177, MUTED);
    }

    private void editor() {
        boolean active = options.on(selected);
        label("§l" + selected.title, 111, 39, TEXT);
        box(232, 35, 69, 17, active ? SELECT : CARD);
        label(active ? "DESLIGAR" : "LIGAR", 241, 40, active ? MINT : TEXT);
        label(selected.hint, 111, 56, MUTED);
        int y = 76;
        for (Control c : Control.values()) {
            if (c.group != selected) continue;
            int n = options.get(c);
            label(c.title, 111, y, TEXT);
            right(c.format(n), 300, y, MINT);
            int fill = Math.round(158f * (n - c.low) / (c.high - c.low));
            label("-", 111, y + 12, MUTED);
            box(126, y + 15, 158, 3, 0xff354459);
            box(126, y + 15, fill, 3, MINT);
            box(124 + fill, y + 12, 4, 9, TEXT);
            label("+", 294, y + 12, MUTED);
            y += 30;
        }
        if (selected == Feature.FLY)
            label(field_146297_k.field_71439_g != null && field_146297_k.field_71439_g.field_71075_bZ.field_75101_c
                    ? "Pule duas vezes para voar." : "Voo indisponível neste modo.", 111, 123, MUTED);
        if (selected == Feature.STEP) label("Solte as teclas de movimento.", 111, 145, MUTED);
        if (options.rivals.isEmpty() && (selected == Feature.AURA || selected == Feature.ESP))
            label("Marque rivais", 111, 177, 0xffffbc70);
        right("Restaurar", 299, 177, MUTED);
    }

    @Override protected void func_73864_a(int mx, int my, int button) {
        int x = mx - left, y = my - top;
        dragging = null;
        if (x >= 8 && x < 101 && y >= 36 && y < 191 && (y - 36) % 31 < 26) {
            int item = (y - 36) / 31;
            selected = item == 0 ? null : Feature.values()[item - 1];
            if (button == 1 && selected != null) options.toggle(selected);
            return;
        }
        if (button != 0 || x < 111 || x >= 301) return;
        if (selected == null) {
            if (y >= 67 && y < 169 && (y - 67) % 17 < 15) {
                int index = page * PER_PAGE + (y - 67) / 17;
                if (index < roster.size()) options.select(roster.get(index).getId());
            } else if (y >= 172 && y <= 190) {
                if (x < 130) page = Math.max(0, page - 1);
                if (x >= 171 && x < 199) page = Math.min(lastPage(), page + 1);
                if (x >= 247) options.rivals.clear();
            }
            return;
        }
        if (x >= 232 && y >= 35 && y < 52) options.toggle(selected);
        else if (x >= 241 && y >= 171 && y < 191) options.reset(selected);
        else {
            int track = 88;
            for (Control c : Control.values()) {
                if (c.group != selected) continue;
                if (y >= track - 3 && y < track + 12) {
                    if (x < 122) options.set(c, options.get(c) - 1);
                    else if (x >= 290) options.set(c, options.get(c) + 1);
                    else { dragging = c; options.slide(c, (x - 126) / 158.0); }
                    return;
                }
                track += 30;
            }
        }
    }

    @Override protected void func_146273_a(int x, int y, int button, long elapsed) {
        if (button == 0 && dragging != null) options.slide(dragging, (x - left - 126) / 158.0);
    }
    @Override protected void func_146286_b(int x, int y, int button) { dragging = null; }
    @Override protected void func_73869_a(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE || key == Keyboard.KEY_K) field_146297_k.func_147108_a(null);
    }
    @Override public void func_146281_b() { app.save(); }
    @Override public boolean func_73868_f() { return false; }
}
