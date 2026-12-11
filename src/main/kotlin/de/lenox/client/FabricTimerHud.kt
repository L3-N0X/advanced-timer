//? if fabric {
package de.lenox.client

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.minecraft.resources.Identifier

// Lives in src/main (not src/fabric) because Stonecutter only preprocesses src/main.
object FabricTimerHud {
    fun register() {
        val id = Identifier.fromNamespaceAndPath("advanced_timer", "timer_hud")
        // 26.4 dropped the DeltaTracker parameter from HudElement
        //? if >=26.4 {
        HudElementRegistry.addLast(id) { graphics -> TimerHudRenderer.render(graphics) }
        //?} else {
        /*HudElementRegistry.addLast(id) { graphics, _ -> TimerHudRenderer.render(graphics) }
        *///?}
    }
}
//?}
