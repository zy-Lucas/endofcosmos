package net.endofcosmos.sword.mc.classes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.*;
import net.minecraft.world.level.entity.TransientEntitySectionManager.Callback;
import net.minecraftforge.common.ForgeHooks;

public class MyClientEntityInLevelCallback implements EntityInLevelCallback {
    public final Entity entity;
    public final Entity realEntity;
    public long currentSectionKey;
    public EntitySection<Entity> currentSection;

    public MyClientEntityInLevelCallback(Entity p_157673_, long p_157674_, EntitySection<Entity> p_157675_) {
        this.entity = p_157673_;
        this.realEntity = p_157673_ instanceof Entity ? (Entity)p_157673_ : null;
        this.currentSectionKey = p_157674_;
        this.currentSection = p_157675_;
    }

    @Override
    public void onMove() {
        BlockPos blockpos = this.entity.blockPosition();
        long i = SectionPos.asLong(blockpos);
        if (i != this.currentSectionKey) {
            Visibility visibility = this.currentSection.getStatus();
            if (!this.currentSection.remove(this.entity)) {
                TransientEntitySectionManager.LOGGER.warn("Entity {} wasn't found in section {} (moving to {})", new Object[]{this.entity, SectionPos.of(this.currentSectionKey), i});
            }

            if(Minecraft.instance.level != null) {
                Minecraft.instance.level.entityStorage.removeSectionIfEmpty(this.currentSectionKey, this.currentSection);
                EntitySection<Entity> entitysection = Minecraft.instance.level.entityStorage.sectionStorage.getOrCreateSection(i);
                entitysection.add(this.entity);
                long oldSectionKey = this.currentSectionKey;
                this.currentSection = entitysection;
                this.currentSectionKey = i;
                Minecraft.instance.level.entityStorage.callbacks.onSectionChange(this.entity);
                if (!this.entity.isAlwaysTicking()) {
                    boolean flag = visibility.isTicking();
                    boolean flag1 = entitysection.getStatus().isTicking();
                    if (flag && !flag1) {
                        Minecraft.instance.level.entityStorage.callbacks.onTickingEnd(this.entity);
                    } else if (!flag && flag1) {
                        Minecraft.instance.level.entityStorage.callbacks.onTickingStart(this.entity);
                    }
                }

                if (this.realEntity != null) {
                    ForgeHooks.onEntityEnterSection(this.realEntity, oldSectionKey, i);
                }
            }
        }
    }

    @Override
    public void onRemove(Entity.RemovalReason removalReason) {

    }
}
