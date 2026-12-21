package net.thog.bidencraft.block.entity;

import net.fabricmc.fabric.api.blockview.v2.RenderDataBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.math.BlockPos;
import org.jspecify.annotations.Nullable;

public class DungeonBlockEntity extends BlockEntity implements RenderDataBlockEntity {
    @Nullable
    private BlockState mimic;

    public DungeonBlockEntity(BlockPos pos, BlockState state) {
        super(BidenBlockEntities.DUNGEON_BLOCK, pos, state);
    }

    public void setMimic(@Nullable BlockState mimic) {
        this.mimic = mimic;
        markDirty();
        this.world.updateListeners(this.pos, getCachedState(), getCachedState(), Block.NOTIFY_ALL);
    }

    @Override
    @Nullable
    public Object getRenderData() {
        return this.mimic;
    }

    @Override
    protected void readData(ReadView view) {
        super.readData(view);
        this.mimic = view.read("mimic", BlockState.CODEC).orElse(null);
        if (this.world != null && this.world.isClient()) {
            this.world.updateListeners(this.pos, getCachedState(), getCachedState(), Block.NOTIFY_ALL);
        }
    }

    @Override
    protected void writeData(WriteView view) {
        super.writeData(view);
        view.putNullable("mimic", BlockState.CODEC, this.mimic);
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registries) {
        return createComponentlessNbt(registries);
    }
}
