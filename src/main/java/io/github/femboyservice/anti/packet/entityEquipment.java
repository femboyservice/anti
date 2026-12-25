package io.github.femboyservice.anti.packet;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;

public class entityEquipment extends PacketAdapter {
    private final ArrayList<Material> unmodifiedMaterials = new ArrayList<>(); {
        unmodifiedMaterials.add(Material.AIR); // rien
        unmodifiedMaterials.add(Material.WOOL); // laien
        unmodifiedMaterials.add(Material.STAINED_GLASS); // verre
        unmodifiedMaterials.add(Material.STAINED_GLASS_PANE);
        unmodifiedMaterials.add(Material.LOG); // buches
        unmodifiedMaterials.add(Material.LOG_2);
        unmodifiedMaterials.add(Material.POTION); // potion
        unmodifiedMaterials.add(Material.SAPLING); // pouces d'arbres
        unmodifiedMaterials.add(Material.SKULL); // têtes
        unmodifiedMaterials.add(Material.BANNER); // bannières
        unmodifiedMaterials.add(Material.STAINED_CLAY); // terracotta
        // y'en a d'autres mais j'en ai marre de chercher l'inv créa
    }

    private final ArrayList<Material> stackedMaterials = new ArrayList<>(); {
        stackedMaterials.add(Material.GOLDEN_APPLE);
        // ptet tu veux rajouter des trucs chépa moi
    }

    public entityEquipment(Plugin plugin, ListenerPriority listenerPriority, PacketType... types) {
        super(plugin, listenerPriority, types);
    }

    @Override
    public void onPacketSending(PacketEvent event) {
        PacketContainer packetContainer = event.getPacket().shallowClone();
        ItemStack item = packetContainer.getItemModifier().read(0); // default

        //<editor-fold desc="checks | (type) name | (bool) hasEnchants, (bool) canGetDamaged, (bool) changeStackAmount">
        // null item || un-modified
        if (item == null || unmodifiedMaterials.contains(item.getType())) {
            return;
        }

        // pas enchanté && pas de dégats sur l'item
        boolean hasEnchants = !(item.getEnchantments().isEmpty());
        boolean canGetDamaged = (item.getType().getMaxDurability() > 0 && item.getDurability() > 0);
        boolean changeStackAmount = (stackedMaterials.contains(item.getType()) && item.getAmount() > 1);
        /*
            attention, pour la dura, pour des types d'item qui ont un unique blockId mais changent avec les dégâts (Blocs de laine, bûche, verre, etc.)
            on "change" le bloc si on change la valeur de la durabilité pour les blocs
            ~en petit~ merci poussin

            - femboyservice, 22/12/2026 (y'a qqn qui va lire?)
         */

        if (!hasEnchants && !canGetDamaged && !changeStackAmount) {
            return;
        }
        //</editor-fold>

        //<editor-fold desc="logic">
        ItemStack fakeItem = item.clone(); // clone, pas sur l'item de base

        // on dégage les enchantements
        if (hasEnchants) {
            for (Enchantment enchant: fakeItem.getEnchantments().keySet()) {
                fakeItem.removeEnchantment(enchant);
            }

            // faut qu'il y a un enchantment dessus quand même
            fakeItem.addUnsafeEnchantment(Enchantment.DURABILITY, 1);
        }

        // on remet la dura au max
        if (canGetDamaged) {
            fakeItem.setDurability((short) 0);
        }

        // on change le nombre d'item montré dans la main
        if (changeStackAmount) {
            fakeItem.setAmount(1);
        }

        // on change l'item et on envoie
        packetContainer.getItemModifier().write(0, fakeItem);
        event.setPacket(packetContainer);
        //</editor-fold>
    }
}
