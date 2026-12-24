package com.aetherium.rangos;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public final class GuildService {
    public enum Role {
        ASPIRANTE("Aspirante", "El que Busca su Lugar"),
        MIEMBRO("Miembro", "El Vinculado al Gremio"),
        VETERANO("Veterano", "El Forjado en Aventuras"),
        OFICIAL("Oficial", "El Guardián del Pacto"),
        SUBMAESTRO("Submaestro", "La Mano del Maestro"),
        MAESTRO("Maestro de Gremio", "El Fundador de un Legado");

        private final String display;
        private final String epithet;
        Role(String display, String epithet) { this.display = display; this.epithet = epithet; }
        public String display() { return display; }
        public String epithet() { return epithet; }
        public Role next() { return values()[Math.min(values().length - 1, ordinal() + 1)]; }
        public Role previous() { return values()[Math.max(0, ordinal() - 1)]; }
    }

    public static final class Guild {
        private final UUID id;
        private String name;
        private UUID owner;
        private final Map<UUID, Role> members = new LinkedHashMap<>();
        Guild(UUID id, String name, UUID owner) { this.id = id; this.name = name; this.owner = owner; }
        public UUID id() { return id; }
        public String name() { return name; }
        public UUID owner() { return owner; }
        public Map<UUID, Role> members() { return Collections.unmodifiableMap(members); }
        public Role role(UUID player) { return members.get(player); }
    }

    public record Invitation(UUID guildId, long expiresAt) {}
    private final AetheriumRanksPlugin plugin;
    private final File file;
    private final Map<UUID, Guild> guilds = new LinkedHashMap<>();
    private final Map<UUID, Invitation> invitations = new HashMap<>();

    public GuildService(AetheriumRanksPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "guilds.yml");
    }

    public void load() {
        guilds.clear();
        invitations.clear();
        if (!file.exists()) return;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = yaml.getConfigurationSection("guilds");
        if (root != null) for (String key : root.getKeys(false)) {
            try {
                UUID id = UUID.fromString(key);
                String name = root.getString(key + ".name", "Gremio");
                UUID owner = UUID.fromString(root.getString(key + ".owner"));
                Guild guild = new Guild(id, name, owner);
                ConfigurationSection members = root.getConfigurationSection(key + ".members");
                if (members != null) for (String member : members.getKeys(false)) {
                    try { guild.members.put(UUID.fromString(member), Role.valueOf(members.getString(member))); }
                    catch (RuntimeException ignored) { plugin.getLogger().warning("Miembro o rango invalido en guilds.yml: " + member); }
                }
                if (guild.members.isEmpty()) guild.members.put(owner, Role.MAESTRO);
                guild.members.put(owner, Role.MAESTRO);
                guilds.put(id, guild);
            } catch (RuntimeException ex) { plugin.getLogger().warning("Gremio invalido en guilds.yml: " + key); }
        }
        ConfigurationSection invites = yaml.getConfigurationSection("invitations");
        if (invites != null) for (String player : invites.getKeys(false)) {
            try {
                Invitation invitation = new Invitation(UUID.fromString(invites.getString(player + ".guild")), invites.getLong(player + ".expires"));
                if (invitation.expiresAt() > System.currentTimeMillis() && guilds.containsKey(invitation.guildId()))
                    invitations.put(UUID.fromString(player), invitation);
            } catch (RuntimeException ignored) {}
        }
    }

    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (Guild guild : guilds.values()) {
            String path = "guilds." + guild.id();
            yaml.set(path + ".name", guild.name);
            yaml.set(path + ".owner", guild.owner.toString());
            for (var entry : guild.members.entrySet())
                yaml.set(path + ".members." + entry.getKey(), entry.getValue().name());
        }
        for (var entry : invitations.entrySet()) {
            yaml.set("invitations." + entry.getKey() + ".guild", entry.getValue().guildId().toString());
            yaml.set("invitations." + entry.getKey() + ".expires", entry.getValue().expiresAt());
        }
        try { plugin.getDataFolder().mkdirs(); yaml.save(file); }
        catch (IOException ex) { plugin.getLogger().severe("No se pudieron guardar los gremios: " + ex.getMessage()); }
    }

    public Guild get(UUID id) { return guilds.get(id); }
    public Collection<Guild> all() { return Collections.unmodifiableCollection(guilds.values()); }
    public Guild byName(String name) {
        return guilds.values().stream().filter(g -> g.name.equalsIgnoreCase(name)).findFirst().orElse(null);
    }
    public Guild of(UUID player) {
        return guilds.values().stream().filter(g -> g.members.containsKey(player)).findFirst().orElse(null);
    }
    public Invitation invitation(UUID player) {
        Invitation invitation = invitations.get(player);
        if (invitation != null && invitation.expiresAt() <= System.currentTimeMillis()) {
            invitations.remove(player); save(); return null;
        }
        return invitation;
    }
    public boolean create(UUID owner, String name) {
        if (of(owner) != null || byName(name) != null || name.length() < 3 || name.length() > 16) return false;
        Guild guild = new Guild(UUID.randomUUID(), name, owner);
        guild.members.put(owner, Role.MAESTRO);
        guilds.put(guild.id, guild); save(); return true;
    }
    public boolean invite(UUID actor, UUID target) {
        Guild guild = of(actor);
        if (guild == null || guild.role(actor).ordinal() < Role.SUBMAESTRO.ordinal()
                || of(target) != null || actor.equals(target)) return false;
        invitations.put(target, new Invitation(guild.id, System.currentTimeMillis() + 120_000L));
        save(); return true;
    }
    public boolean accept(UUID player) {
        Invitation invitation = invitation(player);
        if (invitation == null || of(player) != null) return false;
        Guild guild = get(invitation.guildId());
        if (guild == null || guild.members.size() >= 30) return false;
        guild.members.put(player, Role.ASPIRANTE);
        invitations.remove(player); save(); return true;
    }
    public boolean decline(UUID player) { boolean changed = invitations.remove(player) != null; if (changed) save(); return changed; }
    public boolean changeRole(UUID actor, UUID target, boolean promote) {
        Guild guild = of(actor);
        if (guild == null || guild != of(target) || actor.equals(target)) return false;
        Role actorRole = guild.role(actor), targetRole = guild.role(target);
        if (actorRole.ordinal() < Role.SUBMAESTRO.ordinal() || targetRole.ordinal() >= actorRole.ordinal()) return false;
        Role changed = promote ? targetRole.next() : targetRole.previous();
        if (changed == targetRole || changed.ordinal() >= actorRole.ordinal()) return false;
        guild.members.put(target, changed); save(); return true;
    }
    public boolean kick(UUID actor, UUID target) {
        Guild guild = of(actor);
        if (guild == null || guild != of(target) || actor.equals(target)) return false;
        Role actorRole = guild.role(actor), targetRole = guild.role(target);
        if (actorRole.ordinal() < Role.SUBMAESTRO.ordinal() || targetRole.ordinal() >= actorRole.ordinal()) return false;
        guild.members.remove(target); save(); return true;
    }
    public boolean leave(UUID player) {
        Guild guild = of(player);
        if (guild == null || guild.owner.equals(player)) return false;
        guild.members.remove(player); save(); return true;
    }
    public boolean transfer(UUID owner, UUID target) {
        Guild guild = of(owner);
        if (guild == null || !guild.owner.equals(owner) || guild != of(target)) return false;
        guild.members.put(owner, Role.SUBMAESTRO);
        guild.members.put(target, Role.MAESTRO);
        guild.owner = target; save(); return true;
    }
    public boolean disband(UUID owner) {
        Guild guild = of(owner);
        if (guild == null || !guild.owner.equals(owner)) return false;
        guilds.remove(guild.id);
        invitations.entrySet().removeIf(e -> e.getValue().guildId().equals(guild.id));
        save(); return true;
    }
}
