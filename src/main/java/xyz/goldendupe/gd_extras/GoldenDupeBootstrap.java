package xyz.goldendupe.gd_extras;

import bet.astral.cloudplusplus.minecraft.paper.bootstrap.InitAfterBootstrap;
import bet.astral.messenger.v2.Messenger;
import bet.astral.messenger.v2.component.ComponentType;
import bet.astral.messenger.v2.placeholder.Placeholder;
import bet.astral.messenger.v2.source.LanguageTable;
import bet.astral.messenger.v2.source.source.FileLanguageSource;
import bet.astral.messenger.v2.source.source.LanguageSource;
import bet.astral.messenger.v2.translation.Translation;
import bet.astral.messenger.v3.minecraft.paper.PaperMessenger;
import com.google.gson.Gson;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.incendo.cloud.minecraft.extras.AudienceProvider;
import org.incendo.cloud.minecraft.extras.MinecraftExceptionHandler;
import org.incendo.cloud.suggestion.FilteringSuggestionProcessor;
import org.jetbrains.annotations.NotNull;
import xyz.goldendupe.gd_extras.customitems.enchants.BootstrapEnchantment;
import xyz.goldendupe.gd_extras.messenger.GoldenMessenger;
import xyz.goldendupe.gd_extras.messenger.Translations;
import xyz.goldendupe.gd_extras.utils.FileUtils;

import java.io.*;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;

public class GoldenDupeBootstrap implements PluginBootstrap {
	private ComponentLogger logger;
	@Getter
	private GoldenDupeCommandRegister commandRegister;
	public static boolean devServer = true;
	GoldenMessenger messenger;
	public List<InitAfterBootstrap> initAfterBootstraps = new LinkedList<>();
	@Override
	public void bootstrap(@NotNull BootstrapContext bootstrapContext) {
		logger = bootstrapContext.getLogger();
		messenger = new GoldenMessenger(logger);

		File dataFolder = bootstrapContext.getDataDirectory().toFile();

		if (!dataFolder.exists()) {
			dataFolder.mkdirs();
        }

		FileUtils.updateFile(dataFolder, "en_us.json");
		FileUtils.updateFile(dataFolder, "en_us-changelog.json");

		Component prefix = MiniMessage.miniMessage().deserialize("<gold><bold>G<white><bold>D<reset> ");
		try {
			LanguageSource englishSource = FileLanguageSource.gson(messenger, Locale.US, new File(dataFolder, "en_us.json"), MiniMessage.miniMessage());
			LanguageTable englishTable = LanguageTable.of(englishSource);
			LanguageSource changeLogSource = FileLanguageSource.gson(messenger, Locale.US, new File(dataFolder, "en_us-changelog.json"), MiniMessage.miniMessage());
			englishTable.addAdditionalLanguageSource(changeLogSource);

			messenger.setLocale(Locale.US);
			messenger.setDefaultLocale(englishSource);
			messenger.registerLanguageTable(Locale.US, englishTable);
			messenger.setUseReceiverLocale(false);
			messenger.setSendTranslationKey(true); // Send translation key, easier to debug and notice mistakes
			messenger.setSendASync(true);
//			messenger.setPrefix(prefix);
//			messenger.enablePrefix();

			messenger.loadTranslations(Translations.class); // Load using built in reflection methods
			messenger.registerReceiverConverter(o-> {
                try {
                    if (o.getClass().isAssignableFrom(Class.forName("org.bukkit.craftbukkit.entity.CraftPlayer"))){
                        Player player = (Player) o;
                        return PaperMessenger.playerManager.players.get(((Player) o).getUniqueId());
                    }
                } catch (ClassNotFoundException e) {
					return null;
                }
                return null;
			});

//			messenger.message(messenger.console(), Translations.MESSENGER_TEST);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}

		commandRegister = new GoldenDupeCommandRegister(messenger, bootstrapContext, this);
		commandRegister.getCommandManager().suggestionProcessor(new FilteringSuggestionProcessor<>());
		AudienceProvider<CommandSender> senderAudienceProvider = (sender)->sender;
		MinecraftExceptionHandler.create(senderAudienceProvider)
				.decorator(component -> prefix.append(component)).registerTo(commandRegister.getCommandManager());
		/*
		MinecraftExceptionHandler.create(senderAudienceProvider).decorator(t->getComponent(Translations.COMMAND_MANAGER_INVALID_SYNTAX, Placeholder.of("value", t))).defaultInvalidSyntaxHandler().registerTo(commandRegister.getCommandManager());
		MinecraftExceptionHandler.create(senderAudienceProvider).decorator(t->getComponent(Translations.COMMAND_MANAGER_INVALID_SENDER, Placeholder.of("value", t))).defaultInvalidSenderHandler().registerTo(commandRegister.getCommandManager());
		MinecraftExceptionHandler.create(senderAudienceProvider).decorator(t->getComponent(Translations.COMMAND_MANAGER_INVALID_PERMISSION, Placeholder.of("value", t))).defaultNoPermissionHandler().registerTo(commandRegister.getCommandManager());
		MinecraftExceptionHandler.create(senderAudienceProvider).decorator(t->getComponent(Translations.COMMAND_MANAGER_INVALID_ARGUMENT, Placeholder.of("value", t))).defaultArgumentParsingHandler().registerTo(commandRegister.getCommandManager());
		MinecraftExceptionHandler.create(senderAudienceProvider).decorator(t->getComponent(Translations.COMMAND_MANAGER_INTERNAL_EXCEPTION, Placeholder.of("value", t))).defaultCommandExecutionHandler().registerTo(commandRegister.getCommandManager());
		 */

		BootstrapEnchantment.registerBoostrap(bootstrapContext);
    }
	public LanguageSource source(Messenger messenger, File file) throws IOException {
		return FileLanguageSource.gson(messenger, Locale.US, file, MiniMessage.miniMessage());
	}

	public Component getComponent(@NotNull Translation translation, Placeholder... placeholders){
		return messenger.parseComponent(translation, Locale.US, ComponentType.CHAT, placeholders);
	}


	public <T> T getJson(@NotNull Gson gson, @NotNull File file, Class<T> type) throws IOException {
		FileReader reader = new FileReader(file);
		T t = gson.fromJson(reader, type);
		reader.close();
		return t;
	}

	@Override
	public @NotNull JavaPlugin createPlugin(@NotNull PluginProviderContext context) {
//		devServer = true;
		logger.info("Server Debug Mode: {}", devServer);

		GoldenDupe goldenDupe = new GoldenDupe(this);
		ComponentLogger logger = goldenDupe.getComponentLogger();
		if (devServer) {
			logger.error("");
			logger.error(" | Enabling GoldenDupe");
			logger.error(" | Enabling using Development status. ");
			logger.error(" | Disable development mode if this plugin is in the public server!");
			logger.error("");
		}
		return new GoldenDupe(this);
	}

	public boolean isDev() {
		return devServer;
	}
}
