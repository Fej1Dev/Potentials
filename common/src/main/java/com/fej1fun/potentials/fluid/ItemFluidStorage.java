package com.fej1fun.potentials.fluid;

import com.fej1fun.potentials.components.FluidAmountMapDataComponent;
import dev.architectury.fluid.FluidStack;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class ItemFluidStorage implements UniversalFluidItemStorage {
    protected final long maxAmount;
    protected final long maxFill;
    protected final long maxDrain;
    protected final ItemStack stack;
    protected final DataComponentType<FluidAmountMapDataComponent> component;
    private final int tanks;

    public ItemFluidStorage(DataComponentType<FluidAmountMapDataComponent> component, ItemStack stack, int tanks, long maxAmount, long maxFill, long maxDrain) {
        this.maxAmount = maxAmount;
        this.maxFill = maxFill;
        this.maxDrain = maxDrain;
        this.stack = stack;
        this.component = component;
        this.tanks = tanks;
    }

    public ItemFluidStorage(DataComponentType<FluidAmountMapDataComponent> component, ItemStack stack, int tanks, long maxAmount) {
        this(component, stack, tanks, maxAmount, maxAmount, maxAmount);
    }

    private FluidAmountMapDataComponent getEmpty() {
        return FluidAmountMapDataComponent.emptyWithSize(this.tanks);
    }

    private FluidAmountMapDataComponent getComponent() {
        return this.stack.getOrDefault(this.component, getEmpty());
    }

    @Override
    public int getTanks() {
        return tanks;
    }

    /**
     * @return A copy of the FluidStack
     */
    @Override
    public FluidStack getFluidInTank(int tank) {
        return getComponent().getAsFluidStack(tank);
    }

    @Override
    public void setFluidInTank(int tank, FluidStack fluidStack) {
        List<FluidStack> fluidStacks = getComponent().asFluidStackList();
        FluidAmountMapDataComponent newComponentValue = new FluidAmountMapDataComponent(fluidStacks.stream().map(FluidStack::getFluid).toList(), fluidStacks.stream().map(FluidStack::getAmount).toList());
        newComponentValue.setFluidStack(tank, fluidStack);
        if (newComponentValue.asFluidStackList().stream().allMatch(FluidStack::isEmpty) && !this.stack.getPrototype().has(this.component))
            this.stack.remove(this.component);
        else
            this.stack.set(this.component, newComponentValue);
    }

    public long getFluidValueInTank(int tank) {
        return getComponent().getAmount(tank);
    }

    @Override
    public long getTankCapacity(int tank) {
        return this.maxAmount;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return true;
    }

    @Override
    public long fill(FluidStack stack, boolean simulate) {
        long filled = 0;
        for (int i = 0; i < getTanks(); i++) {
            if (!isFluidValid(i, stack)) continue;
            if (!(getFluidInTank(i).getFluid() == stack.getFluid() || getFluidInTank(i).isEmpty())) continue;
            if (getFluidValueInTank(i) >= getTankCapacity(i)) continue;
            filled = Math.clamp(Math.min(this.maxFill, stack.getAmount()), 0L, getTankCapacity(i) - getFluidValueInTank(i));
            if (!simulate)
                setFluidInTank(i, stack.copyWithAmount(getFluidValueInTank(i) + filled));

            break;
        }
        return filled;
    }

    @Override
    public FluidStack drain(FluidStack stack, boolean simulate) {
        long drained = 0;
        for (int i = 0; i < getTanks(); i++) {
            if (!isFluidValid(i, stack)) continue;
            if (getFluidInTank(i).isEmpty()) continue;
            if (getFluidInTank(i).getFluid()!=stack.getFluid()) continue;
            drained = Math.min(getFluidValueInTank(i), Math.min(this.maxDrain, stack.getAmount()));
            if (!simulate)
                setFluidInTank(i, stack.copyWithAmount(getFluidValueInTank(i) - drained));

            break;
        }
        return FluidStack.create(stack, drained);
    }

    @Override
    public @NotNull Iterator<FluidStack> iterator() {
        if (this.tanks == 0)
            return Collections.emptyIterator();
        return getComponent().asFluidStackList().iterator();
    }

    @Override
    public ItemStack getContainer() {
        return this.stack;
    }
}
