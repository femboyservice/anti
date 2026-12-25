package io.github.femboyservice.anti.util;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.HashMap;

public class potColorUtil {
    // ia pour avoir les couleurs, pas envie de me faire chier
    private final static HashMap<PotionEffectType, Integer> potionColors = new HashMap<>();
    static {
        potionColors.put(PotionEffectType.SPEED, 0x7CAFC6);
        potionColors.put(PotionEffectType.SLOW, 0x5A6C81);
        potionColors.put(PotionEffectType.FAST_DIGGING, 0xD9C043);
        potionColors.put(PotionEffectType.SLOW_DIGGING, 0x4A4217);
        potionColors.put(PotionEffectType.INCREASE_DAMAGE, 0x932423);
        potionColors.put(PotionEffectType.HEAL, 0xF82423);
        potionColors.put(PotionEffectType.HARM, 0x430A09);
        potionColors.put(PotionEffectType.JUMP, 0x22FF4C);
        potionColors.put(PotionEffectType.CONFUSION, 0x551D4A);
        potionColors.put(PotionEffectType.REGENERATION, 0xCD5CAB);
        potionColors.put(PotionEffectType.DAMAGE_RESISTANCE, 0x99453A);
        potionColors.put(PotionEffectType.FIRE_RESISTANCE, 0xE49A3A);
        potionColors.put(PotionEffectType.WATER_BREATHING, 0x2E5299);
        potionColors.put(PotionEffectType.INVISIBILITY, 0x7F8392);
        potionColors.put(PotionEffectType.BLINDNESS, 0x1F1F23);
        potionColors.put(PotionEffectType.NIGHT_VISION, 0x1F1FA1);
        potionColors.put(PotionEffectType.HUNGER, 0x587653);
        potionColors.put(PotionEffectType.WEAKNESS, 0x484D48);
        potionColors.put(PotionEffectType.POISON, 0x4E9331);
        potionColors.put(PotionEffectType.WITHER, 0x352A27);
        potionColors.put(PotionEffectType.HEALTH_BOOST, 0xF87D23);
        potionColors.put(PotionEffectType.ABSORPTION, 0x2552A5);
        potionColors.put(PotionEffectType.SATURATION, 0xF82423);
    }

    // les potions autorisés
    private static final ArrayList<PotionEffectType> allowedPotions = new ArrayList<>();
    static {
        allowedPotions.add(PotionEffectType.REGENERATION);
        allowedPotions.add(PotionEffectType.ABSORPTION);
    }

    public static int mixColor(Player player) {
        int r = 0;
        int g = 0;
        int b = 0;
        int count = 0;

        for (PotionEffect potionEffect: player.getActivePotionEffects()) {
            // skipped ones (no particles or allowed potion type)
            if (!potionEffect.hasParticles() || !allowedPotions.contains(potionEffect.getType())) {
                continue;
            }

            int potColor = potionColors.get(potionEffect.getType());

            // blerhhgg de l'hexa (merci mr. daniel)
            r += (potColor >> 16) & 0xFF;
            g += (potColor >> 8) & 0xFF;
            b += potColor & 0xFF;
            count++;
        }

        if (count == 0) {
            return 0;
        }

        return (r / count) << 16 | (g / count) << 8 | (b / count);
    }
}
