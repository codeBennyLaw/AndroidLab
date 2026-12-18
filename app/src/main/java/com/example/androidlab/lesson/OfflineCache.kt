package com.example.androidlab.lesson

data class OfflineCache(val body: String? = null, val message: String = "尚未加载") {
    fun receive(status: Int, incoming: String = "本地响应：课程目录 v1"): OfflineCache = when (status) {
        200 -> OfflineCache(incoming, "200：已更新实验缓存")
        304 -> copy(message = if (body == null) "304 但没有可复用缓存，需要完整请求" else "304：复用已有缓存")
        401 -> copy(message = "401：需要处理登录状态；${availability()}")
        500 -> copy(message = "500：服务暂时失败；${availability()}")
        0 -> copy(message = "断网；${availability()}")
        else -> error("Unsupported training status")
    }
    private fun availability() = if (body == null) "暂无内容，可重试" else "显示缓存，内容可能过期"
}
