package fr.formiko.villageoys.util;

import fr.formiko.villageoys.BuildingType;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Rotation;

public class Util {
    private Util() {}

    public static org.bukkit.block.Biome getBiome(Location location) {
        return location.getBlock().getBiome();
    }

    public static Rotation getRotationFromString(String rot) {
        return switch (rot) {
            case "NORTH" -> Rotation.NONE;
            case "EAST" -> Rotation.CLOCKWISE;
            case "SOUTH" -> Rotation.FLIPPED;
            case "WEST" -> Rotation.COUNTER_CLOCKWISE;
            default -> Rotation.NONE;
        };
    }
    public static String getStringFromRotation(Rotation rot) {
        return switch (rot) {
            case NONE -> "NORTH";
            case CLOCKWISE -> "EAST";
            case FLIPPED -> "SOUTH";
            case COUNTER_CLOCKWISE -> "WEST";
            default -> "NORTH";
        };
    }
    public static BuildingType getBuildingTypeFromString(String bt) {
        for (BuildingType b : BuildingType.values()) {
            if (b.name().equalsIgnoreCase(bt)) {
                return b;
            }
        }
        return null;
    }

    /**
     * Return the best ground level of a chunk to have the more flat building
     */
    public static int getBestGround(Chunk chunk) {
        Map<Integer, Integer> ground = new HashMap<>();
        int bestGround = 0;
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                if (ground.containsKey(getGround(chunk, x, z))) {
                    ground.put(getGround(chunk, x, z), ground.get(getGround(chunk, x, z)) + 1);
                } else {
                    ground.put(getGround(chunk, x, z), 1);
                }
            }
        }
        int max = 16 * 16;
        int cpt = 0;
        for (int i : ground.keySet().stream().sorted().toArray(Integer[]::new)) {
            cpt += ground.get(i);
            if (cpt > max / 2) {
                bestGround = i;
                break;
            }
        }
        return bestGround;
    }
    public static int getGround(Chunk chunk, int x, int z) {
        int y = 255;
        while (chunk.getBlock(x, y, z).isEmpty() || isLeafBlock(chunk, x, y, z)) {
            y--;
        }
        return y;
    }

    public static boolean isLeafBlock(Chunk chunk, int x, int y, int z) {
        return chunk.getBlock(x, y, z).getType().name().endsWith("_LEAVES");
    }
}
