package fr.formiko.villageoys.util;

import fr.formiko.villageoys.VillageoysPlugin;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.BlockState;
import org.bukkit.structure.Structure;
import org.bukkit.structure.StructureManager;

// import java.io.File;
// import java.io.FileInputStream;
// import java.io.FileNotFoundException;
// import java.io.InputStream;
// import java.util.Comparator;
// import java.util.Iterator;
// import java.util.List;
// import java.util.Locale;
// import org.slf4j.Logger;
// import com.google.common.collect.Lists;
// import com.mojang.logging.LogUtils;
// import net.minecraft.core.BlockPos;
// import net.minecraft.core.HolderGetter;
// import net.minecraft.core.IdMapper;
// import net.minecraft.core.Vec3i;
// import net.minecraft.core.registries.BuiltInRegistries;
// import net.minecraft.nbt.CompoundTag;
// import net.minecraft.nbt.ListTag;
// import net.minecraft.nbt.NbtAccounter;
// import net.minecraft.nbt.NbtIo;
// import net.minecraft.nbt.NbtUtils;
// import net.minecraft.world.level.block.Block;
// import net.minecraft.world.level.block.Blocks;
// import net.minecraft.world.level.block.state.BlockState;
// import net.minecraft.world.phys.Vec3;

/**
 * This class is an adaptation of Dawn of Time Village one.
 * It is used to iterate over structures.
 */

public class BuildingPlan {
    private final NamespacedKey key;
    private final List<BlockState> blocks;

    public BuildingPlan(NamespacedKey key) {
        this.key = key;
        blocks = new ArrayList<>();
        StructureManager structureManager = Bukkit.getStructureManager();

        // loadStructure(...) instead of getStructure(...) because is might not be loaded into the server RAM memory
        Structure structure = structureManager.loadStructure(key);
        // VillageoysPlugin.getInstance().getLogger().info("All structures: " + structureManager.getStructures());

        VillageoysPlugin.getInstance().getLogger().info("Structure loaded: " + key);
        VillageoysPlugin.getInstance().getLogger().info("structure: " + structure);
        // VillageoysPlugin.getInstance().getLogger().info("structure.getSize(): " + structure.getSize());
        // VillageoysPlugin.getInstance().getLogger().info("structure.getEntityCount(): " + structure.getEntityCount());
        // VillageoysPlugin.getInstance().getLogger().info("structure.getPaletteCount(): " + structure.getPaletteCount());
        // VillageoysPlugin.getInstance().getLogger().info("structure.getPalettes(): " + structure.getPalettes());

        structure.getPalettes().getFirst().getBlocks().stream().filter(b -> b.getBlockData().getMaterial() != Material.STRUCTURE_BLOCK)
                .forEach(blocks::add);


        Comparator<BlockState> comparator = Comparator.<BlockState>comparingInt(pY -> pY.getY()).thenComparingInt(pX -> pX.getX())
                .thenComparingInt(pZ -> pZ.getZ());
        blocks.sort(comparator);
        // VillageoysPlugin.getInstance().getLogger()
        // .info("structure blocks: " + blocks.stream().map(blockState -> blockState.getBlockData().getMaterial()).toList());

        // VillageoysPlugin.getInstance().getLogger()
        // .info("structure 1st block: " + structure.getPalettes().getFirst().getBlocks().getFirst().getBlockData().getAsString());
        // VillageoysPlugin.getInstance().getLogger()
        // .info("structure 1st block: " + structure.getPalettes().getFirst().getBlocks().getFirst().getX() + " "
        // + structure.getPalettes().getFirst().getBlocks().getFirst().getY() + " "
        // + structure.getPalettes().getFirst().getBlocks().getFirst().getZ());
    }

    public List<BlockState> getBlocks() { return blocks; }

    public void instantBuild(Location location) {
        Bukkit.getRegionScheduler().run(VillageoysPlugin.getInstance(), location, task -> {
            VillageoysPlugin.getInstance().getLogger().info("instantBuild: " + key);
            while (hasNext()) {
                placeNext(location);
            }
        });
    }

    private boolean hasNext() { return !blocks.isEmpty(); }

    private void placeNext(Location location) {
        BlockState block = blocks.getFirst();
        location.getBlock().getRelative(block.getX(), block.getY(), block.getZ()).setBlockData(block.getBlockData());
        blocks.removeFirst();
    }

    public void slowBuild(Location location) {
        Bukkit.getRegionScheduler().runAtFixedRate(VillageoysPlugin.getInstance(), location, task -> {
            VillageoysPlugin.getInstance().getLogger().info("slowBuild: " + key);
            if (hasNext()) {
                placeNext(location);
            } else {
                task.cancel();
            }
        }, 1, 1);
    }
}
// private static final Logger LOGGER = LogUtils.getLogger();
// private final List<BlockInfo> blocks = Lists.newArrayList();
// private final List<EntityInfo> entities = Lists.newArrayList();
// private Vec3i dimensions = Vec3i.ZERO;

// public static BuildingPlan createFromResourceFile(File resource) {
// try (InputStream inputStream = new FileInputStream(resource)) {
// CompoundTag tag = NbtIo.readCompressed(inputStream, new NbtAccounter(Long.MAX_VALUE, Integer.MAX_VALUE));
// BuildingPlan plan = new BuildingPlan();
// HolderGetter<Block> blockLookup = BuiltInRegistries.BLOCK.asLookup();
// plan.readStructureFromNbt(blockLookup, tag);
// // return plan.withoutAirBlocks();
// return plan;
// } catch (FileNotFoundException fileNotFoundException) {
// LOGGER.error("Structure not found {}", resource, fileNotFoundException);
// return null;
// } catch (Throwable throwable) {
// LOGGER.error("Couldn't load structure {}", resource, throwable);
// return null;
// }
// }

