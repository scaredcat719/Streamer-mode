package dev.miami.streamer.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.authlib.GameProfile;
import dev.miami.streamer.StreamerConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin(PlayerInfo.class)
public class PlayerInfoMixin {

    @Shadow @Final private GameProfile profile;

    @ModifyReturnValue(method = "getSkin", at = @At("RETURN"))
    private PlayerSkin hideSkin(PlayerSkin original) {
        StreamerConfig cfg = StreamerConfig.getInstance();
        if (!cfg.isEnabled() || !cfg.isHideSkin()) return original;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return original;
        if (!profile.id().equals(mc.player.getGameProfile().id())) return original;

        boolean slim = original.model() == PlayerModelType.SLIM;

        ClientAsset.Texture replacementBody = new ClientAsset.ResourceTexture(
                Identifier.fromNamespaceAndPath("streamer", "skins/" + (slim ? "alex" : "steve"))
        );

        return new PlayerSkin(
                replacementBody,
                original.cape(),
                original.elytra(),
                slim ? PlayerModelType.SLIM : PlayerModelType.WIDE,
                original.secure()
        );
    }
}