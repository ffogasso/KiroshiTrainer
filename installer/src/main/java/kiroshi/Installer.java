package kiroshi;

import java.io.*;
import java.nio.file.*;
import java.util.regex.*;
import javax.swing.*;

import static java.nio.charset.StandardCharsets.UTF_8;

/** Instalador local. A autenticação e o início do jogo ficam a cargo do launcher. */
public final class Installer {
    private static final String ID = "Kiroshi-1.8.9";
    private static final String FORGE = "1.8.9-11.15.1.2318-1.8.9";
    private static final String JAR = "kiroshi-client-0.3.0.jar";
    private static final String TITLE = "Kiroshi  /  1.8.9";
    private static final String OPTION = " --mods versions/" + ID + "/" + JAR;

    private static String field(String doc, String key, String value, boolean append) throws IOException {
        Matcher m = Pattern.compile("(\\\"" + key + "\\\"\\s*:\\s*\\\")([^\\\"]*)(\\\")").matcher(doc);
        if (!m.find()) throw new IOException("Perfil Forge incompatível. Campo ausente: " + key);
        return doc.substring(0, m.start(2)) + (append ? m.group(2) : "") + value + doc.substring(m.end(2));
    }

    private static String profile(Path root) throws IOException {
        Path versions = root.resolve("versions");
        if (!Files.isDirectory(versions)) throw new IOException("Selecione a pasta .minecraft que contém versions.");
        try (DirectoryStream<Path> list = Files.newDirectoryStream(versions)) {
            for (Path folder : list) {
                String id = folder.getFileName().toString();
                if (!id.contains("1.8.9") || !id.toLowerCase(java.util.Locale.ROOT).contains("forge")) continue;
                Path source = folder.resolve(id + ".json");
                if (!Files.isRegularFile(source)) continue;
                String doc = new String(Files.readAllBytes(source), UTF_8);
                if (!doc.contains("net.minecraftforge:forge:" + FORGE)
                        || !doc.contains("net.minecraftforge.fml.common.launcher.FMLTweaker")
                        || doc.contains(" --mods ")) continue;
                doc = field(doc, "id", ID, false);
                return field(doc, "minecraftArguments", OPTION, true);
            }
        }
        throw new IOException("Instale o Forge 1.8.9 (11.15.1.2318) pelo instalador oficial,\n"
                + "abra essa versão uma vez e feche o launcher.");
    }

    static void install(Path root) throws IOException {
        String definition = profile(root);
        Path dir = root.resolve("versions").resolve(ID);
        Path json = dir.resolve(ID + ".json");
        if (Files.isSymbolicLink(dir)) throw new IOException("Escolha um diretório local.");
        if (Files.exists(json)) {
            String old = new String(Files.readAllBytes(json), UTF_8);
            if (!old.contains(OPTION)) throw new IOException("Já existe outra versão " + ID
                    + ".\nFaça uma cópia e renomeie a pasta antiga antes de instalar.");
        }
        try (InputStream in = Installer.class.getResourceAsStream("/" + JAR)) {
            if (in == null) throw new IOException("A compilação não inclui o cliente.");
            Files.createDirectories(dir);
            Path payload = Files.createTempFile(dir, "kiroshi-", ".tmp");
            Path descriptor = Files.createTempFile(dir, "version-", ".tmp");
            try {
                Files.copy(in, payload, StandardCopyOption.REPLACE_EXISTING);
                Files.write(descriptor, definition.getBytes(UTF_8));
                Files.move(payload, dir.resolve(JAR), StandardCopyOption.REPLACE_EXISTING);
                Files.move(descriptor, json, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(payload);
                Files.deleteIfExists(descriptor);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 2 && args[0].equals("--install")) {
            install(Paths.get(args[1]));
            return;
        }
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        SwingUtilities.invokeLater(() -> {
            String base = System.getenv("APPDATA");
            File root = new File(base == null ? System.getProperty("user.home") : base, ".minecraft");
            JFileChooser choose = new JFileChooser(root.getParentFile());
            choose.setDialogTitle("Selecione a pasta .minecraft com o Forge 1.8.9 instalado");
            choose.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            choose.setSelectedFile(root);
            if (choose.showDialog(null, "Selecionar") != JFileChooser.APPROVE_OPTION) return;
            Path selected = choose.getSelectedFile().toPath();
            int result = JOptionPane.showConfirmDialog(null, "Feche o launcher. Instalar o perfil em\n"
                    + selected.resolve("versions").resolve(ID) + "?", TITLE, JOptionPane.OK_CANCEL_OPTION);
            if (result != JOptionPane.OK_OPTION) return;
            try {
                install(selected);
                JOptionPane.showMessageDialog(null, "Instalação concluída. Abra o launcher e crie uma instalação\n"
                        + "com a versão Kiroshi-1.8.9 e o diretório de jogo padrão.\n"
                        + "Entre pelo IP em Multijogador. Pressione K para abrir o menu.", TITLE, JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), TITLE, JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
