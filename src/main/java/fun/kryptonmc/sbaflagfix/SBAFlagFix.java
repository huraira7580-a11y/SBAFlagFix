package fun.kryptonmc.sbaflagfix;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.InternalStructure;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SBAFlagFix extends JavaPlugin {

    private String marker;
    private String symbol;
    private Pattern splitJsonPattern;
    private Pattern sameComponentPattern;
    private PacketAdapter packetListener;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();

        ProtocolManager protocolManager = ProtocolLibrary.getProtocolManager();
        this.packetListener = new PacketAdapter(this, ListenerPriority.HIGH, PacketType.Play.Server.SCOREBOARD_TEAM) {
            @Override
            public void onPacketSending(PacketEvent event) {
                try {
                    PacketContainer packet = event.getPacket();

                    // Minecraft 1.17+ stores team displayName/prefix/suffix inside Optional<Parameters>
                    if (packet.getOptionalStructures().size() > 0) {
                        Optional<InternalStructure> opt = packet.getOptionalStructures().readSafely(0);
                        if (opt != null && opt.isPresent()) {
                            InternalStructure params = opt.get();
                            boolean modified = false;
                            int count = params.getChatComponents().size();
                            for (int i = 0; i < count; i++) {
                                WrappedChatComponent comp = params.getChatComponents().readSafely(i);
                                if (comp != null) {
                                    String json = comp.getJson();
                                    if (json != null && json.contains(marker)) {
                                        String updated = transform(json);
                                        if (!updated.equals(json)) {
                                            params.getChatComponents().write(i, WrappedChatComponent.fromJson(updated));
                                            modified = true;
                                        }
                                    }
                                }
                            }
                            if (modified) {
                                packet.getOptionalStructures().write(0, opt);
                            }
                        }
                        return;
                    }

                    // Minecraft 1.13 - 1.16 uses direct ChatComponents on the packet
                    if (packet.getChatComponents().size() > 0) {
                        int count = packet.getChatComponents().size();
                        for (int i = 0; i < count; i++) {
                            WrappedChatComponent comp = packet.getChatComponents().readSafely(i);
                            if (comp != null) {
                                String json = comp.getJson();
                                if (json != null && json.contains(marker)) {
                                    String updated = transform(json);
                                    if (!updated.equals(json)) {
                                        packet.getChatComponents().write(i, WrappedChatComponent.fromJson(updated));
                                    }
                                }
                            }
                        }
                        return;
                    }

                    // Minecraft 1.8 - 1.12 uses plain Strings for displayName/prefix/suffix
                    int strCount = packet.getStrings().size();
                    for (int i = 1; i < Math.min(strCount, 4); i++) {
                        String val = packet.getStrings().readSafely(i);
                        if (val != null && val.contains(marker)) {
                            String updated = transform(val);
                            if (!updated.equals(val)) {
                                packet.getStrings().write(i, updated);
                            }
                        }
                    }
                } catch (Throwable ignored) {
                    // Fail safely so scoreboard packets never disconnect players
                }
            }
        };

        protocolManager.addPacketListener(this.packetListener);
        getLogger().info("SBAFlagFix enabled! Replacing [" + marker + "] with [" + symbol + "] on BedWars scoreboards.");
    }

    @Override
    public void onDisable() {
        if (this.packetListener != null) {
            ProtocolLibrary.getProtocolManager().removePacketListener(this.packetListener);
        }
    }

    private void loadSettings() {
        reloadConfig();
        this.marker = getConfig().getString("marker", "#F#");
        this.symbol = getConfig().getString("symbol", "⚑");

        String quotedMarker = Pattern.quote(this.marker);
        this.splitJsonPattern = Pattern.compile(
                "(\"text\"\\s*:\\s*\")([A-Za-z])(\\s*\"[^}]*\\}\\s*,\\s*\\{[^}]*\"text\"\\s*:\\s*\")\\s*" + quotedMarker
        );
        this.sameComponentPattern = Pattern.compile(
                "([A-Za-z])((?:\\s|(?:§|\\\\[uU]00[aA]7)[0-9a-fk-orA-FK-OR])*)" + quotedMarker
        );
    }

    private String transform(String input) {
        if (input == null || !input.contains(marker)) {
            return input;
        }
        String safeSymbol = Matcher.quoteReplacement(symbol);
        String out = splitJsonPattern.matcher(input).replaceAll("$1" + safeSymbol + "$3");
        out = sameComponentPattern.matcher(out).replaceAll(safeSymbol + "$2");
        if (out.contains(marker)) {
            out = out.replace(marker, "");
        }
        return out;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("sbaflagfix.admin")) {
                sender.sendMessage(ChatColor.RED + "No permission.");
                return true;
            }
            loadSettings();
            sender.sendMessage(ChatColor.GREEN + "SBAFlagFix reloaded! Marker: " + marker + " -> Symbol: " + symbol);
            return true;
        }
        sender.sendMessage(ChatColor.YELLOW + "Usage: /sbaflagfix reload");
        return true;
    }
}
