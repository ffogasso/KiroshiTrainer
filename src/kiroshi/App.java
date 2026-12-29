package kiroshi;

import java.util.Locale;
import java.util.Scanner;

public final class App {
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            System.out.println("KiroshiTrainer | Treino PvP");
            System.out.print("Apelido: ");
            if (!input.hasNextLine()) {
                return;
            }
            String name = input.nextLine().trim();
            if (name.isEmpty()) {
                name = "Visitante";
            }

            TrainingSession session = new TrainingSession();
            System.out.println("A = acerto | E = erro | zerar | sair");
            System.out.println("Digite uma sequência, como AAEAAA, e pressione Enter.");

            while (true) {
                System.out.print("> ");
                if (!input.hasNextLine()) {
                    break;
                }
                String line = input.nextLine().trim();
                if (line.equalsIgnoreCase("sair")) {
                    break;
                }
                if (line.equalsIgnoreCase("zerar")) {
                    session = new TrainingSession();
                } else if (!session.record(line)) {
                    System.out.println("Entrada inválida. Use A e E sem espaços, zerar ou sair.");
                    continue;
                }
                printStats(name, session);
            }
        }
    }

    private static void printStats(String name, TrainingSession session) {
        System.out.printf(PT_BR, "%s | Tentativas: %d | Acertos: %d | Erros: %d%n",
                name, session.getAttempts(), session.getHits(), session.getMisses());
        System.out.printf(PT_BR, "Precisão: %.2f%% | Combo atual: %d | Melhor combo: %d%n",
                session.getAccuracy(), session.getCurrentCombo(), session.getBestCombo());
    }
}
