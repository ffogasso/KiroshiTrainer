package kiroshi;

import java.io.*;
import java.nio.file.*;
import java.util.*;

final class Options {
    enum Feature {
        AURA("KillAura", "Ataque no alcance normal"),
        STEP("AntiKB", "Contrapasso após o golpe"),
        ESP("ESP", "Radar de rivais visíveis"),
        FLY("Fly", "Voo autorizado pelo servidor");

        final String title, hint;
        Feature(String title, String hint) { this.title = title; this.hint = hint; }
    }

    enum Control {
        REACH(Feature.AURA, "Alcance", 10, 30, 30, ""),
        DELAY(Feature.AURA, "Intervalo", 3, 20, 10, " ticks"),
        ANGLE(Feature.AURA, "Campo de visão", 15, 360, 90, "°"),
        DURATION(Feature.STEP, "Duração", 1, 6, 3, " ticks"),
        RESPONSE(Feature.STEP, "Impulso mínimo", 1, 10, 2, ""),
        RANGE(Feature.ESP, "Raio", 4, 64, 24, " m"),
        SHOW(Feature.ESP, "Exibição", 0, 2, 2, ""),
        SIZE(Feature.ESP, "Tamanho", 48, 100, 72, " px"),
        SPEED(Feature.FLY, "Velocidade", 10, 100, 100, "%");

        final Feature group;
        final String title, suffix;
        final int low, high, initial;
        Control(Feature group, String title, int low, int high, int initial, String suffix) {
            this.group = group; this.title = title; this.low = low;
            this.high = high; this.initial = initial; this.suffix = suffix;
        }
        String format(int n) {
            if (this == SHOW) return n == 0 ? "Mapa" : n == 1 ? "Lista" : "Ambos";
            if (this == REACH) return (n / 10) + "," + (n % 10) + " m";
            if (this == RESPONSE) return String.format(Locale.ROOT, "%.2f", n * 0.05).replace('.', ',');
            return n + suffix;
        }
    }

    final Set<UUID> rivals = new HashSet<>();
    final EnumSet<Feature> enabled = EnumSet.noneOf(Feature.class);
    private final EnumMap<Control, Integer> values = new EnumMap<>(Control.class);

    void disconnect() { enabled.clear(); rivals.clear(); }
    boolean on(Feature f) { return enabled.contains(f); }
    void toggle(Feature f) { if (!enabled.remove(f)) enabled.add(f); }
    void select(UUID id) { if (!rivals.remove(id)) rivals.add(id); }
    int get(Control c) { return values.getOrDefault(c, c.initial); }
    void set(Control c, int n) { values.put(c, Math.min(c.high, Math.max(c.low, n))); }
    void slide(Control c, double x) {
        double fraction = Math.max(0, Math.min(1, x));
        set(c, c.low + (int) Math.round((c.high - c.low) * fraction));
    }
    void reset(Feature f) {
        for (Control c : Control.values()) if (c.group == f) values.remove(c);
    }
    void load(Path file) throws IOException {
        if (!Files.isRegularFile(file)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) { p.load(in); }
        for (Control c : Control.values()) {
            try { set(c, Integer.parseInt(p.getProperty(c.name(), Integer.toString(c.initial)))); }
            catch (NumberFormatException e) { values.remove(c); }
        }
    }
    void save(Path file) throws IOException {
        Properties p = new Properties();
        for (Control c : Control.values()) p.setProperty(c.name(), Integer.toString(get(c)));
        Files.createDirectories(file.getParent());
        try (OutputStream out = Files.newOutputStream(file)) { p.store(out, "Kiroshi 1.8.9"); }
    }
}
