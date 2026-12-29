package kiroshi;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.PluginDescriptionFile;
import org.junit.Test;
import static org.junit.Assert.*;

public class PluginFilesTest {
    @Test public void pluginEntryAndCommandAreDeclared() throws Exception {
        try (InputStream source = getClass().getResourceAsStream("/plugin.yml")) {
            assertNotNull(source);
            PluginDescriptionFile plugin = new PluginDescriptionFile(source);
            assertEquals(KiroshiPlugin.class.getName(), plugin.getMain());
            assertTrue(plugin.getCommands().containsKey("kiroshi"));
            assertEquals("KiroshiTrainer", plugin.getName());
        }
    }

    @Test public void defaultsMatchTheArena() throws Exception {
        try (InputStream source = getClass().getResourceAsStream("/config.yml")) {
            assertNotNull(source);
            YamlConfiguration config = new YamlConfiguration();
            config.load(new InputStreamReader(source, StandardCharsets.UTF_8));
            assertEquals(32, config.getInt("raio"));
            assertEquals(12, config.getInt("limite-jogadores"));
            assertEquals(3.0, config.getDouble("aura.alcance"), 0);
            assertEquals(2.0, config.getDouble("aura.dano"), 0);
            assertEquals(12, config.getInt("aura.intervalo-ticks"));
        }
    }
}
