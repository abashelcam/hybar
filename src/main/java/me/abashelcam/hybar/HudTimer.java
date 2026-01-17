package me.abashelcam.hybar;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.entity.EntityUtils;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class HudTimer extends EntityTickingSystem<EntityStore> {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    private final Query<EntityStore> query;
    private final Map<PlayerRef, HudData> huds = new ConcurrentHashMap<>();

    public HudTimer() {
        this.query = Query.and(Player.getComponentType());
    }

    @Override
    public void tick(float deltaTime, int entityIndex, @NonNullDecl ArchetypeChunk<EntityStore> chunk,
                     @NonNullDecl Store<EntityStore> store, @NonNullDecl CommandBuffer<EntityStore> commandBuffer) {

        Holder<EntityStore> holder = EntityUtils.toHolder(entityIndex, chunk);

        Player player = holder.getComponent(Player.getComponentType());
        PlayerRef playerRef = holder.getComponent(PlayerRef.getComponentType());

        if (player == null || playerRef == null) {
            return;
        }

        if (!huds.containsKey(playerRef)) {
            try {
                Hud hud = new Hud(playerRef);
                HudData data = new HudData(hud, 0);
                huds.put(playerRef, data);

                player.getHudManager().setCustomHud(playerRef, hud);

            } catch (Exception e) {
                LOGGER.atSevere().withCause(e).log("Failed to create HUD for player: %s", playerRef.getUsername());
            }
            return;
        }

        HudData data = huds.get(playerRef);
        data.tickCounter++;

        if (data.tickCounter >= 2) {
            data.tickCounter = 0;
            Hud hud = data.hud;
            java.util.concurrent.CompletableFuture.runAsync(() -> {
                try {
                    hud.updateCoordinates();
                } catch (Exception e) {
                    huds.remove(playerRef);
                }
            });
        }
    }

    @Override
    public Query<EntityStore> getQuery() {
        return query;
    }

    private static class HudData {
        Hud hud;
        int tickCounter;

        HudData(Hud hud, int tickCounter) {
            this.hud = hud;
            this.tickCounter = tickCounter;
        }
    }
}