// private void readStructureFromNbt(HolderGetter<Block> blockGetter, CompoundTag tag) {
// /** Size **/
// ListTag sizeTag = tag.getList("size", 3);
// this.dimensions = new Vec3i(sizeTag.getInt(0), sizeTag.getInt(1), sizeTag.getInt(2));
// /** Blocks **/
// ListTag blocksTag = tag.getList("blocks", 10);
// /** Palette **/
// ListTag paletteTag;
// if (tag.contains("palettes", 9)) {
// ListTag palettesTag = tag.getList("palettes", 9);
// paletteTag = palettesTag.getList(0);
// } else {
// paletteTag = tag.getList("palette", 10);
// }
// /** Entities **/
// ListTag entitiesTag = tag.getList("entities", 10);
// for (int i = 0; i < entitiesTag.size(); ++i) {
// CompoundTag entityTag = entitiesTag.getCompound(i);
// ListTag posTag = entityTag.getList("pos", 6);
// Vec3 vec3 = new Vec3(posTag.getDouble(0), posTag.getDouble(1), posTag.getDouble(2));
// ListTag blockPosTag = entityTag.getList("blockPos", 3);
// BlockPos blockPos = new BlockPos(blockPosTag.getInt(0), blockPosTag.getInt(1), blockPosTag.getInt(2));
// if (entityTag.contains("nbt")) {
// CompoundTag nbtTag = entityTag.getCompound("nbt");
// this.entities.add(new EntityInfo(vec3, blockPos, nbtTag));
// }
// }
// buildBlockInfoList(blockGetter, paletteTag, blocksTag);
// }

// private void buildBlockInfoList(HolderGetter<Block> blockGetter, ListTag paletteTag, ListTag blocksTag) {
// Palette palette = new Palette();
// for (int i = 0; i < paletteTag.size(); ++i) {
// palette.addMapping(NbtUtils.readBlockState(blockGetter, paletteTag.getCompound(i)), i);
// }

// List<BlockInfo> blockInfoList = Lists.newArrayList();
// for (int i = 0; i < blocksTag.size(); ++i) {
// CompoundTag blockTag = blocksTag.getCompound(i);
// ListTag posTag = blockTag.getList("pos", 3);
// BlockPos blockPos = new BlockPos(posTag.getInt(0), posTag.getInt(1), posTag.getInt(2));
// BlockState blockState = palette.stateFor(blockTag.getInt("state"));
// CompoundTag nbtTag;
// if (blockTag.contains("nbt")) {
// nbtTag = blockTag.getCompound("nbt");
// } else {
// nbtTag = null;
// }
// BlockInfo blockInfo = new BlockInfo(blockPos, blockState, nbtTag);
// blockInfoList.add(blockInfo);
// }
// sortBlocks(blockInfoList);
// this.blocks.addAll(blockInfoList);
// }

// private void sortBlocks(List<BlockInfo> list) {
// Comparator<BlockInfo> comparator = Comparator.<BlockInfo>comparingInt((pY) -> {
// return pY.pos.getY();
// }).thenComparingInt((pX) -> {
// return pX.pos.getX();
// }).thenComparingInt((pZ) -> {
// return pZ.pos.getZ();
// });
// list.sort(comparator);
// }

// public BuildingPlan withoutAirBlocks() {
// List<BlockInfo> toRemove = Lists.newArrayList();
// for (BlockInfo info : this.blocks) {
// if (info.state.isAir()) {
// toRemove.add(info);
// }
// }
// this.blocks.removeAll(toRemove);
// return this;
// }

// public Block getBlock(int index) { return this.blocks.get(index).state.getBlock(); }

// public BlockPos getBlockPos(int index) { return this.blocks.get(index).pos; }

// public BlockState getBlockState(int index) { return this.blocks.get(index).state; }

// public CompoundTag getBlockNBT(int index) { return this.blocks.get(index).nbt; }

// public int getBlocksQuantity() { return this.blocks.size(); }

// public Vec3i getDimensions() { return this.dimensions; }

// public List<EntityInfo> getEntities() { return this.entities; }

// public static record BlockInfo(BlockPos pos, BlockState state, CompoundTag nbt) {
// public String toString() { return String.format(Locale.ROOT, "<BlockInfo | %s | %s | %s>", this.pos, this.state, this.nbt); }
// }

// public static record EntityInfo(Vec3 pos, BlockPos blockPos, CompoundTag nbt) {
// public String toString() { return String.format(Locale.ROOT, "<EntityInfo | %s | %s | %s>", this.pos, this.blockPos, this.nbt); }
// }

// static class Palette implements Iterable<BlockState> {
// public static final BlockState DEFAULT_BLOCK_STATE = Blocks.AIR.defaultBlockState();
// private final IdMapper<BlockState> ids = new IdMapper<>(16);
// private int lastId;

// public int idFor(BlockState state) {
// int i = this.ids.getId(state);
// if (i == -1) {
// i = this.lastId++;
// this.ids.addMapping(state, i);
// }

// return i;
// }

// public BlockState stateFor(int id) {
// BlockState blockstate = this.ids.byId(id);
// return blockstate == null ? DEFAULT_BLOCK_STATE : blockstate;
// }

// public Iterator<BlockState> iterator() { return this.ids.iterator(); }

// public void addMapping(BlockState state, int id) { this.ids.addMapping(state, id); }
// }
// }
