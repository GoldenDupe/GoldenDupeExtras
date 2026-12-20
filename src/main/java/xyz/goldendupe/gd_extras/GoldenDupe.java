package xyz.goldendupe.gd_extras;

import bet.astral.cloudplusplus.minecraft.paper.bootstrap.InitAfterBootstrap;
import bet.astral.guiman.GUIMan;
import bet.astral.guiman.gui.builders.InventoryGUIBuilder;
import bet.astral.messenger.v2.source.LanguageTable;
import bet.astral.messenger.v2.source.source.LanguageSource;
import bet.astral.messenger.v2.translation.TranslationKeyRegistry;
import bet.astral.messenger.v3.minecraft.paper.PaperMessenger;
import com.google.gson.Gson;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import me.lucko.spark.api.Spark;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.Listener;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfoList;
import io.github.classgraph.ScanResult;
import org.jspecify.annotations.Nullable;
import xyz.goldendupe.gd_extras.customitems.CustomItemManager;
import xyz.goldendupe.gd_extras.customitems.enchants.BootstrapEnchantment;
import xyz.goldendupe.gd_extras.database.PlayerDatabase;
import xyz.goldendupe.gd_extras.listeners.GDListener;
import xyz.goldendupe.gd_extras.listeners.IgnoreMeListenerSearcher;
import xyz.goldendupe.gd_extras.messenger.GoldenMessenger;
import xyz.goldendupe.gd_extras.playtime.PlaytimeManager;
import xyz.goldendupe.gd_extras.utils.Timer;
import xyz.goldendupe.gd_extras.world.IslandLoot;
import xyz.goldendupe.gd_extras.world.IslandVoidGenerator;

import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

import static xyz.goldendupe.gd_extras.utils.Resource.loadResourceAsTemp;
import static xyz.goldendupe.gd_extras.utils.Resource.loadResourceToFile;

public final class GoldenDupe extends JavaPlugin {
    public static int LATEST_CHANGE_LOG = 5;
    @Getter
    public static Spark spark;
    public static final String DISCORD = "https://discord.gg/DabTg3wVGQ";
    private static GoldenDupe instance;
    public static final Random RANDOM = new Random(System.nanoTime());
    @Getter
    @Setter
    private boolean isDebug = true;
    public final NamespacedKey KEY_UNDUPABLE = new NamespacedKey(this, "undupable");
    private GoldenMessenger messenger;
    private YamlConfiguration config;
    private LuckPerms luckPerms = null;
    // Do NOT reset
    @Getter(AccessLevel.PUBLIC)
    private final Timer startTimer = new Timer();
    private List<InitAfterBootstrap> initAfterBootstraps;
    public CustomItemManager customItemManager;

    PlayerDatabase playerDatabase = new PlayerDatabase();

    public GoldenDupe(GoldenDupeBootstrap boostrap) {
        initAfterBootstraps = boostrap.initAfterBootstraps;
        messenger = boostrap.messenger;
        isDebug = boostrap.isDev();
    }

    private GoldenDupe() {
        throw new IllegalStateException("GoldenDupe cannot be used in non Paper (or forks) of it. Please update to latest Paper!");
    }

    public <T> T getJson(@NotNull Gson gson, @NotNull File file, Class<T> type) throws IOException {
        FileReader reader = new FileReader(file);
        T t = gson.fromJson(reader, type);
        reader.close();
        return t;
    }

