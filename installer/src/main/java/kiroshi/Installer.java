package kiroshi;

import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.Arrays;
import javax.swing.JOptionPane;

/** Cria o perfil ao lado deste JAR. Não acessa contas nem modifica outros perfis. */
public final class Installer {
    private static final String ID = "Kiroshi-1.8.9";
    private static final String JSON = ID + ".json";
    private static final String MOD = "kiroshi-client-0.3.0.jar";

    private static void copy(String name, Path folder) throws IOException {
        try (InputStream resource = Installer.class.getResourceAsStream("/" + name)) {
            if (resource == null) throw new IOException("Pacote incompleto: " + name);
            Files.copy(resource, folder.resolve(name));
        }
    }

    private static boolean same(Path folder, Path stage, String name) throws IOException {
        Path out = folder.resolve(name);
        if (Files.isSymbolicLink(out)) return false;
        if (!Files.exists(out)) return true;
        Path src = stage.resolve(name);
        return Files.isRegularFile(out) && Files.size(out) == Files.size(src)
                && Arrays.equals(Files.readAllBytes(out), Files.readAllBytes(src));
    }

    private static void install(Path versions) throws IOException {
        if (!"versions".equalsIgnoreCase(versions.getFileName().toString())) {
            throw new IOException("Mova este JAR para a pasta .minecraft/versions e abra de novo.");
        }
        Path target = versions.resolve(ID);
        Path stage = Files.createTempDirectory(versions, ".kiroshi-");
        try {
            copy(JSON, stage);
            copy(MOD, stage);
            if (!Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
                Files.move(stage, target);
                return;
            }
            if (!Files.isDirectory(target, LinkOption.NOFOLLOW_LINKS) || !same(target, stage, MOD)
                    || !same(target, stage, JSON)) {
                throw new IOException("Já existe um perfil diferente. Renomeie a pasta antiga e tente de novo.\n"
                        + target + "\nNenhum arquivo existente foi alterado.");
            }
            for (String name : new String[]{MOD, JSON}) {
                Path dest = target.resolve(name);
                if (!Files.exists(dest)) Files.move(stage.resolve(name), dest);
            }
        } finally {
            Files.deleteIfExists(stage.resolve(MOD));
            Files.deleteIfExists(stage.resolve(JSON));
            Files.deleteIfExists(stage);
        }
    }

    public static void main(String[] args) {
        boolean ok = false;
        String message;
        try {
            Path jar = Paths.get(Installer.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            install(jar.toRealPath().getParent());
            ok = true;
            message = "Perfil criado. Reabra o Minecraft Launcher.\n"
                    + "Em Instalações, selecione a versão " + ID + " e use o diretório padrão.\n"
                    + "Entre em Multijogador e pressione K durante a partida.";
        } catch (Exception e) {
            message = "Não foi possível criar o perfil.\n" + e.getMessage();
        }
        if (GraphicsEnvironment.isHeadless()) System.out.println(message);
        else JOptionPane.showMessageDialog(null, message, ID,
                ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        if (!ok) System.exit(1);
    }
}
