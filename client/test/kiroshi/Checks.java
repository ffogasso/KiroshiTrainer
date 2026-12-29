package kiroshi;

import java.nio.file.*;
import java.util.UUID;
import static kiroshi.Options.Control.*;
import static kiroshi.Options.Feature.*;

public final class Checks {
    private static int count;
    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
        count++;
    }

    public static void main(String[] args) throws Exception {
        Options o = new Options();
        check(o.enabled.isEmpty() && o.rivals.isEmpty(), "initial state");
        for (Options.Control c : Options.Control.values()) {
            o.slide(c, -0.5);
            check(o.get(c) == c.low, "min " + c);
            o.slide(c, 1.5);
            check(o.get(c) == c.high, "max " + c);
            o.reset(c.group);
            check(o.get(c) == c.initial && !c.format(c.initial).isEmpty(), "reset " + c);
        }
        UUID test = UUID.randomUUID();
        o.select(test);
        check(o.rivals.contains(test), "rival added");
        o.select(test);
        check(o.rivals.isEmpty(), "rival removed");
        o.select(test);
        o.toggle(AURA);
        o.toggle(ESP);
        check(o.on(AURA) && o.on(ESP), "two toggles");
        o.set(DELAY, 17);
        o.set(SIZE, 53);
        o.reset(ESP);
        check(o.get(DELAY) == 17 && o.get(SIZE) == 72, "independent reset");
        o.disconnect();
        check(o.rivals.isEmpty() && o.enabled.isEmpty() && o.get(DELAY) == 17, "session boundary");
        check(Duel.inRange(o, 9, 0, 3, 0), "at reach");
        check(!Duel.inRange(o, 9.01, 0, 3, 0), "out of reach");
        check(!Duel.inRange(o, 1, 0, -1, 0), "behind");
        check(Duel.inRange(o, 1, 1, 0, -90), "rotated");
        check(Duel.right(-1, 0, 0) > 0.99 && Duel.forward(0, -1, 180) > 0.99, "axes");
        o.set(ANGLE, 360);
        check(Duel.inRange(o, 1, 0, -1, 0), "full angle");
        o.set(SPEED, 50);
        check(Math.abs(Duel.flight(0.05f, o) - 0.025f) < 0.00001f, "flight factor");
        o.set(SPEED, 200);
        check(Duel.flight(0.05f, o) <= 0.05f, "flight limit");
        Path tmp = Files.createTempFile("kiroshi-test", ".properties");
        try {
            o.save(tmp);
            Options copy = new Options();
            copy.load(tmp);
            check(copy.get(ANGLE) == 360 && copy.get(DELAY) == 17, "saved");
            Files.write(tmp, "ANGLE=abc\nDELAY=-1\nSPEED=20000".getBytes("UTF-8"));
            copy.load(tmp);
            check(copy.get(ANGLE) == 90 && copy.get(DELAY) == 3 && copy.get(SPEED) == 100, "bad values");
        } finally {
            Files.deleteIfExists(tmp);
        }
        System.out.println(count + " checks OK");
    }
}
