package com.fej1fun.potentials.fabric.fluid;

import com.fej1fun.potentials.fabric.utils.DeferredParticipant;
import com.fej1fun.potentials.fluid.FluidSnapshots;
import com.fej1fun.potentials.fluid.UniversalFluidStorage;
import dev.architectury.fluid.FluidStack;
import dev.architectury.hooks.fluid.fabric.FluidStackHooksFabric;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;

import java.util.List;

public class SingleSlotFluidStorage extends SnapshotParticipant<List<FluidStack>> implements SingleSlotStorage<FluidVariant> {
    private final UniversalFluidStorage fluidStorage;
    private final int slot;
    private final DeferredParticipant deferredParticipant;

    public SingleSlotFluidStorage(UniversalFluidStorage fluidStorage, int slot) {
        this.fluidStorage = fluidStorage;
        this.slot = slot;
        this.deferredParticipant = DeferredParticipant.of(fluidStorage);
    }

    @Override
    public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
        if (resource.isBlank())
            return 0;
        if (fluidStorage.deferUntilCommit()) {
            long pending = deferredParticipant.getPending(resource, false);
            long filled = Math.clamp(fluidStorage.fill(FluidStackHooksFabric.fromFabric(resource, maxAmount / 81L + pending), true) - pending, 0L, maxAmount / 81L);
            if (filled > 0)
                deferredParticipant.defer(transaction, resource, false, filled, () -> fluidStorage.fill(FluidStackHooksFabric.fromFabric(resource, filled), false));
            return filled * 81L;
        }
        if (!(fluidStorage instanceof ContainerItemFluidStorage))
            updateSnapshots(transaction);
        return fluidStorage.fill(FluidStackHooksFabric.fromFabric(resource, maxAmount / 81L), false) * 81L;
    }

    @Override
    public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
        if (fluidStorage.deferUntilCommit()) {
            long pending = deferredParticipant.getPending(resource, true);
            long drained = Math.clamp(fluidStorage.drain(FluidStackHooksFabric.fromFabric(resource, maxAmount / 81L + pending), true).getAmount() - pending, 0L, maxAmount / 81L);
            if (drained > 0)
                deferredParticipant.defer(transaction, resource, true, drained, () -> fluidStorage.drain(FluidStackHooksFabric.fromFabric(resource, drained), false));
            return drained * 81L;
        }
        if (!(fluidStorage instanceof ContainerItemFluidStorage))
            updateSnapshots(transaction);
        return fluidStorage.drain(FluidStackHooksFabric.fromFabric(resource, maxAmount / 81L), false).getAmount() * 81L;
    }

    @Override
    public boolean isResourceBlank() {
        return fluidStorage.getFluidInTank(slot).isEmpty();
    }

    @Override
    public FluidVariant getResource() {
        return FluidStackHooksFabric.toFabric(fluidStorage.getFluidInTank(slot));
    }

    @Override
    public long getAmount() {
        return fluidStorage.getFluidInTank(slot).getAmount()*81;
    }

    @Override
    public long getCapacity() {
        return fluidStorage.getTankCapacity(slot)*81;
    }

    @Override
    public void updateSnapshots(TransactionContext transaction) {
        FabricFluidStorage.of(fluidStorage).updateSnapshots(transaction);
    }

    @Override
    protected List<FluidStack> createSnapshot() {
        return FluidSnapshots.take(fluidStorage);
    }

    @Override
    protected void readSnapshot(List<FluidStack> snapshot) {
        FluidSnapshots.restore(fluidStorage, snapshot);
    }

    @Override
    protected void onFinalCommit() {
        fluidStorage.onChange();
    }
}
