package net.endofcosmos.sword.mc.event;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.BusBuilderImpl;
import net.minecraftforge.eventbus.EventBus;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBusInvokeDispatcher;

import static net.endofcosmos.sword.EndOfCosmos.EndOfCosmos;
import static net.endofcosmos.sword.EndOfCosmos.MODID;

public class ZzyEventBus extends EventBus {

    public static final ZzyEventBus bus = new ZzyEventBus(new BusBuilderImpl());
    private static final ResourceLocation CUSTOM_IMAGE = new ResourceLocation(MODID, "textures/background2.png");
    public int[] colors = new int[]{100, 100};

    public ZzyEventBus(BusBuilderImpl busBuilder) {
        super(busBuilder);
    }

    public boolean post(Event event) {
        if (event instanceof ItemTooltipEvent tooltipEvent) {
//            if (tooltipEvent.getItemStack().getItem() == EndOfCosmos.get()) {
//                List<Component> tooltip = tooltipEvent.getToolTip();
//                int size = tooltip.size();
//                Component attackDamage = Component.translatable("attribute.name.generic.attack_damage");
//                String var10000 = RainbowText.makeColour("Infinity ");
//                Component replacementAttackDamage = Component.literal(" " + var10000 + ChatFormatting.DARK_GREEN + "攻击伤害");
//
//                for(int i = 0; i < size; ++i) {
//                    Component line = (Component)tooltip.get(i);
//                    if (line.contains(attackDamage)) {
//                        tooltip.set(i, replacementAttackDamage);
//                    }
//                }
//            }
        } else if (event instanceof TickEvent.RenderTickEvent) {
        } else if (event instanceof TickEvent.PlayerTickEvent) {
        } else if (event instanceof ViewportEvent.ComputeFov e) {
        } else if (event instanceof EntityJoinLevelEvent) {
            EntityJoinLevelEvent e = (EntityJoinLevelEvent)event;
        } else if (event instanceof RenderTooltipEvent.Pre event1) {
            if (event1.getItemStack().getItem().equals(EndOfCosmos.get())) {
                Minecraft mc = Minecraft.getInstance();
                Window window = mc.getWindow();
                int screenWidth = window.getGuiScaledWidth();
                int screenHeight = window.getGuiScaledHeight();

                int imgWidth = 2833;
                int imgHeight = 1594;

                float scale = Math.max((float) screenWidth / imgWidth, (float) screenHeight / imgHeight);
                int scaledWidth = (int) (imgWidth * scale);
                int scaledHeight = (int) (imgHeight * scale);

                int startX = (screenWidth - scaledWidth) / 2;
                int startY = (screenHeight - scaledHeight) / 2;

                event1.getGraphics().blit(CUSTOM_IMAGE, startX, startY, 0.0F, 0.0F, scaledWidth, scaledHeight, scaledWidth, scaledHeight);
            }
        } else {
            if (!(event instanceof RenderTooltipEvent.Color event1)) {
                return super.post(event);
            }

            if (event1.getItemStack().getItem().equals(EndOfCosmos.get())) {
                int translucentWhite = 0x80FFFFFF;
                event1.setBackgroundStart(translucentWhite);
                event1.setBackgroundEnd(translucentWhite);
                event1.setBorderStart(translucentWhite);
                event1.setBorderEnd(translucentWhite);
            }
        }

        return super.post(event);
    }

    private static long milliTime() {
        return System.nanoTime() / 150000000L;
    }

    public boolean post(Event event, IEventBusInvokeDispatcher wrapper) {
        if (event instanceof ItemTooltipEvent tooltipEvent) {
        } else if (event instanceof TickEvent.PlayerTickEvent event1) {
        } else if (event instanceof ViewportEvent.ComputeFov e) {
        } else if (event instanceof EntityJoinLevelEvent e) {
        } else if (event instanceof RenderGuiOverlayEvent.Post event2) {
        } else if (event instanceof RenderTooltipEvent.Pre event1) {
            if (event1.getItemStack().getItem().equals(EndOfCosmos.get())) {
                Minecraft mc = Minecraft.getInstance();
                Window window = mc.getWindow();
                int screenWidth = window.getGuiScaledWidth();
                int screenHeight = window.getGuiScaledHeight();

                int imgWidth = 2833;
                int imgHeight = 1594;

                float scale = Math.max((float) screenWidth / imgWidth, (float) screenHeight / imgHeight);
                int scaledWidth = (int) (imgWidth * scale);
                int scaledHeight = (int) (imgHeight * scale);

                int startX = (screenWidth - scaledWidth) / 2;
                int startY = (screenHeight - scaledHeight) / 2;

                event1.getGraphics().blit(CUSTOM_IMAGE, startX, startY, 0.0F, 0.0F, scaledWidth, scaledHeight, scaledWidth, scaledHeight);
            }
        } else {
            if (!(event instanceof RenderTooltipEvent.Color event1)) {
                return super.post(event, wrapper);
            }

            if (event1.getItemStack().getItem().equals(EndOfCosmos.get())) {
                int translucentWhite = 0x80FFFFFF;
                event1.setBackgroundStart(translucentWhite);
                event1.setBackgroundEnd(translucentWhite);
                event1.setBorderStart(translucentWhite);
                event1.setBorderEnd(translucentWhite);
            }
        }

        return super.post(event, wrapper);
    }

    public void shutdown() {
    }

    public void start() {
    }
}