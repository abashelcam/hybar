package me.abashelcam.hybar;

import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.player.hud.CustomUIHud;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public class Hud extends CustomUIHud {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public Hud(PlayerRef playerRef) {
        super(playerRef);
    }

    @Override
    protected void build(@NonNullDecl UICommandBuilder builder) {
        try {
            Vector3d position = getPlayerRef().getTransform().getPosition();

            String coordText = String.format("X: %.2f Y: %.2f Z: %.2f",
                    position.x, position.y, position.z);

            builder.append("Hud/Coordinates.ui");

            builder.set("#Label.TextSpans", Message.raw(coordText));
        } catch (Exception e) {
            LOGGER.atSevere().withCause(e).log("Error building HUD");
            throw e;
        }
    }


    public void updateCoordinates() {
        try {
            Vector3d position = getPlayerRef().getTransform().getPosition();
            String coordText = String.format("X: %.2f Y: %.2f Z: %.2f",
                    position.x, position.y, position.z);
            UICommandBuilder builder = new UICommandBuilder();

            builder.set("#Label.TextSpans", Message.raw(coordText));

            update(false, builder);
        } catch (Exception e) {
            LOGGER.atSevere().withCause(e).log("Error updating coordinates for %s", getPlayerRef().getUsername());
        }
    }
}
