package net.endofcosmos.sword.mc.event;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.BusBuilderImpl;
import net.minecraftforge.eventbus.EventBus;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBusInvokeDispatcher;

import java.util.List;
import java.util.Random;

import static net.endofcosmos.sword.EndOfCosmos.MODID;
import static net.endofcosmos.sword.EndOfCosmos.EndOfCosmos;

public class ZzyEventBus extends EventBus {

    public static final ZzyEventBus bus = new ZzyEventBus(new BusBuilderImpl());
    private static final ResourceLocation CUSTOM_IMAGE = new ResourceLocation(MODID, "textures/background.png");
    public int[] colors = new int[]{100, 100};

    public ZzyEventBus(BusBuilderImpl busBuilder) {
        super(busBuilder);
    }

    public boolean post(Event event) {
        if (event instanceof ItemTooltipEvent tooltipEvent) {
            if (tooltipEvent.getItemStack().getItem() == EndOfCosmos.get()) {
                List<Component> tooltip = tooltipEvent.getToolTip();
                int size = tooltip.size();
                Component attackDamage = Component.translatable("attribute.name.generic.attack_damage");
                String var10000 = RainbowText.makeColour("Infinity ");
                Component replacementAttackDamage = Component.literal(" " + var10000 + ChatFormatting.DARK_GREEN + "攻击伤害");

                for(int i = 0; i < size; ++i) {
                    Component line = (Component)tooltip.get(i);
                    if (line.contains(attackDamage)) {
                        tooltip.set(i, replacementAttackDamage);
                    }
                }
            }
        } else if (event instanceof TickEvent.RenderTickEvent) {
        } else if (event instanceof TickEvent.PlayerTickEvent) {
        } else if (event instanceof ViewportEvent.ComputeFov e) {
        } else if (event instanceof EntityJoinLevelEvent) {
            EntityJoinLevelEvent e = (EntityJoinLevelEvent)event;
        } else if (event instanceof RenderTooltipEvent.Pre) {
            RenderTooltipEvent.Pre event1 = (RenderTooltipEvent.Pre) event;
            if (event1.getItemStack().getItem().equals(EndOfCosmos.get())) {
                Minecraft mc = Minecraft.getInstance();
                Window window = mc.getWindow();
                int screenWidth = window.getGuiScaledWidth();
                int screenHeight = window.getGuiScaledHeight();

                int imgWidth = 10080;
                int imgHeight = 4320;

                float scale = Math.max((float) screenWidth / imgWidth, (float) screenHeight / imgHeight);
                int scaledWidth = (int) (imgWidth * scale);
                int scaledHeight = (int) (imgHeight * scale);

                int startX = (screenWidth - scaledWidth) / 2;
                int startY = (screenHeight - scaledHeight) / 2;

                event1.getGraphics().blit(CUSTOM_IMAGE, startX, startY, 0.0F, 0.0F, scaledWidth, scaledHeight, scaledWidth, scaledHeight);
            }
        } else {
            if (!(event instanceof RenderTooltipEvent.Color)) {
                return super.post(event);
            }

            RenderTooltipEvent.Color event1 = (RenderTooltipEvent.Color)event;
            if (event1.getItemStack().getItem().equals(EndOfCosmos.get())) {
                Random randCol = new Random(milliTime());
                this.colors = new int[]{randCol.nextInt(), randCol.nextInt(), randCol.nextInt()};
                int r = this.colors[0];
                int g = this.colors[1];
                event1.setBackgroundStart(r);
                event1.setBackgroundEnd(g);
                event1.setBorderStart(r);
                event1.setBorderEnd(g);
            }
        }

        return super.post(event);
    }

    private static long milliTime() {
        return System.nanoTime() / 150000000L;
    }

    public boolean post(Event event, IEventBusInvokeDispatcher wrapper) {
        if (event instanceof ItemTooltipEvent tooltipEvent) {
            if (tooltipEvent.getItemStack().getItem() == EndOfCosmos.get()) {
                List<Component> tooltip = tooltipEvent.getToolTip();
                int size = tooltip.size();
                Component attackDamage = Component.translatable("attribute.name.generic.attack_damage");
                String var10000 = RainbowText.makeColour("Infinity ");
                Component replacementAttackDamage = Component.literal(" " + var10000 + ChatFormatting.DARK_GREEN + "攻击伤害");

                for(int i = 0; i < size; ++i) {
                    Component line = (Component)tooltip.get(i);
                    if (line.contains(attackDamage)) {
                        tooltip.set(i, replacementAttackDamage);
                    }
                }
            }
        } else if (event instanceof TickEvent.PlayerTickEvent event1) {
        } else if (event instanceof ViewportEvent.ComputeFov e) {

        } else if (event instanceof EntityJoinLevelEvent e) {

        } else if (event instanceof RenderTooltipEvent.Pre event1) {
            if (event1.getItemStack().getItem().equals(EndOfCosmos.get())) {
                Minecraft mc = Minecraft.getInstance();
                Window window = mc.getWindow();
                int screenWidth = window.getGuiScaledWidth();
                int screenHeight = window.getGuiScaledHeight();

                int imgWidth = 10080;
                int imgHeight = 4320;

                float scale = Math.max((float) screenWidth / imgWidth, (float) screenHeight / imgHeight);
                int scaledWidth = (int) (imgWidth * scale);
                int scaledHeight = (int) (imgHeight * scale);

                int startX = (screenWidth - scaledWidth) / 2;
                int startY = (screenHeight - scaledHeight) / 2;

                event1.getGraphics().blit(CUSTOM_IMAGE, startX, startY, 0.0F, 0.0F, scaledWidth, scaledHeight, scaledWidth, scaledHeight);
            }
        } else {
            if (!(event instanceof RenderTooltipEvent.Color)) {
                return super.post(event, wrapper);
            }

            RenderTooltipEvent.Color event1 = (RenderTooltipEvent.Color)event;
            if (event1.getItemStack().getItem().equals(EndOfCosmos.get())) {
                Random randCol = new Random(milliTime());
                this.colors = new int[]{randCol.nextInt(), randCol.nextInt(), randCol.nextInt()};
                int r = this.colors[0];
                int g = this.colors[1];
                event1.setBackgroundStart(r);
                event1.setBackgroundEnd(g);
                event1.setBorderStart(r);
                event1.setBorderEnd(g);
            }
        }

        return super.post(event, wrapper);
    }

    public void shutdown() {
    }

    public void start() {
    }
}