    @Override
    public void onEnable() {
        instance = this;
        PaperMessenger.init(this);
        GUIMan.init(this);
        // Disable throwing of exception in the builder to enable legacy titles
        InventoryGUIBuilder.throwExceptionIfMessengerNull = false;

        BootstrapEnchantment.registerPlugin(this);

        customItemManager = new CustomItemManager(this);

        // TODO
        new PlaytimeManager(this);

        getLogger().info("Loading settings and global data...");
        getLogger().info("- Skipped");

        getLogger().info("Initializing after bootstrapped commands.");
        initAfterBootstraps.forEach(InitAfterBootstrap::init);

        getLogger().info("Hooking into Materialism");


        getLogger().info("Trying to find LuckPerms hook");
        if (getServer().getPluginManager().getPlugin("LuckPerms") != null) {
            luckPerms = LuckPermsProvider.get();
        }

        // config.yml
        reloadConfig();
        // listeners (Reflected)
        loadListeners();
        /*
        // Save all every player every 5 minutes to be sure data is saved !
        getServer().getScheduler().runTaskTimer(this, () -> {
            Bukkit.getOnlinePlayers().forEach(player -> {
                playerDatabase.save(playerDatabase.fromPlayer(player));
            });
        }, 0, 6000);
         */


        getComponentLogger().info("GoldenDupe has enabled!");
    }

    @Override
    public void onDisable() {
        getComponentLogger().info("GoldenDupe has disabled!");
    }

