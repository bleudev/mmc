package com.bleudev.mmc

import com.bleudev.mmc.custom.key.AbstractMmcKey
import com.mojang.brigadier.arguments.StringArgumentType
import com.terraformersmc.modmenu.ModMenu
import com.terraformersmc.modmenu.gui.ModsScreen
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import org.slf4j.Logger
import org.slf4j.LoggerFactory

const val MOD_ID = "mmc"
fun getIdentifier(path: String): Identifier = Identifier.fromNamespaceAndPath(MOD_ID, path)

val LOGGER: Logger = LoggerFactory.getLogger("ModMenuCommand")

class Mmc : ClientModInitializer {
    private val allMods: List<String> by lazy { FabricLoader.getInstance().allMods.map { it.metadata.id } }
    private val allModsWithConfig: List<String> by lazy { allMods.filter { ModMenu.hasConfigScreen(it) } }

    override fun onInitializeClient() {
        AbstractMmcKey.initializeKeys()
        dataInit()
        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            dispatcher.register(ClientCommands
                .literal("mods")
                .executes {
                    openModsScreen()
                    1
                }
            )
            dispatcher.register(ClientCommands
                .literal("config")
                .executes { ctx ->
                    val var1 = lastModId
                    if (var1 == null) {
                        ctx.source.sendError(Component.translatable("commands.mmc.config.error.last.null"))
                        return@executes -1
                    }
                    openModConfig(ctx.source.client, var1)
                    1
                }
                .then(ClientCommands
                    .argument("modid", StringArgumentType.word())
                    .suggests { _, builder ->
                        allModsWithConfig.forEach {
                            if (it.startsWith(builder.remainingLowerCase))
                                builder.suggest(it)
                        }
                        builder.buildFuture()
                    }
                    .executes { ctx ->
                        val modid = StringArgumentType.getString(ctx, "modid")
                        if (modid in allModsWithConfig)
                            openModConfig(ctx.source.client, modid)
                        else {
                            val txt = if (modid in allMods)
                                Component.translatable("commands.mmc.config.error.unknown.config")
                            else Component.translatable("commands.mmc.config.error.unknown.mod")
                            ctx.source.sendFeedback(txt.withStyle(ChatFormatting.RED))
                        }
                        1
                    }
                )
            )
        }

        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            AbstractMmcKey.KEYS.forEach { it.tick(mc) }
        }
    }

    companion object {
        fun openModsScreen(minecraft: Minecraft) {
            minecraft.execute {
                minecraft.gui.setScreen(ModsScreen(minecraft.gui.screen()))
            }
        }

        fun openModsScreen() {
            openModsScreen(Minecraft.getInstance())
        }

        fun openModConfig(minecraft: Minecraft, id: String) {
            minecraft.execute {
                minecraft.gui.setScreen(ModMenu.getConfigScreen(id, minecraft.gui.screen() ?: DummyScreen()))
            }
        }
    }
}
