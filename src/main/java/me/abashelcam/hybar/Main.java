package me.abashelcam.hybar;

import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public class Main extends JavaPlugin {
    private final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public Main(@NonNullDecl JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        super.setup();

        getEntityStoreRegistry().registerSystem(new HudTimer());
    }

    @Override
    protected void start() {
        LOGGER.atInfo().log("HyBar plugin started");
    }

    @Override
    protected void shutdown() {

    }
}