    <T> void write(File file, T value, Gson gson) {
        if (!file.exists()) {
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            try {
                file.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(file));
            writer.write(gson.toJson(value));
            writer.flush();
            writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public @Nullable ChunkGenerator getDefaultWorldGenerator(String worldName, @Nullable String id) {
        return new IslandVoidGenerator(this, this::rollIslandChest);
    }
    private List<ItemStack> rollIslandChest(IslandLoot.Tier tier, Random random) {
        return switch (tier) {
            case BASIC -> List.of(ItemStack.of(Material.COPPER_SWORD));
            case EPIC -> List.of(ItemStack.of(Material.GOLDEN_SWORD));
            case LEGENDARY -> List.of(ItemStack.of(Material.NETHERITE_SWORD));
        };
    }

    // Updated it with fewer reflections
    public static GoldenDupe instance() {
        return instance;
    }
    public void reloadConfig() {
        File configFile = new File(getDataFolder(), "config.yml");
        config = YamlConfiguration.loadConfiguration(configFile);

        setIfNotSet(config, "season", 1, Integer.class);

        isDebug = config.getBoolean("debug");
    }

    @Deprecated(forRemoval = true)
    @Override
    public @NotNull FileConfiguration getConfig() {
        return config;
    }

    public void setIfNotSet(Configuration configuration, String key, Object defaultValue, Class<?>... allowedTypes) {
        if (configuration.get(key) != null) {
            for (Class<?> clazz : allowedTypes) {
                if (clazz.isInstance(configuration.get(key))) {
                    return;
                }
            }
        }
        configuration.set(key, defaultValue);
    }

    private void loadListeners() {
        Class<?> command = GDListener.class;
        String pkg = command.getPackage().getName();
        try (ScanResult scanResult = new ClassGraph()
                .enableAllInfo().acceptPackages(pkg).scan()) {
            ClassInfoList classInfo = scanResult.getClassesImplementing(Listener.class);
            List<Class<?>> classes = classInfo.loadClasses();
            for (Class<?> clazz : classes) {
                if (clazz.isAnnotationPresent(IgnoreMeListenerSearcher.class)) {
                    getLogger().info("Skipping listener: "+ clazz.getName());
                    continue;
                }
                getLogger().info("Registered listener: "+ clazz.getName());
                registerListener(clazz);
            }
        }
    }


    public void registerListener(Listener listener) {
        getServer().getPluginManager().registerEvents(listener, this);
    }

    public void registerListener(Class<?> listener) {
        if (listener.isInterface()) {
            return;
        }
        Constructor<?> constructor;
        try {
            constructor = getConstructor(listener, GoldenDupe.class);
            try {
                constructor.setAccessible(true);
                Listener eventListener = (Listener) constructor.newInstance(this);
                if (isDebug)
                    getLogger().info("Registering listener: " + listener.getName());

                getServer().getPluginManager().registerEvents(eventListener, this);
                if (isDebug)
                    getLogger().info("Registered listener: " + listener.getName());
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
                throw new RuntimeException("Failed to initialize event constructor with params GoldenDupe.class", e);
            }
        } catch (NoSuchMethodException ignore) {
            try {
                constructor = getConstructor(listener);
                try {
                    constructor.setAccessible(true);
                    Listener eventListener = (Listener) constructor.newInstance();
                    if (isDebug)
                        getLogger().info("Registering listener: " + listener.getName());
                    getServer().getPluginManager().registerEvents(eventListener, this);
                    if (isDebug)
                        getLogger().info("Registered listener: " + listener.getName());
                } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
                    throw new RuntimeException("Failed to initialize event constructor no params", e);
                }
            } catch (NoSuchMethodException e) {
                throw new RuntimeException("Failed to find correct constructor for class: " + listener.getName(), e);
            }
        }
    }

    public void registerPermission(String name) {
        org.bukkit.permissions.Permission bukkitPermission = new org.bukkit.permissions.Permission(name);
        if (getServer().getPluginManager().getPermission(name) == null) {
            getServer().getPluginManager().addPermission(bukkitPermission);
        }
    }

    private void uploadUploads() {
        String[] files = new String[]{
                "config|yml",
                "illegals|yml",
                "messages|yml",
        };
        for (String name : files) {
            name = name.replace("dm/", "discord-messages/");

            String[] split = name.split("\\|");
            String fileName = split[0];
            String ending = split[1];
            File fileTemp = loadResourceAsTemp("/upload/" + fileName, ending);
            File file = loadResourceToFile("/upload/" + fileName, ending, new File(getDataFolder(), fileName + "." + ending), true);
            if (ending.matches("(?i)yml") || ending.matches("(?i)yaml")) {
                loadConfig(getConfig(fileTemp), getConfig(file), file);
            }
        }
    }

    private void loadConfig(FileConfiguration tempConfig, FileConfiguration config, File file) {
        Set<String> keys = tempConfig.getKeys(false);
        for (String key : keys) {
            addDefaults(key, tempConfig, config);
        }
        try {
            config.save(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void addDefaults(String key, Configuration tempConfig, Configuration config) {
        List<String> comment = tempConfig.getComments(key);
        if (!comment.isEmpty() && config.getInlineComments(key).isEmpty()) {
            config.setComments(key, comment);
        }
        comment = tempConfig.getInlineComments(key);
        if (!comment.isEmpty() && config.getInlineComments(key).isEmpty()) {
            config.setInlineComments(key, comment);
        }
        Object value = tempConfig.get(key); // Retrieve the value from the tempConfig
        if (value instanceof ConfigurationSection section) {
            for (String k : section.getKeys(false)) {
                addDefaults(key + "." + k, tempConfig, config); // Append current key
            }
        }
    }

    Constructor<?> getConstructor(Class<?> clazz, Class<?>... params) throws NoSuchMethodException {
        try {
            return clazz.getConstructor(params);
        } catch (NoSuchMethodException var4) {
            return clazz.getDeclaredConstructor(params);
        }
    }

    private FileConfiguration getConfig(File file) {
        return YamlConfiguration.loadConfiguration(file);
    }

    public GoldenMessenger messenger() {
        return messenger;
    }

    public LuckPerms luckPerms() {
        return luckPerms;
    }

    public void reloadMessengers() {
        TranslationKeyRegistry translationRegistry = messenger.getTranslationKeyRegistry();
        for (Map.Entry<Locale, LanguageTable> entry : messenger.getLanguages().entrySet()) {
            LanguageTable languageTable = entry.getValue();
            LanguageSource source = languageTable.getLanguageSource();

            source.loadAllComponents(translationRegistry.getTranslationKeys())
                    .thenAccept((map) -> {
                        if (!map.isEmpty()) {
                            map.forEach((key, component) -> {
                                if (component != null) {
                                    languageTable.addComponentBase(key, component);
                                }
                            });
                        }
                    });
        }
    }

    public PlayerDatabase playerDatabase() {
        return playerDatabase;
    }
}

























