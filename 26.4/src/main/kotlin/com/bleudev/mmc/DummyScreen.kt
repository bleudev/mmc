package com.bleudev.mmc

import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

// Class to tweak Mod Menu's restriction to have only not null parent screens.
class DummyScreen : Screen(Component.empty()) {
    override fun added() {
        this.minecraft.execute { this.minecraft.gui.setScreen(null) }
    }
}