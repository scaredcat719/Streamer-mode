package dev.miami.streamer.mixin.client;

import com.mojang.datafixers.util.Pair;
import dev.miami.streamer.StreamerConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debug.DebugColumn;
import net.minecraft.client.gui.components.debug.DebugGroupContents;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Environment(EnvType.CLIENT)
@Mixin(DebugGroupContents.class)
public abstract class DebugGroupContentsMixin {
    @Shadow public abstract List<String> lines();
    @Shadow public abstract List<Pair<String, Component>> facts();

    @Inject(method = "extract", at = @At("HEAD"))
    private void filterDebugText(GuiGraphicsExtractor graphics, int y, Font font, DebugColumn.Side side, int scaledScreenWidth, CallbackInfoReturnable<Rect2i> cir) {
        if (StreamerConfig.getInstance().isEnabled() && StreamerConfig.getInstance().isHideCoords()) {
            this.lines().removeIf(DebugGroupContentsMixin::isSensitiveLine);
            this.facts().removeIf(fact -> isSensitiveFact(fact.getFirst()));
        }
    }

    @Unique
    private static boolean isSensitiveLine(String line) {
        return line.startsWith("XYZ:")
                || line.startsWith("Block:")
                || line.startsWith("Chunk:")
                || line.startsWith("Facing:")
                || line.startsWith("Looking At:")
                || line.startsWith("Chunks")
                || line.contains("Targeted Block")
                || line.contains("Targeted Fluid")
                || line.contains("Hit result");
    }

    @Unique
    private static boolean isSensitiveFact(String name) {
        return name.equals("XYZ")
                || name.equals("Block")
                || name.equals("Chunk")
                || name.equals("Facing")
                || name.equals("Section-Relative")
                || name.startsWith("Looking At:")
                || name.startsWith("Chunks")
                || name.contains("Targeted Block")
                || name.contains("Targeted Fluid")
                || name.contains("Hit result");
    }
}
