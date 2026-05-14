package dev.local.create_accessories_compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.bus.api.IEventBus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.function.Predicate;

@Mod(CreateAccessoriesCompat.MOD_ID)
public final class CreateAccessoriesCompat {
    public static final String MOD_ID = "create_accessories_compat";

    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final ResourceLocation AVIATORS_GOGGLES = ResourceLocation.fromNamespaceAndPath("aeronautics", "aviators_goggles");

    public CreateAccessoriesCompat(IEventBus modBus) {
        registerCreateGogglesPredicate();
        modBus.addListener(this::onClientSetup);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(CreateAccessoriesCompatClient::registerRenderers);
    }

    static Item aviatorsGogglesItem() {
        return BuiltInRegistries.ITEM.get(AVIATORS_GOGGLES);
    }

    private static void registerCreateGogglesPredicate() {
        if (!ModList.get().isLoaded("create") || !ModList.get().isLoaded("aeronautics")) {
            return;
        }

        try {
            Class<?> gogglesItem = Class.forName("com.simibubi.create.content.equipment.goggles.GogglesItem");
            Method addPredicate = gogglesItem.getMethod("addIsWearingPredicate", Predicate.class);
            addPredicate.invoke(null, (Predicate<Player>) CreateAccessoriesCompat::isWearingAviatorsGoggles);
        } catch (ReflectiveOperationException | LinkageError exception) {
            LOGGER.warn("Could not register Create goggles predicate for Aeronautics goggles", exception);
        }
    }

    private static boolean isWearingAviatorsGoggles(Player player) {
        return isAviatorsGoggles(player.getItemBySlot(EquipmentSlot.HEAD))
                || isEquippedInCurios(player)
                || isEquippedInAccessories(player);
    }

    private static boolean isAviatorsGoggles(ItemStack stack) {
        return !stack.isEmpty() && AVIATORS_GOGGLES.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    private static boolean isEquippedInCurios(Player player) {
        if (!ModList.get().isLoaded("curios")) {
            return false;
        }

        try {
            Class<?> curiosApi = Class.forName("top.theillusivec4.curios.api.CuriosApi");
            Method getCuriosInventory = curiosApi.getMethod("getCuriosInventory", LivingEntity.class);
            Optional<?> inventory = (Optional<?>) getCuriosInventory.invoke(null, player);

            if (inventory.isEmpty()) {
                return false;
            }

            Method isEquipped = inventory.get().getClass().getMethod("isEquipped", Predicate.class);
            return (boolean) isEquipped.invoke(inventory.get(), (Predicate<ItemStack>) CreateAccessoriesCompat::isAviatorsGoggles);
        } catch (ReflectiveOperationException | LinkageError exception) {
            return false;
        }
    }

    private static boolean isEquippedInAccessories(Player player) {
        if (!ModList.get().isLoaded("accessories")) {
            return false;
        }

        try {
            Class<?> capabilityClass = Class.forName("io.wispforest.accessories.api.AccessoriesCapability");
            Method getCapability = capabilityClass.getMethod("get", LivingEntity.class);
            Object capability = getCapability.invoke(null, player);

            if (capability == null) {
                return false;
            }

            Method isEquipped = capabilityClass.getMethod("isEquipped", Predicate.class);
            return (boolean) isEquipped.invoke(capability, (Predicate<ItemStack>) CreateAccessoriesCompat::isAviatorsGoggles);
        } catch (ReflectiveOperationException | LinkageError exception) {
            return false;
        }
    }
}
