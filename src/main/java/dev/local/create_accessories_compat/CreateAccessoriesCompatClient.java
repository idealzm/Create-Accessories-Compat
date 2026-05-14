package dev.local.create_accessories_compat;

import com.mojang.blaze3d.vertex.PoseStack;
import io.wispforest.accessories.api.client.AccessoriesRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

final class CreateAccessoriesCompatClient {
    private CreateAccessoriesCompatClient() {
    }

    static void registerRenderers() {
        Item aviatorsGoggles = CreateAccessoriesCompat.aviatorsGogglesItem();

        if (ModList.get().isLoaded("accessories")) {
            AccessoriesRendererRegistry.registerArmorRendering(aviatorsGoggles);
        }

        if (ModList.get().isLoaded("curios")) {
            CuriosRendererRegistry.register(aviatorsGoggles, AviatorsGogglesCurioRenderer::new);
        }
    }

    private static final class AviatorsGogglesCurioRenderer implements ICurioRenderer {
        @Override
        public <T extends LivingEntity, M extends EntityModel<T>> void render(
                ItemStack stack,
                SlotContext slotContext,
                PoseStack poseStack,
                RenderLayerParent<T, M> renderLayerParent,
                MultiBufferSource buffer,
                int light,
                float limbSwing,
                float limbSwingAmount,
                float partialTicks,
                float ageInTicks,
                float netHeadYaw,
                float headPitch
        ) {
            T entity = (T) slotContext.entity();

            if (!(renderLayerParent.getModel() instanceof HumanoidModel<?>)) {
                return;
            }

            Minecraft minecraft = Minecraft.getInstance();
            HumanoidModel<T> innerArmor = new HumanoidModel<>(minecraft.getEntityModels().bakeLayer(ModelLayers.PLAYER_INNER_ARMOR));
            HumanoidModel<T> outerArmor = new HumanoidModel<>(minecraft.getEntityModels().bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
            RenderLayerParent<T, HumanoidModel<T>> humanoidParent = (RenderLayerParent<T, HumanoidModel<T>>) renderLayerParent;
            HumanoidArmorLayer<T, HumanoidModel<T>, HumanoidModel<T>> armorLayer = new HumanoidArmorLayer<>(humanoidParent, innerArmor, outerArmor, minecraft.getModelManager());

            ItemStack oldHead = entity.getItemBySlot(EquipmentSlot.HEAD);
            ItemStack oldChest = entity.getItemBySlot(EquipmentSlot.CHEST);
            ItemStack oldLegs = entity.getItemBySlot(EquipmentSlot.LEGS);
            ItemStack oldFeet = entity.getItemBySlot(EquipmentSlot.FEET);

            try {
                entity.setItemSlot(EquipmentSlot.HEAD, stack);
                entity.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
                entity.setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
                entity.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
                armorLayer.render(poseStack, buffer, light, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
            } finally {
                entity.setItemSlot(EquipmentSlot.HEAD, oldHead);
                entity.setItemSlot(EquipmentSlot.CHEST, oldChest);
                entity.setItemSlot(EquipmentSlot.LEGS, oldLegs);
                entity.setItemSlot(EquipmentSlot.FEET, oldFeet);
            }
        }
    }
}
