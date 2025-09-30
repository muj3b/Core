package org.defaultmod.config;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class DefaultConfig {
    private static final String FILE_NAME = "default.properties";
    private static final String OLD_FILE_NAME = "vortexopt.properties";
    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultConfig.class);

    private static final List<ConfigProperty<?>> properties = new ArrayList<>();

    public static final class Client {
        public static final class Particles {
            private static final String PREFIX = "client.particles.";
            public static boolean enabled = true;
            public static int maxNewPerSecond = 800;
            public static double dropFraction = 0.5;
            public static double maxDistance = 64.0;
            public static double offscreenBonusDrop = 0.5;
            public static double distanceBonusDrop = 0.5;

            public static final class DimensionBonuses {
                private static final String PREFIX = Client.Particles.PREFIX + "dimension_bonuses.";
                public static boolean enabled = true;
                public static double overworld = 0.0;
                public static double nether = 0.05;
                public static double end = 0.03;
            }
        }

        public static final class Adaptive {
            private static final String PREFIX = "client.adaptive.";
            public static boolean enabled = true;
            public static int targetFps = 60;
            public static double minExtraDrop = 0.0;
            public static double maxExtraDrop = 0.4;
            public static double response = 0.1;
        }

        public static final class Entity {
            public static final class Tick {
                private static final String PREFIX = "client.entity_tick.";
                public static boolean throttleEnabled = true;
                public static double offscreenSkipChance = 0.2;
                public static double farSkipChance = 0.4;
                public static double farDistance = 64.0;
            }
        }

        public static final class ChunkRebuild {
            private static final String PREFIX = "client.chunk_rebuild.";
            public static boolean budgetEnabled = true;
            public static int rebuildsPerFrame = 6;
        }
    }

    public static final class Server {
        public static final class Particles {
            private static final String PREFIX = "server.particles.";
            public static boolean enabled = true;
            public static double dropFraction = 0.25;
            public static boolean disableSprinting = true;

            public static final class DimensionBonuses {
                private static final String PREFIX = Server.Particles.PREFIX + "dimension_bonuses.";
                public static boolean enabled = true;
                public static double overworld = 0.0;
                public static double nether = 0.1;
                public static double end = 0.05;
            }
        }

        public static final class Adaptive {
            private static final String PREFIX = "server.adaptive.";
            public static boolean enabled = true;
            public static int targetTps = 20;
            public static double minExtraDrop = 0.0;
            public static double maxExtraDrop = 0.5;
            public static double response = 0.15;
        }

        public static final class AI {
            private static final String PREFIX = "server.ai.";
            public static boolean throttleEnabled = false;
            public static double throttleProbAtFullLoad = 0.35;
        }

        public static final class Path {
            private static final String PREFIX = "server.path.";
            public static boolean cooldownEnabled = true;
            public static int cooldownTicks = 10;
        }

        public static final class RandomTicks {
            private static final String PREFIX = "server.randomticks.";
            public static boolean scaleEnabled = true;
            public static double minFraction = 0.5;
        }

        public static final class Items {
            private static final String PREFIX = "server.items.";
            public static boolean mergeCooldownEnabled = true;
            public static int mergeCooldownTicks = 5;
        }

        public static final class Hopper {
            private static final String PREFIX = "server.hopper.";
            public static boolean idleSkipEnabled = true;
            public static int idleCheckIntervalTicks = 8;
        }
    }

    public static final class Metrics {
        private static final String PREFIX = "metrics.";
        public static boolean enabled = true;
        public static int clientLogSeconds = 5;
        public static int serverLogSeconds = 5;
    }

    public static boolean mathLutEnabled = true;
    public static boolean entityCollisionCacheEnabled = true;

    static {
        // Client
        register(Client.Particles.PREFIX + "enabled", b -> Client.Particles.enabled = b, () -> Client.Particles.enabled);
        register(Client.Particles.PREFIX + "max_new_per_second", i -> Client.Particles.maxNewPerSecond = i, () -> Client.Particles.maxNewPerSecond);
        register(Client.Particles.PREFIX + "drop_fraction", d -> Client.Particles.dropFraction = d, () -> Client.Particles.dropFraction);
        register(Client.Particles.PREFIX + "max_distance", d -> Client.Particles.maxDistance = d, () -> Client.Particles.maxDistance);
        register(Client.Particles.PREFIX + "offscreen_bonus_drop", d -> Client.Particles.offscreenBonusDrop = d, () -> Client.Particles.offscreenBonusDrop);
        register(Client.Particles.PREFIX + "distance_bonus_drop", d -> Client.Particles.distanceBonusDrop = d, () -> Client.Particles.distanceBonusDrop);

        register(Client.Particles.DimensionBonuses.PREFIX + "enabled", b -> Client.Particles.DimensionBonuses.enabled = b, () -> Client.Particles.DimensionBonuses.enabled);
        register(Client.Particles.DimensionBonuses.PREFIX + "overworld", d -> Client.Particles.DimensionBonuses.overworld = d, () -> Client.Particles.DimensionBonuses.overworld);
        register(Client.Particles.DimensionBonuses.PREFIX + "nether", d -> Client.Particles.DimensionBonuses.nether = d, () -> Client.Particles.DimensionBonuses.nether);
        register(Client.Particles.DimensionBonuses.PREFIX + "end", d -> Client.Particles.DimensionBonuses.end = d, () -> Client.Particles.DimensionBonuses.end);

        register(Client.Adaptive.PREFIX + "enabled", b -> Client.Adaptive.enabled = b, () -> Client.Adaptive.enabled);
        register(Client.Adaptive.PREFIX + "target_fps", i -> Client.Adaptive.targetFps = i, () -> Client.Adaptive.targetFps);
        register(Client.Adaptive.PREFIX + "min_extra_drop", d -> Client.Adaptive.minExtraDrop = d, () -> Client.Adaptive.minExtraDrop);
        register(Client.Adaptive.PREFIX + "max_extra_drop", d -> Client.Adaptive.maxExtraDrop = d, () -> Client.Adaptive.maxExtraDrop);
        register(Client.Adaptive.PREFIX + "response", d -> Client.Adaptive.response = d, () -> Client.Adaptive.response);

        register(Client.Entity.Tick.PREFIX + "throttle.enabled", b -> Client.Entity.Tick.throttleEnabled = b, () -> Client.Entity.Tick.throttleEnabled);
        register(Client.Entity.Tick.PREFIX + "throttle.offscreen_skip_chance", d -> Client.Entity.Tick.offscreenSkipChance = d, () -> Client.Entity.Tick.offscreenSkipChance);
        register(Client.Entity.Tick.PREFIX + "throttle.far_skip_chance", d -> Client.Entity.Tick.farSkipChance = d, () -> Client.Entity.Tick.farSkipChance);
        register(Client.Entity.Tick.PREFIX + "throttle.far_distance", d -> Client.Entity.Tick.farDistance = d, () -> Client.Entity.Tick.farDistance);

        register(Client.ChunkRebuild.PREFIX + "budget.enabled", b -> Client.ChunkRebuild.budgetEnabled = b, () -> Client.ChunkRebuild.budgetEnabled);
        register(Client.ChunkRebuild.PREFIX + "budget.per_frame", i -> Client.ChunkRebuild.rebuildsPerFrame = i, () -> Client.ChunkRebuild.rebuildsPerFrame);

        // Server
        register(Server.Particles.PREFIX + "enabled", b -> Server.Particles.enabled = b, () -> Server.Particles.enabled);
        register(Server.Particles.PREFIX + "drop_fraction", d -> Server.Particles.dropFraction = d, () -> Server.Particles.dropFraction);
        register(Server.Particles.PREFIX + "disable_sprinting", b -> Server.Particles.disableSprinting = b, () -> Server.Particles.disableSprinting);

        register(Server.Particles.DimensionBonuses.PREFIX + "enabled", b -> Server.Particles.DimensionBonuses.enabled = b, () -> Server.Particles.DimensionBonuses.enabled);
        register(Server.Particles.DimensionBonuses.PREFIX + "overworld", d -> Server.Particles.DimensionBonuses.overworld = d, () -> Server.Particles.DimensionBonuses.overworld);
        register(Server.Particles.DimensionBonuses.PREFIX + "nether", d -> Server.Particles.DimensionBonuses.nether = d, () -> Server.Particles.DimensionBonuses.nether);
        register(Server.Particles.DimensionBonuses.PREFIX + "end", d -> Server.Particles.DimensionBonuses.end = d, () -> Server.Particles.DimensionBonuses.end);

        register(Server.Adaptive.PREFIX + "enabled", b -> Server.Adaptive.enabled = b, () -> Server.Adaptive.enabled);
        register(Server.Adaptive.PREFIX + "target_tps", i -> Server.Adaptive.targetTps = i, () -> Server.Adaptive.targetTps);
        register(Server.Adaptive.PREFIX + "min_extra_drop", d -> Server.Adaptive.minExtraDrop = d, () -> Server.Adaptive.minExtraDrop);
        register(Server.Adaptive.PREFIX + "max_extra_drop", d -> Server.Adaptive.maxExtraDrop = d, () -> Server.Adaptive.maxExtraDrop);
        register(Server.Adaptive.PREFIX + "response", d -> Server.Adaptive.response = d, () -> Server.Adaptive.response);

        register(Server.AI.PREFIX + "throttle.enabled", b -> Server.AI.throttleEnabled = b, () -> Server.AI.throttleEnabled);
        register(Server.AI.PREFIX + "throttle.prob_full_load", d -> Server.AI.throttleProbAtFullLoad = d, () -> Server.AI.throttleProbAtFullLoad);

        register(Server.Path.PREFIX + "cooldown.enabled", b -> Server.Path.cooldownEnabled = b, () -> Server.Path.cooldownEnabled);
        register(Server.Path.PREFIX + "cooldown.ticks", i -> Server.Path.cooldownTicks = i, () -> Server.Path.cooldownTicks);

        register(Server.RandomTicks.PREFIX + "scale.enabled", b -> Server.RandomTicks.scaleEnabled = b, () -> Server.RandomTicks.scaleEnabled);
        register(Server.RandomTicks.PREFIX + "min_fraction", d -> Server.RandomTicks.minFraction = d, () -> Server.RandomTicks.minFraction);

        register(Server.Items.PREFIX + "merge.cooldown.enabled", b -> Server.Items.mergeCooldownEnabled = b, () -> Server.Items.mergeCooldownEnabled);
        register(Server.Items.PREFIX + "merge.cooldown.ticks", i -> Server.Items.mergeCooldownTicks = i, () -> Server.Items.mergeCooldownTicks);

        register(Server.Hopper.PREFIX + "idle_skip.enabled", b -> Server.Hopper.idleSkipEnabled = b, () -> Server.Hopper.idleSkipEnabled);
        register(Server.Hopper.PREFIX + "idle_skip.interval_ticks", i -> Server.Hopper.idleCheckIntervalTicks = i, () -> Server.Hopper.idleCheckIntervalTicks);

        // Metrics
        register(Metrics.PREFIX + "enabled", b -> Metrics.enabled = b, () -> Metrics.enabled);
        register(Metrics.PREFIX + "client.log_seconds", i -> Metrics.clientLogSeconds = i, () -> Metrics.clientLogSeconds);
        register(Metrics.PREFIX + "server.log_seconds", i -> Metrics.serverLogSeconds = i, () -> Metrics.serverLogSeconds);

        // Misc
        register("math.lut.enabled", b -> mathLutEnabled = b, () -> mathLutEnabled);
        register("entity.collision.cache_inside_wall", b -> entityCollisionCacheEnabled = b, () -> entityCollisionCacheEnabled);
    }

    private DefaultConfig() {}

    public static void load() {
        Path configFile = getConfigPath();
        Path oldConfigFile = configFile.getParent().resolve(OLD_FILE_NAME);

        if (Files.exists(oldConfigFile) && !Files.exists(configFile)) {
            try {
                Files.move(oldConfigFile, configFile);
                LOGGER.info("Migrated {} to {}", OLD_FILE_NAME, FILE_NAME);
            } catch (IOException e) {
                LOGGER.error("Failed to migrate config file", e);
            }
        }

        Properties props = new Properties();
        if (Files.exists(configFile)) {
            try (FileInputStream fis = new FileInputStream(configFile.toFile())) {
                props.load(fis);
            } catch (IOException e) {
                LOGGER.error("Failed to load config file", e);
            }
        }

        for (ConfigProperty<?> property : properties) {
            property.load(props);
        }

        save();
    }

    public static void save() {
        Path configFile = getConfigPath();
        Properties props = new Properties();

        for (ConfigProperty<?> property : properties) {
            property.save(props);
        }

        try (FileOutputStream fos = new FileOutputStream(configFile.toFile())) {
            props.store(fos, "DefaultMod configuration");
        } catch (IOException e) {
            LOGGER.error("Failed to save config file", e);
        }
    }

    private static Path getConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
    }

    private static <T> void register(String key, Consumer<T> setter, Supplier<T> getter) {
        properties.add(new ConfigProperty<>(key, setter, getter));
    }

    private static class ConfigProperty<T> {
        private final String key;
        private final Consumer<T> setter;
        private final Supplier<T> getter;
        private final T defaultValue;

        ConfigProperty(String key, Consumer<T> setter, Supplier<T> getter) {
            this.key = key;
            this.setter = setter;
            this.getter = getter;
            this.defaultValue = getter.get();
        }

        void load(Properties props) {
            setter.accept(parse(props.getProperty(key, String.valueOf(defaultValue))));
        }

        void save(Properties props) {
            props.setProperty(key, String.valueOf(getter.get()));
        }

        @SuppressWarnings("unchecked")
        private T parse(String value) {
            if (defaultValue instanceof Boolean) {
                return (T) Boolean.valueOf(value);
            } else if (defaultValue instanceof Integer) {
                return (T) (Integer) parseInt(value, (Integer) defaultValue);
            } else if (defaultValue instanceof Double) {
                return (T) (Double) parseDouble(value, (Double) defaultValue);
            }
            return (T) value;
        }
    }

    private static int parseInt(String v, int def) {
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static double parseDouble(String v, double def) {
        try {
            return Double.parseDouble(v);
        } catch (NumberFormatException e) {
            return def;
        }
    }
}