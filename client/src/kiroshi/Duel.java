package kiroshi;

import static kiroshi.Options.Control.*;

final class Duel {
    // Projeção nos eixos locais da câmera do jogador.
    static double right(double dx, double dz, double yaw) {
        double a = Math.toRadians(yaw);
        return -dx * Math.cos(a) - dz * Math.sin(a);
    }

    static double forward(double dx, double dz, double yaw) {
        double a = Math.toRadians(yaw);
        return -dx * Math.sin(a) + dz * Math.cos(a);
    }

    static boolean inRange(Options o, double distSq, double dx, double dz, double yaw) {
        double reach = o.get(REACH) / 10.0;
        if (distSq > reach * reach) return false;
        return Math.abs(Math.toDegrees(Math.atan2(right(dx, dz, yaw), forward(dx, dz, yaw))))
                <= o.get(ANGLE) * 0.5;
    }

    static float flight(float granted, Options o) {
        return granted * o.get(SPEED) / 100f;
    }
}
