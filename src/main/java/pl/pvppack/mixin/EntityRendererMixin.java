package pl.pvppack.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import pl.pvppack.Config;
import pl.pvppack.PvpPack;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V", at = @At("TAIL"))
	private void pvppack$hearts(Entity entity, EntityRenderState state, float tickProgress, CallbackInfo ci) {
		// Dopisuje serca tylko do nicku, który gra i tak pokazuje
		if (Config.on("hearts") && entity instanceof Player player && state.nameTag != null) {
			state.nameTag = Component.empty().append(state.nameTag).append(" §c" + PvpPack.hearts(player));
		}
	}
}
