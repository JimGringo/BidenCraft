package net.thog.bidencraft.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCollisionHandler;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.thog.bidencraft.effect.BidenEffects;
import net.thog.bidencraft.sound.BidenSounds;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HotDogMeatBlock extends Block {
    public static final MapCodec<HotDogMeatBlock> CODEC = createCodec(HotDogMeatBlock::new);

    private static final int SINK_SOUND_INTERVAL = 20;
    private static final Map<UUID, Long> LAST_SINK_SOUND_TICK = new HashMap<>();

    public HotDogMeatBlock(Settings settings) {
        super(settings);
    }

    @Override
    public MapCodec<HotDogMeatBlock> getCodec() {
        return CODEC;
    }

    @Override
    protected boolean isSideInvisible(BlockState state, BlockState stateFrom, Direction direction) {
        return stateFrom.isOf(this) ? true : super.isSideInvisible(state, stateFrom, direction);
    }

    @Override
    protected void onEntityCollision(BlockState state, World world, BlockPos pos, Entity entity, EntityCollisionHandler handler, boolean bl) {
        if ((entity instanceof LivingEntity living) && entity.getBlockStateAtPos().isOf(this)){
            living.slowMovement(state, new Vec3d(.4f, .25f, .4f));
            if (!world.isClient() && entity instanceof ServerPlayerEntity player){
                UUID id = player.getUuid();
                long now = world.getTime();
                Long last = LAST_SINK_SOUND_TICK.get(id);
                if (last == null || now < last || now - last >= SINK_SOUND_INTERVAL) {
                    world.playSound(
                            null,
                            pos.getX(), pos.getY(), pos.getZ(),
                            BidenSounds.SINKING_IN_MEAT,
                            net.minecraft.sound.SoundCategory.PLAYERS,
                            1f, 1.0f
                    );
                    LAST_SINK_SOUND_TICK.put(id, now);
                }
            }
        }
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        if (context instanceof EntityShapeContext entityShapeContext){
            Entity entity = entityShapeContext.getEntity();
            if (entity != null){
                boolean bl = entity instanceof FallingBlockEntity;
                boolean dl = entity instanceof ItemEntity;
                if(dl || bl || canWalkOnMeat(entity)){
                    return super.getCollisionShape(state, world, pos, context);
                }
            }
        }
        return VoxelShapes.empty();
    }

    @Override
    protected VoxelShape getCullingShape(BlockState state) {
        return VoxelShapes.empty();
    }

    @Override
    protected VoxelShape getCameraCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VoxelShapes.fullCube();
    }

    public static void clearSoundCooldowns(){
        LAST_SINK_SOUND_TICK.clear();
    }
    public static boolean canWalkOnMeat(Entity entity) {
        if (entity.getType().isIn(EntityTypeTags.POWDER_SNOW_WALKABLE_MOBS)) {
            return true;
        } else {
            return entity instanceof LivingEntity && !((LivingEntity)entity).hasStatusEffect(BidenEffects.SinkInHotDog);
        }
    }
}