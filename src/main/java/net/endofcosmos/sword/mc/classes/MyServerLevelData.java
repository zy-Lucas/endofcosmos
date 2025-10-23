package net.endofcosmos.sword.mc.classes;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.timers.TimerCallbacks;
import net.minecraft.world.level.timers.TimerQueue;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class MyServerLevelData implements ServerLevelData {
    @Override
    public @NotNull String getLevelName() {
        return "";
    }

    @Override
    public void setThundering(boolean b) {

    }

    @Override
    public int getRainTime() {
        return 0;
    }

    @Override
    public void setRainTime(int i) {

    }

    @Override
    public void setThunderTime(int i) {

    }

    @Override
    public int getThunderTime() {
        return 0;
    }

    @Override
    public int getClearWeatherTime() {
        return 0;
    }

    @Override
    public void setClearWeatherTime(int i) {

    }

    @Override
    public int getWanderingTraderSpawnDelay() {
        return 0;
    }

    @Override
    public void setWanderingTraderSpawnDelay(int i) {

    }

    @Override
    public int getWanderingTraderSpawnChance() {
        return 0;
    }

    @Override
    public void setWanderingTraderSpawnChance(int i) {

    }

    @Override
    public @Nullable UUID getWanderingTraderId() {
        return null;
    }

    @Override
    public void setWanderingTraderId(@NotNull UUID uuid) {

    }

    @Override
    public @NotNull GameType getGameType() {
        return GameType.CREATIVE;
    }

    @Override
    public void setWorldBorder(WorldBorder.@NotNull Settings settings) {

    }

    @Override
    public WorldBorder.@NotNull Settings getWorldBorder() {
        return WorldBorder.DEFAULT_SETTINGS;
    }

    @Override
    public boolean isInitialized() {
        return false;
    }

    @Override
    public void setInitialized(boolean b) {

    }

    @Override
    public boolean getAllowCommands() {
        return false;
    }

    @Override
    public void setGameType(@NotNull GameType gameType) {

    }

    @Override
    public @NotNull TimerQueue<MinecraftServer> getScheduledEvents() {
        return new TimerQueue<>(TimerCallbacks.SERVER_CALLBACKS);
    }

    @Override
    public void setGameTime(long l) {

    }

    @Override
    public void setDayTime(long l) {

    }

    @Override
    public void setXSpawn(int i) {

    }

    @Override
    public void setYSpawn(int i) {

    }

    @Override
    public void setZSpawn(int i) {

    }

    @Override
    public void setSpawnAngle(float v) {

    }

    @Override
    public int getXSpawn() {
        return 0;
    }

    @Override
    public int getYSpawn() {
        return 0;
    }

    @Override
    public int getZSpawn() {
        return 0;
    }

    @Override
    public float getSpawnAngle() {
        return 0;
    }

    @Override
    public long getGameTime() {
        return 0;
    }

    @Override
    public long getDayTime() {
        return 0;
    }

    @Override
    public boolean isThundering() {
        return false;
    }

    @Override
    public boolean isRaining() {
        return false;
    }

    @Override
    public void setRaining(boolean b) {

    }

    @Override
    public boolean isHardcore() {
        return false;
    }

    @Override
    public @NotNull GameRules getGameRules() {
        return new GameRules();
    }

    @Override
    public @NotNull Difficulty getDifficulty() {
        return Difficulty.EASY;
    }

    @Override
    public boolean isDifficultyLocked() {
        return false;
    }
}
