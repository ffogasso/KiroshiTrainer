package kiroshi;

/** Estatísticas de uma sessão de treino informada pelo jogador. */
public final class TrainingSession {
    private int attempts;
    private int hits;
    private int currentCombo;
    private int bestCombo;

    /** Valida a sequência inteira antes de alterar os contadores. */
    public boolean record(String sequence) {
        if (sequence == null || !sequence.matches("[AaEe]+")) {
            return false;
        }

        for (char result : sequence.toCharArray()) {
            attempts++;
            if (result == 'A' || result == 'a') {
                hits++;
                currentCombo++;
                bestCombo = Math.max(bestCombo, currentCombo);
            } else {
                currentCombo = 0;
            }
        }
        return true;
    }

    public int getAttempts() {
        return attempts;
    }

    public int getHits() {
        return hits;
    }

    public int getMisses() {
        return attempts - hits;
    }

    public double getAccuracy() {
        return attempts == 0 ? 0.0 : 100.0 * hits / attempts;
    }

    public int getCurrentCombo() {
        return currentCombo;
    }

    public int getBestCombo() {
        return bestCombo;
    }
}
