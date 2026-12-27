package com.example.dupemod;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.UUID;

@Mod(DupeMod.MODID)
public class DupeMod {
    public static final String MODID = "dupemod";

    @Mod.EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class Client {
        static final KeyMapping OPEN = new KeyMapping(
                "key.dupemod.open", GLFW.GLFW_KEY_K, KeyMapping.Category.MISC);

        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(OPEN);
        }

        @SubscribeEvent
        public static void onTick(TickEvent.ClientTickEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            while (OPEN.consumeClick()) {
                if (mc.player != null && mc.screen == null) {
                    mc.setScreen(new DupeScreen());
                }
            }
        }
    }

    static class DupeScreen extends Screen {
        DupeScreen() {
            super(Component.literal("Дюп"));
        }

        @Override
        protected void init() {
            addRenderableWidget(Button.builder(
                            Component.literal("Дюпнуть предмет в руке"), b -> dupe())
                    .bounds(width / 2 - 100, height / 2 - 10, 200, 20)
                    .build());
        }

        private void dupe() {
            Minecraft mc = Minecraft.getInstance();
            MinecraftServer server = mc.getSingleplayerServer();
            if (server == null || mc.player == null) return; // только свой мир
            UUID id = mc.player.getUUID();

            server.execute(() -> {
                ServerPlayer player = server.getPlayerList().getPlayer(id);
                if (player == null) return;
                ItemStack stack = player.getMainHandItem();
                if (!stack.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(stack.copy());
                }
            });
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}
