package com.therainbowville.minegasm.config;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.mutable.MutableObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.therainbowville.minegasm.common.Minegasm;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

// Adapted from https://github.com/Creators-of-Create/Create/
public class PauseMenuButton extends Button {
    private static final Logger LOGGER = LogManager.getLogger();
    private static Identifier LOGO = Identifier.fromNamespaceAndPath(Minegasm.MOD_ID, "textures/logo.png");

    int xPos;
    int yPos;

    public PauseMenuButton(int x, int y) {
        super(new Button.Builder(Component.literal(""), PauseMenuButton::clicked).pos(x, y).size(20, 20));
        xPos = x;
        yPos = y;
    }

    public static void clicked(Button button) {
        Minecraft.getInstance().setScreen(new ConfigScreen(Minecraft.getInstance().screen, true));
    }

    public static class SingleMenuRow {
        public final String left, right;

        public SingleMenuRow(String left, String right) {
            this.left = I18n.get(left);
            this.right = I18n.get(right);
        }

        public SingleMenuRow(String center) {
            this(center, center);
        }
    }

    public static class MenuRows {
        public static final MenuRows MAIN_MENU = new MenuRows(Arrays.asList(
                new SingleMenuRow("menu.singleplayer"),
                new SingleMenuRow("menu.multiplayer"),
                new SingleMenuRow("fml.menu.mods", "menu.online"),
                new SingleMenuRow("narrator.button.language", "narrator.button.accessibility")
        ));

        public static final MenuRows INGAME_MENU = new MenuRows(Arrays.asList(
                new SingleMenuRow("menu.returnToGame"),
                new SingleMenuRow("gui.advancements", "gui.stats"),
                new SingleMenuRow("menu.sendFeedback", "menu.reportBugs"),
                new SingleMenuRow("menu.options", "menu.shareToLan"),
                new SingleMenuRow("menu.returnToMenu")
        ));

        protected final List<String> leftButtons, rightButtons;

        public MenuRows(List<SingleMenuRow> variants) {
            leftButtons = variants.stream().map(r -> r.left).collect(Collectors.toList());
            rightButtons = variants.stream().map(r -> r.right).collect(Collectors.toList());
        }
    }

    @Mod.EventBusSubscriber(modid = Minegasm.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public class PauseMenuButtonScreen {

        @SubscribeEvent
        public static void onGuiInit(ScreenEvent.Init event) {
            if (event.getScreen() instanceof PauseScreen) { // Make sure GUI is Escape menu
                MenuRows menu = MenuRows.INGAME_MENU;
                int rowIdx = 3;
                int offsetX = 4;
                boolean onLeft = offsetX < 0;
                String target = (onLeft ? menu.leftButtons : menu.rightButtons).get(rowIdx - 1);

                int offsetX_ = offsetX;
                MutableObject<GuiEventListener> toAdd = new MutableObject<>(null);
                event.getListenersList()
                        .stream()
                        .filter(w -> w instanceof AbstractWidget)
                        .map(w -> (AbstractWidget) w)
                        .filter(w -> w.getMessage()
                                .getString()
                                .equals(target))
                        .findFirst()
                        .ifPresent(w -> toAdd
                                .setValue(new PauseMenuButton(w.getX() + offsetX_ + (onLeft ? -20 : w.getWidth()), w.getY())));
                if (toAdd.get() != null)
                    event.addListener(toAdd.get());
            }
        }
    }

    
    @Override
    protected void renderContents(GuiGraphics graphics, int i, int j, float k) {
        super.render(graphics, i, j, k);

        int drawX = xPos + width / 2 - (int)(64 * 0.25f) / 2;
        int drawY = yPos + height / 2 - (int)(64 * 0.25f) / 2;
        float scaledSize = 64 * 0.25f;

        // bind et blit
        graphics.blit(LOGO, drawX, drawY, 0, 0, scaledSize, scaledSize, scaledSize, scaledSize);
    }

}
