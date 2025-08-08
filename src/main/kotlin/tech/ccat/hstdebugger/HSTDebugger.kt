package tech.ccat.hstdebugger

import org.bukkit.Bukkit
import tech.ccat.hsubtitle.api.HSubTitleAPI
import tech.ccat.hsubtitle.api.TextProvider
import tech.ccat.hsubtitle.model.Info
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin

class HSTDebugger : JavaPlugin() {
    private lateinit var subTitleApi: HSubTitleAPI
    private val myTextProvider = object : TextProvider {
        override fun provideText(player: Player): Info {
            return if (player.isSprinting) {
                Info("冲刺中!", 750)
            } else {
                Info("", 0) // 低优先级不会显示
            }
        }
    }

    override fun onEnable() {
        // 获取API (需要等待 HSubTitle 启用)
        server.scheduler.runTaskLater(this, Runnable {
            val registration = Bukkit.getServicesManager().getRegistration(HSubTitleAPI::class.java)
            if (registration != null) {
                subTitleApi = registration.provider
                subTitleApi.registerProvider(myTextProvider)
                logger.info("已注册到 HSubTitle v${registration.plugin.description.version}")
            } else {
                logger.warning("HSubTitle API 未找到，动作条功能将不可用")
            }
        }, 20) // 延迟1秒确保HSubTitle已加载
    }

    override fun onDisable() {
        if (::subTitleApi.isInitialized) {
            subTitleApi.unregisterProvider(myTextProvider)
        }
    }
}
