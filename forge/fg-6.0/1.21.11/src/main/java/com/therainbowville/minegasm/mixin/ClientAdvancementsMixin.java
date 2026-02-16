package com.therainbowville.minegasm.mixin;

import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.therainbowville.minegasm.client.ClientEventHandler;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.AdvancementEvent.AdvancementEarnEvent;

@Mixin(ClientAdvancements.class)
public class ClientAdvancementsMixin {
    private static final Minecraft minecraft = Minecraft.getInstance();
    private static Logger LOGGER = LogManager.getLogger();

    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    public void onUpdate(ClientboundUpdateAdvancementsPacket advancementInfoPacket, CallbackInfo ci) {
        if (Minecraft.getInstance().isLocalServer()) {
            return;
        }
        LOGGER.info("Advancement updated");

        for (Map.Entry<Identifier, AdvancementProgress> entry : advancementInfoPacket.getProgress().entrySet()) {
            if (entry.getValue().isDone()) {
                AdvancementHolder advancement = ((ClientAdvancements) (Object) this).get(entry.getKey());
                Player player = minecraft.player;
                AdvancementEarnEvent event = new AdvancementEarnEvent(player, advancement);
                ClientEventHandler.onAdvancementEvent(event);
            }
        }
    }
}