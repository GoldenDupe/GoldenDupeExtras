package xyz.goldendupe.gd_extras.command;

import bet.astral.cloudplusplus.annotations.Cloud;
import bet.astral.messenger.v2.component.ComponentType;
import bet.astral.messenger.v2.translation.TranslationKey;
import bet.astral.messenger.v3.utils.ComponentSplit;
import net.kyori.adventure.inventory.Book;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.bukkit.parser.OfflinePlayerParser;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.paper.PaperCommandManager;
import xyz.goldendupe.gd_extras.GoldenDupeCommandRegister;
import xyz.goldendupe.gd_extras.command.cloud.GDCloudCommand;
import xyz.goldendupe.gd_extras.utils.MemberType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Cloud
public class ChangeLogCommand extends GDCloudCommand {

    public ChangeLogCommand(GoldenDupeCommandRegister register, PaperCommandManager.Bootstrapped<CommandSender> commandManager) {
        super(register, commandManager);
        commandManager.command(
                commandManager.commandBuilder(
                                "changelog",
                                Description.of("View the server changelog"),
                                "changes"
                        )
                        .permission(MemberType.DEFAULT.permissionOf("changelog"))
                        .senderType(Player.class)
                        .argument(OfflinePlayerParser.offlinePlayerComponent().name("target"))
                        .handler(context -> {
                            Player sender = context.sender();

                            Book.Builder builder = Book.builder();
                            Component rawEntry = messenger.parseComponent(
                                    TranslationKey.of("entry.1"),
                                    messenger.getLocale(),
                                    ComponentType.CHAT
                            );

                            List<Component> lines = ComponentSplit.split(rawEntry, "\n");
                            Component current = Component.empty();
                            boolean isFirstLineOnPage = true;

                            for (Component line : lines) {
                                Component candidate = isFirstLineOnPage
                                        ? line
                                        : current.appendNewline().append(line);

                                if (MinecraftBookFormatter.exceedsSinglePage(candidate)) {
                                    if (!isFirstLineOnPage) {
                                        builder.addPage(current);
                                    }

                                    if (MinecraftBookFormatter.exceedsSinglePage(line)) {
                                        String plainLine = PlainTextComponentSerializer.plainText().serialize(line);
                                        List<String> splitPages = MinecraftBookFormatter.splitIntoPages(plainLine);
                                        for (int i = 0; i < splitPages.size() - 1; i++) {
                                            builder.addPage(Component.text(splitPages.get(i)).style(line.style()));
                                        }
                                        current = Component.text(splitPages.get(splitPages.size() - 1)).style(line.style());
                                        isFirstLineOnPage = false;
                                    } else {
                                        current = line;
                                        isFirstLineOnPage = false;
                                    }
                                } else {
                                    current = candidate;
                                    isFirstLineOnPage = false;
                                }
                            }

                            if (!isFirstLineOnPage) {
                                builder.addPage(current);
                            }

                            sender.openBook(builder);
                        })
        );
    }

    public static class MinecraftBookFormatter {

        private static final int MAX_LINE_WIDTH = 114;
        private static final int MAX_LINES_PER_PAGE = 14;
        private static final int MAX_CHARS_PER_PAGE = 1023;

        private static final Map<Character, Integer> CHAR_WIDTHS = new HashMap<>();

        static {
            for (char c : new char[]{'!', ',', '.', ':', ';', 'i', '|'}) CHAR_WIDTHS.put(c, 2);
            for (char c : new char[]{'\'', '`', 'l'}) CHAR_WIDTHS.put(c, 3);
            for (char c : new char[]{' ', '"', '(', ')', '*', 'I', '[', ']', 't', '{', '}'}) CHAR_WIDTHS.put(c, 4);
            for (char c : new char[]{'<', '>', 'f', 'k'}) CHAR_WIDTHS.put(c, 5);
            for (char c : new char[]{'@', '~'}) CHAR_WIDTHS.put(c, 7);
        }

        private static int getCharWidth(char c, boolean isBold) {
            int width = CHAR_WIDTHS.getOrDefault(c, 6);
            return (isBold && c != ' ') ? width + 1 : width;
        }

        private static int getStringWidth(String text, boolean isBold) {
            int width = 0;
            for (char c : text.toCharArray()) {
                width += getCharWidth(c, isBold);
            }
            return width;
        }

        public static boolean exceedsSinglePage(Component component) {
            String plain = PlainTextComponentSerializer.plainText().serialize(component);
            if (plain.length() > MAX_CHARS_PER_PAGE) {
                return true;
            }
            boolean hasBold = hasBoldDecoration(component);
            return splitIntoPages(plain, hasBold).size() > 1;
        }

        private static boolean hasBoldDecoration(Component component) {
            if (component.decoration(TextDecoration.BOLD) == TextDecoration.State.TRUE) {
                return true;
            }
            for (Component child : component.children()) {
                if (hasBoldDecoration(child)) {
                    return true;
                }
            }
            return false;
        }

        public static List<String> splitIntoPages(String text) {
            return splitIntoPages(text, false);
        }

        public static List<String> splitIntoPages(String text, boolean isBold) {
            List<String> pages = new ArrayList<>();
            StringBuilder currentPage = new StringBuilder();
            int currentLines = 0;

            String[] paragraphs = text.split("\n", -1);

            for (int p = 0; p < paragraphs.length; p++) {
                String paragraph = paragraphs[p];
                String[] words = paragraph.split(" ");
                StringBuilder currentLine = new StringBuilder();

                for (String word : words) {
                    if (getStringWidth(word, isBold) > MAX_LINE_WIDTH) {
                        if (currentLine.length() > 0) {
                            currentPage.append(currentLine).append("\n");
                            currentLines++;
                            currentLine.setLength(0);
                        }
                        for (char c : word.toCharArray()) {
                            if (getStringWidth(currentLine.toString() + c, isBold) > MAX_LINE_WIDTH) {
                                if (currentLines >= MAX_LINES_PER_PAGE) {
                                    pages.add(currentPage.toString().trim());
                                    currentPage.setLength(0);
                                    currentLines = 0;
                                }
                                currentPage.append(currentLine).append("\n");
                                currentLines++;
                                currentLine.setLength(0);
                            }
                            currentLine.append(c);
                        }
                        continue;
                    }

                    String testLine = currentLine.length() == 0 ? word : currentLine + " " + word;

                    if (getStringWidth(testLine, isBold) <= MAX_LINE_WIDTH) {
                        currentLine = new StringBuilder(testLine);
                    } else {
                        if (currentLines >= MAX_LINES_PER_PAGE ||
                                currentPage.length() + currentLine.length() + 1 > MAX_CHARS_PER_PAGE) {
                            pages.add(currentPage.toString().trim());
                            currentPage.setLength(0);
                            currentLines = 0;
                        }
                        currentPage.append(currentLine).append("\n");
                        currentLines++;
                        currentLine = new StringBuilder(word);
                    }
                }

                if (currentLine.length() > 0 || p < paragraphs.length - 1) {
                    if (currentLines >= MAX_LINES_PER_PAGE ||
                            currentPage.length() + currentLine.length() + 1 > MAX_CHARS_PER_PAGE) {
                        pages.add(currentPage.toString().trim());
                        currentPage.setLength(0);
                        currentLines = 0;
                    }
                    currentPage.append(currentLine).append("\n");
                    currentLines++;
                }
            }

            if (currentPage.length() > 0) {
                pages.add(currentPage.toString().trim());
            }

            return pages;
        }
    }
}
