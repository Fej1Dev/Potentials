package com.fej1fun.potentials.capabilities.types;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

@Deprecated(forRemoval = true)
@ApiStatus.ScheduledForRemoval(inVersion = "1.0.0")
public interface NoProviderFluidItemCapabilityHolder<X,Y> extends NoProviderItemCapabilityHolder<X, Y> {

   @Nullable X getCapability(ItemStack stack);
   <T extends Item> void registerForItem(Supplier<T> item);
   Identifier getIdentifier();

}
