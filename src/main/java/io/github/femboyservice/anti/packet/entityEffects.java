package io.github.femboyservice.anti.packet;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import com.comphenix.protocol.wrappers.WrappedWatchableObject;
import io.github.femboyservice.anti.util.potColorUtil;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;

/*
    J'EN AI MARRE DE CETTE MERDE
    mais après demain y'a des kdo

    - femboyservice, 23:53 le 23/12


    Certe, j'ai pris du temps pour dév un truc qui ne va
    pas me faire unban mais aumoins j'ai un truc qui va
    peut être me servir un jour. J'aurais du^prendre ce temps
    passé pour faire un ac et le mettre dans mon lg mais c'est
    pas grave...
    J'ai aussi mis les cadeaux sous le sapin, voila voila ^^

    - femboyservice, 24/12/2026, 23:28
 */
public class entityEffects extends PacketAdapter {
    // mc docs no comments
    private final int health = 6;
    private final int potColor = 7;
    private final int potAmbience = 8;
    private final int abso = 17;

    // constructor
    public entityEffects(Plugin plugin, ListenerPriority listenerPriority, PacketType... types) {
        super(plugin, listenerPriority, types);
    }

    @Override
    public void onPacketSending(PacketEvent event) {
        // self
        if (event.getPacket().getIntegers().read(0) == event.getPlayer().getEntityId()) {
            return;
        }

        // logic
        PacketType packetType = event.getPacketType();

        if (packetType == PacketType.Play.Server.ENTITY_EFFECT) {
            event.setCancelled(true); // tu vois pas
            
            
        } else if (packetType == PacketType.Play.Server.ENTITY_METADATA) {
            // not player
            Entity entity = event.getPacket().getEntityModifier(event).read(0);
            if (!(entity instanceof Player)) {
                return;
            }
            Player player = (Player) entity;

            // clone and modify
            PacketContainer packet = event.getPacket().deepClone();
            for (WrappedWatchableObject object: packet.getWatchableCollectionModifier().read(0)) {
                if (object.getIndex() == potColor) { // je prie que ceci fonctionne
                    object.setValue(potColorUtil.mixColor(player));
                } else if (object.getIndex() == potAmbience) { // ça aussi (c'est dans les finfonds du q des docs de minecraft :3 (et du code décompilé)
                    object.setValue((byte) 0);
                } else if (object.getIndex() == abso) { // son.
                    object.setValue(9999999.f);
                } else if (object.getIndex() == health) {
                    if ((float) object.getValue() > 0) {
                        object.setValue(1.f);
                    }
                }
            }

            // send new one
            event.setPacket(packet);


        } else { // NAMED_ENTITY_SPAWN
            PacketContainer packet = event.getPacket().shallowClone();
            Player player = (Player) packet.getEntityModifier(event).read(0); // m'en blc
            WrappedDataWatcher watcher = packet.getDataWatcherModifier().read(0).deepClone();

            // change
            if (watcher.getFloat(health) > 0) {watcher.setObject(health, 1.f);}
            watcher.setObject(abso, 9999999.f);
            watcher.setObject(potColor, potColorUtil.mixColor(player));
            watcher.setObject(potAmbience, (byte) 0);

            // write and send
            packet.getDataWatcherModifier().write(0, watcher);
            event.setPacket(packet);


        }
    }
}
