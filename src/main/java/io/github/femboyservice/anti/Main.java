package io.github.femboyservice.anti;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.ListenerPriority;
import io.github.femboyservice.anti.packet.entityEffects;
import io.github.femboyservice.anti.packet.entityEquipment;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Logger;

public final class Main extends JavaPlugin {
    @Override @SuppressWarnings("deprecation")
    public void onEnable() {
        // Plugin startup logic
        ProtocolLibrary.getProtocolManager().addPacketListener(new entityEquipment(this, ListenerPriority.HIGHEST,
                PacketType.Play.Server.ENTITY_EQUIPMENT)
        );

        ProtocolLibrary.getProtocolManager().addPacketListener(new entityEffects(this, ListenerPriority.HIGHEST,
                PacketType.Play.Server.ENTITY_EFFECT,
                PacketType.Play.Server.ENTITY_METADATA,
                PacketType.Play.Server.NAMED_ENTITY_SPAWN) // ptn de doc de merde j'ai du demander à l'ia pour les types qui ont des liens avec les effets
        );
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        ProtocolLibrary.getProtocolManager().removePacketListeners(this);
    }
}
