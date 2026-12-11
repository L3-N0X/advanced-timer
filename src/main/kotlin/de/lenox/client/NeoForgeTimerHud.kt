package de.lenox.client

// Lives in src/main (not src/neoforge) because Stonecutter only preprocesses src/main.
// 26.4 renamed the GUI layer API to HUD layers and dropped the DeltaTracker parameter.
//? if neoforge && >=26.4 {
/*import net.minecraft.resources.Identifier
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent
import net.neoforged.neoforge.client.gui.VanillaHudLayers

@EventBusSubscriber(modid = "advanced_timer", value = [Dist.CLIENT])
object NeoForgeTimerHud {
    @SubscribeEvent
    fun onRegisterHudLayers(event: RegisterHudLayersEvent) {
        event.registerAbove(VanillaHudLayers.OVERLAY_MESSAGE, Identifier.fromNamespaceAndPath("advanced_timer", "timer_hud")) { graphics ->
            TimerHudRenderer.render(graphics)
        }
    }
}
*///?}
//? if neoforge && <26.4 {
/*import net.minecraft.resources.Identifier
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent
import net.neoforged.neoforge.client.gui.VanillaGuiLayers

@EventBusSubscriber(modid = "advanced_timer", value = [Dist.CLIENT])
object NeoForgeTimerHud {
    @SubscribeEvent
    fun onRegisterGuiLayers(event: RegisterGuiLayersEvent) {
        event.registerAbove(VanillaGuiLayers.OVERLAY_MESSAGE, Identifier.fromNamespaceAndPath("advanced_timer", "timer_hud")) { graphics, _ ->
            TimerHudRenderer.render(graphics)
        }
    }
}
*///?}
