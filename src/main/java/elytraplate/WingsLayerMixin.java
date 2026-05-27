package elytraplate.mixin;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;

import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.model.ElytraModel;

import com.mojang.blaze3d.vertex.PoseStack;

@Mixin(WingsLayer.class)
public abstract class WingsLayerMixin {
	@Shadow
	@Final
	private ElytraModel elytraModel;
	@Shadow
	@Final
	private ElytraModel elytraBabyModel;
	@Shadow
	@Final
	private EquipmentLayerRenderer equipmentRenderer;

	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void render(PoseStack pose, MultiBufferSource buffer, int light, HumanoidRenderState state, float p_371865_, float p_371528_, CallbackInfo callback) {
		ItemStack stack = state.chestEquipment;
		if (stack.has(DataComponents.GLIDER)) {
			ResourceLocation texture = getPlayerElytraTexture(state);
			ElytraModel model = state.isBaby ? this.elytraBabyModel : this.elytraModel;
			pose.pushPose();
			pose.translate(0f, 0f, 0.125f);
			model.setupAnim(state);
			this.equipmentRenderer.renderLayers(EquipmentClientInfo.LayerType.WINGS, EquipmentAssets.ELYTRA, model, stack, pose, buffer, light, texture);
			pose.popPose();
			callback.cancel();
		}
	}

	@Invoker("getPlayerElytraTexture")
	public static ResourceLocation getPlayerElytraTexture(HumanoidRenderState state) {
		throw new AssertionError();
	}
}