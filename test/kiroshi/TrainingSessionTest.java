package kiroshi;

public final class TrainingSessionTest {
    public static void main(String[] args) {
        TrainingSession session = new TrainingSession();
        check(session.getAttempts() == 0 && session.getAccuracy() == 0.0, "sessão vazia");
        check(session.record("AAEAAA"), "sequência válida");
        check(session.getAttempts() == 6 && session.getHits() == 5
                && session.getMisses() == 1, "contadores");
        check(Math.abs(session.getAccuracy() - 83.333333) < 0.000001, "precisão");
        check(session.getCurrentCombo() == 3 && session.getBestCombo() == 3, "combo inicial");

        check(session.record("a"), "letra minúscula");
        check(session.getCurrentCombo() == 4 && session.getBestCombo() == 4,
                "combo continua entre entradas");
        session.record("ee");
        check(session.getCurrentCombo() == 0 && session.getBestCombo() == 4,
                "erro encerra apenas o combo atual");

        check(!session.record("AA?") && !session.record("A E")
                && !session.record("") && !session.record(null), "entradas inválidas");
        check(session.getAttempts() == 9 && session.getHits() == 6
                && session.getCurrentCombo() == 0 && session.getBestCombo() == 4,
                "entrada inválida preserva os contadores");

        TrainingSession another = new TrainingSession();
        another.record("AAA");
        check(another.getAccuracy() == 100.0 && session.getHits() == 6, "sessões independentes");
        System.out.println("Todos os testes passaram.");
    }

    private static void check(boolean condition, String scenario) {
        if (!condition) {
            throw new AssertionError(scenario);
        }
    }
}
