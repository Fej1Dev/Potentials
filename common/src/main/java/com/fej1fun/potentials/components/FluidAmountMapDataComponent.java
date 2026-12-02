package com.fej1fun.potentials.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.architectury.fluid.FluidStack;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.io.Serializable;
import java.util.*;

public class FluidAmountMapDataComponent implements Serializable {

    public static final Codec<FluidAmountMapDataComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.FLUID.byNameCodec().listOf().fieldOf("fluids")
                    .forGetter(component ->
                        component.fluids.stream().toList()),
            Codec.LONG.listOf().fieldOf("amounts").forGetter(component -> component.amounts)
    ).apply(instance, FluidAmountMapDataComponent::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidAmountMapDataComponent> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.FLUID).apply(ByteBufCodecs.list()), component ->
                    component.fluids.stream().toList(),
            ByteBufCodecs.VAR_LONG.apply(ByteBufCodecs.list()), component -> component.amounts,
            FluidAmountMapDataComponent::new
    );

    protected final List<Fluid> fluids;
    protected final List<Long> amounts;

    public FluidAmountMapDataComponent(final Map<Fluid, Long> fluidAmounts) {
        if (fluidAmounts.isEmpty()) throw new IllegalArgumentException("Map<Fluid, Long> Cannot be empty");
        this.fluids = new ArrayList<>(fluidAmounts.keySet());
        this.amounts = new ArrayList<>(fluidAmounts.values());
    }
    public FluidAmountMapDataComponent(final List<Fluid> fluids, final List<Long> amounts) {
        if (fluids.isEmpty()) throw new IllegalArgumentException("List<Fluid> Cannot be empty");
        if (amounts.isEmpty()) throw new IllegalArgumentException("List<Long> Cannot be empty");
        if (fluids.size() != amounts.size()) throw new IllegalArgumentException("List<Fluid> must be the same length as List<Long>");

        this.fluids = Arrays.asList(fluids.toArray(new Fluid[0]));
        this.amounts = Arrays.asList(amounts.toArray(new Long[0]));
    }

    public static FluidAmountMapDataComponent create(final List<FluidStack> fluidStacks) {
        if (fluidStacks.isEmpty()) throw new IllegalArgumentException("List<FluidStack> Cannot be empty");

        return new FluidAmountMapDataComponent(fluidStacks.stream().map(FluidStack::getFluid).toList(), fluidStacks.stream().map(FluidStack::getAmount).toList());
    }
    public static FluidAmountMapDataComponent emptyWithSize(int size) {
        List<Fluid> fluids = NonNullList.withSize(size, Fluids.EMPTY);
        List<Long> amounts = NonNullList.withSize(size, 0L);
        return new FluidAmountMapDataComponent(fluids, amounts);
    }

    public List<FluidStack> asFluidStackList() {
        ArrayList<FluidStack> stacks = new ArrayList<>(this.fluids.size());
        for (int i = 0; i < this.fluids.size(); i++)
            stacks.add(getAsFluidStack(i));
        stacks.trimToSize();

        return Collections.unmodifiableList(stacks);
    }

    public Map<Fluid, Long> asFluidAmountMap() {
        Map<Fluid, Long> map = new HashMap<>();
        for (int i = 0; i < this.fluids.size(); i++)
            map.put(getFluid(i), getAmount(i));
        return map;
    }

    public Fluid getFluid(int i) {
        return this.fluids.get(i);
    }

    public long getAmount(int i) {
        return this.amounts.get(i);
    }

    public FluidStack getAsFluidStack(int i) {
        return FluidStack.create(getFluid(i), getAmount(i));
    }

    public FluidAmountMapDataComponent setFluid(int i, Fluid fluid) {
        this.fluids.set(i, fluid);
        return new FluidAmountMapDataComponent(this.fluids, this.amounts);
    }

    public FluidAmountMapDataComponent setAmount(int i, Long amount) {
        this.amounts.set(i, amount);
        return new FluidAmountMapDataComponent(this.fluids, this.amounts);
    }

    public FluidAmountMapDataComponent setFluidStack(int i, FluidStack stack) {
        setFluid(i, stack.getFluid());
        setAmount(i, stack.getAmount());
        return new FluidAmountMapDataComponent(this.fluids, this.amounts);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof FluidAmountMapDataComponent component)
            return component.fluids.equals(this.fluids) && component.amounts.equals(this.amounts);
        return super.equals(obj);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.fluids, this.amounts);
    }
}
