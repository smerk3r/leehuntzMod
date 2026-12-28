package ru.ilyastroymods;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.world.Heightmap;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class LocalNpcManager {
    public static final int MAX_BOTS = 10;

    private static final List<Integer> ACTIVE_ENTITY_IDS = new ArrayList<>();
    private static ClientWorld trackedWorld;
    private static int pendingCount;
    private static int spawnTotal;
    private static int spawnedThisBatch;
    private static int spawnDelayTicks;
    private static int spawnIntervalTicks = 40;
    private static int nextEntityId = -20_000;
    private static int nextNameIndex = 1;
    private static String activeBaseName = "Nick";

    private LocalNpcManager() {
    }

    public static void tick(MinecraftClient client) {
        if (client.world != trackedWorld) {
            trackedWorld = client.world;
            ACTIVE_ENTITY_IDS.clear();
            pendingCount = 0;
            spawnTotal = 0;
            spawnedThisBatch = 0;
            spawnDelayTicks = 0;
            nextNameIndex = 1;
        }

        if (client.world == null || client.player == null) {
            return;
        }

        ACTIVE_ENTITY_IDS.removeIf(id -> client.world.getEntityById(id) == null);

        if (pendingCount <= 0) {
            return;
        }

        if (spawnDelayTicks > 0) {
            spawnDelayTicks--;
            return;
        }

        spawnOne(client);
        pendingCount--;
        if (pendingCount > 0) {
            spawnDelayTicks = spawnIntervalTicks;
        }
    }

    public static void beginSpawn(MinecraftClient client, String baseName, int amount, int intervalSeconds) {
        if (client.world == null || client.player == null) {
            return;
        }

        clearInternal(client);
        trackedWorld = client.world;
        activeBaseName = ModConfig.sanitizeName(baseName);
        nextNameIndex = 1;
        pendingCount = Math.max(1, Math.min(MAX_BOTS, amount));
        spawnTotal = pendingCount;
        spawnedThisBatch = 0;
        spawnIntervalTicks = Math.max(20, Math.min(200, intervalSeconds * 20));
        spawnDelayTicks = 0;

        client.player.sendMessage(Text.literal("ilyastroymods: создаю " + pendingCount
                + " локальных NPC с интервалом " + intervalSeconds + " сек."), true);
    }

    public static void removeAll(MinecraftClient client) {
        clearInternal(client);
        if (client.player != null) {
            client.player.sendMessage(Text.literal("ilyastroymods: локальные NPC удалены."), true);
        }
    }

    private static void clearInternal(MinecraftClient client) {
        pendingCount = 0;
        spawnTotal = 0;
        spawnedThisBatch = 0;
        spawnDelayTicks = 0;

        if (client.world != null && client.world == trackedWorld) {
            for (int entityId : ACTIVE_ENTITY_IDS) {
                client.world.removeEntity(entityId, Entity.RemovalReason.DISCARDED);
            }
        }

        ACTIVE_ENTITY_IDS.clear();
        nextNameIndex = 1;
    }

    public static int getActiveCount(MinecraftClient client) {
        if (client.world == null || client.world != trackedWorld) {
            return 0;
        }
        ACTIVE_ENTITY_IDS.removeIf(id -> client.world.getEntityById(id) == null);
        return ACTIVE_ENTITY_IDS.size();
    }

    private static void spawnOne(MinecraftClient client) {
        if (client.world == null || client.player == null || ACTIVE_ENTITY_IDS.size() >= MAX_BOTS) {
            pendingCount = 0;
            return;
        }

        String name = activeBaseName + "_" + nextNameIndex++;
        UUID profileId = UUID.nameUUIDFromBytes(
                ("ilyastroymods-local-npc:" + name).getBytes(StandardCharsets.UTF_8)
        );
        GameProfile profile = new GameProfile(profileId, name);
        OtherClientPlayerEntity npc = new OtherClientPlayerEntity(client.world, profile);

        int index = spawnedThisBatch++;
        double yawRadians = Math.toRadians(client.player.getYaw());
        double forwardX = -Math.sin(yawRadians);
        double forwardZ = Math.cos(yawRadians);
        double sideX = -forwardZ;
        double sideZ = forwardX;
        double rowOffset = index - (spawnTotal - 1) / 2.0;

        double x = client.player.getX() + forwardX * 3.0 + sideX * rowOffset * 1.6;
        double z = client.player.getZ() + forwardZ * 3.0 + sideZ * rowOffset * 1.6;
        int blockX = (int) Math.floor(x);
        int blockZ = (int) Math.floor(z);
        double y = client.world.getTopY(Heightmap.Type.MOTION_BLOCKING, blockX, blockZ);

        int entityId = nextEntityId--;
        npc.setId(entityId);
        npc.refreshPositionAndAngles(x, y, z, client.player.getYaw() + 180.0F, 0.0F);
        npc.setNoGravity(true);
        npc.setOnGround(true);
        client.world.addEntity(npc);
        ACTIVE_ENTITY_IDS.add(entityId);
    }
}
