
package me.gabriel.mobcapture;

import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.*;

public class MobCapturePlus extends JavaPlugin implements Listener {

    private NamespacedKey key;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        key = new NamespacedKey(this, "capture_item");
        getCommand("givecaptureitem").setExecutor((sender, cmd, lbl, args)->{
            if(sender instanceof Player p){
                p.getInventory().addItem(createCaptureItem());
                p.sendMessage("§aItem de captura recebido!");
            }
            return true;
        });
    }

    private ItemStack createCaptureItem(){
        ItemStack item = new ItemStack(Material.STICK);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', getConfig().getString("item.name")));
        meta.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, 1);
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onCapture(PlayerInteractEntityEvent e){
        Player p = e.getPlayer();
        Entity mob = e.getRightClicked();
        ItemStack item = p.getInventory().getItemInMainHand();

        if(!item.hasItemMeta()) return;
        if(!item.getItemMeta().getPersistentDataContainer().has(key)) return;

        if(mob.getType() == EntityType.WITHER || mob.getType() == EntityType.ENDER_DRAGON){
            p.sendMessage("§cEsse mob não pode ser capturado!");
            return;
        }

        double chance = getConfig().getDouble("capture-chance");
        if(Math.random() > chance){
            p.sendMessage("§cFalhou a captura!");
            return;
        }

        try{
            ItemStack egg = new ItemStack(Material.valueOf(mob.getType().toString() + "_SPAWN_EGG"));
            p.getInventory().addItem(egg);
            mob.remove();
            p.sendMessage("§aCapturado!");
        } catch (Exception ex){
            p.sendMessage("§cEsse mob não tem spawn egg!");
        }
    }
}
