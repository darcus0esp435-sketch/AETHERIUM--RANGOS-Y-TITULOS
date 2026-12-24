package com.aetherium.rangos;

import org.bukkit.Material;
import org.bukkit.block.BrewingStand;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ArtisanListener implements Listener {
    private final ArtisanService artisans;
    private final Map<String, UUID> brewingUsers = new HashMap<>();

    public ArtisanListener(ArtisanService artisans) {
        this.artisans = artisans;
    }

    @EventHandler
    public void onCraft(CraftItemEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.isCancelled()) return;
        Material material = event.getRecipe().getResult().getType();
        String name = material.name();
        int value = material.name().contains("NETHERITE") ? 5 :
                (name.contains("DIAMOND") || name.contains("EMERALD") || name.contains("AMETHYST") ? 4 : 2);

        if (isMetalGear(name)) artisans.addExperience(player, "herrero", value);
        if (isAlchemyItem(name)) artisans.addExperience(player, "alquimista", 2);
        if (isFood(name)) artisans.addExperience(player, "cocinero", 2);
        if (isGemItem(name)) artisans.addExperience(player, "joyero", value);
        if (isWoodItem(name)) artisans.addExperience(player, "carpintero", 2);
        if (isTextileItem(name)) artisans.addExperience(player, "sastre", 2);
        if (isLeatherItem(name)) artisans.addExperience(player, "curtidor", 2);
        if (isRedstoneItem(name)) artisans.addExperience(player, "ingeniero", 3);
    }

    @EventHandler
    public void onEnchant(EnchantItemEvent event) {
        artisans.addExperience(event.getEnchanter(), "encantador", 8);
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (event.isCancelled()) return;
        String name = event.getBlockPlaced().getType().name();
        artisans.addExperience(player, "constructor", 1);
        if (isWoodItem(name)) artisans.addExperience(player, "carpintero", 1);
        if (isRedstoneItem(name)) artisans.addExperience(player, "ingeniero", 2);
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (event.isCancelled()) return;
        Block block = event.getBlock();
        if (!(block.getBlockData() instanceof Ageable ageable)) return;
        if (ageable.getAge() < ageable.getMaximumAge()) return;
        Material type = block.getType();
        if (type == Material.WHEAT || type == Material.CARROTS || type == Material.POTATOES
                || type == Material.BEETROOTS || type == Material.NETHER_WART
                || type == Material.COCOA || type == Material.SWEET_BERRY_BUSH) {
            artisans.addExperience(event.getPlayer(), "agricultor", 3);
        }
    }

    @EventHandler
    public void onInventoryOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        if (event.getInventory().getType() != InventoryType.BREWING) return;
        InventoryHolder holder = event.getInventory().getHolder();
        if (holder instanceof BrewingStand stand) {
            brewingUsers.put(stand.getLocation().toString(), player.getUniqueId());
        }
    }

    @EventHandler
    public void onBrew(BrewEvent event) {
        UUID uuid = brewingUsers.get(event.getBlock().getLocation().toString());
        if (uuid == null) return;
        Player player = event.getBlock().getWorld().getServer().getPlayer(uuid);
        if (player != null && player.isOnline()) artisans.addExperience(player, "alquimista", 6);
    }

    private boolean isMetalGear(String n) {
        return n.endsWith("_SWORD") || n.endsWith("_PICKAXE") || n.endsWith("_AXE")
                || n.endsWith("_SHOVEL") || n.endsWith("_HOE") || n.endsWith("_HELMET")
                || n.endsWith("_CHESTPLATE") || n.endsWith("_LEGGINGS") || n.endsWith("_BOOTS")
                || n.equals("ANVIL") || n.equals("SHIELD") || n.equals("MACE") || n.equals("TRIDENT");
    }

    private boolean isAlchemyItem(String n) {
        return n.contains("POTION") || n.contains("BLAZE_POWDER") || n.contains("FERMENTED_SPIDER_EYE")
                || n.contains("GHAST_TEAR") || n.contains("MAGMA_CREAM") || n.contains("GLISTERING_MELON")
                || n.contains("PHANTOM_MEMBRANE") || n.contains("RABBIT_FOOT");
    }

    private boolean isFood(String n) {
        return n.contains("COOKED_") || n.equals("BREAD") || n.equals("CAKE") || n.equals("COOKIE")
                || n.contains("STEW") || n.contains("SOUP") || n.equals("PUMPKIN_PIE")
                || n.equals("GOLDEN_CARROT") || n.equals("GOLDEN_APPLE");
    }

    private boolean isGemItem(String n) {
        return n.contains("DIAMOND") || n.contains("EMERALD") || n.contains("AMETHYST")
                || n.contains("GOLD_INGOT") || n.contains("GOLD_BLOCK") || n.contains("NETHERITE_INGOT");
    }

    private boolean isWoodItem(String n) {
        return n.contains("PLANKS") || n.endsWith("_LOG") || n.endsWith("_WOOD")
                || n.contains("FENCE") || n.contains("GATE") || n.contains("DOOR")
                || n.contains("TRAPDOOR") || n.contains("STAIRS") || n.contains("SLAB")
                || n.contains("SIGN") || n.contains("BOAT") || n.equals("CHEST")
                || n.equals("BARREL") || n.equals("BOOKSHELF") || n.equals("LECTERN");
    }

    private boolean isTextileItem(String n) {
        return n.contains("WOOL") || n.contains("CARPET") || n.contains("BED")
                || n.contains("BANNER") || n.contains("DYE");
    }

    private boolean isLeatherItem(String n) {
        return n.contains("LEATHER") || n.equals("SADDLE") || n.equals("ITEM_FRAME");
    }

    private boolean isRedstoneItem(String n) {
        return n.contains("REDSTONE") || n.contains("PISTON") || n.contains("OBSERVER")
                || n.contains("DISPENSER") || n.contains("DROPPER") || n.contains("HOPPER")
                || n.contains("RAIL") || n.contains("MINECART") || n.contains("REPEATER")
                || n.contains("COMPARATOR") || n.contains("DAYLIGHT_DETECTOR") || n.contains("NOTE_BLOCK");
    }
}
