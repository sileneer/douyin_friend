package com.bytedance.douyin_friend.utils

import android.content.Context
import com.bumptech.glide.Glide
import com.bumptech.glide.GlideBuilder
import com.bumptech.glide.Registry
import com.bumptech.glide.annotation.GlideModule
import com.bumptech.glide.load.DecodeFormat
import com.bumptech.glide.load.engine.cache.InternalCacheDiskCacheFactory
import com.bumptech.glide.load.engine.cache.LruResourceCache
import com.bumptech.glide.module.AppGlideModule
import com.bumptech.glide.request.RequestOptions

/**
 * Glide 自定义配置模块
 * 用于优化图片加载性能和内存占用
 */
@GlideModule
class DouyinGlideModule : AppGlideModule() {

    companion object {
        // 内存缓存大小：20MB
        private const val MEMORY_CACHE_SIZE = 20 * 1024 * 1024L

        // 磁盘缓存大小：100MB
        private const val DISK_CACHE_SIZE = 100 * 1024 * 1024L

        // 磁盘缓存文件夹名称
        private const val DISK_CACHE_NAME = "douyin_image_cache"
    }

    override fun applyOptions(context: Context, builder: GlideBuilder) {
        // 设置内存缓存大小
        builder.setMemoryCache(LruResourceCache(MEMORY_CACHE_SIZE))

        // 设置磁盘缓存大小和路径
        builder.setDiskCache(
            InternalCacheDiskCacheFactory(
                context,
                DISK_CACHE_NAME,
                DISK_CACHE_SIZE
            )
        )

        // 设置默认的图片解码格式
        builder.setDefaultRequestOptions(
            RequestOptions()
                .format(DecodeFormat.PREFER_RGB_565)
                .disallowHardwareConfig() // 禁用硬件位图（某些设备兼容性更好）
        )

        builder.setLogLevel(android.util.Log.ERROR)
    }

    override fun registerComponents(context: Context, glide: Glide, registry: Registry) {
        super.registerComponents(context, glide, registry)
    }

    /**
     * 禁用清单解析
     * 提高初始化速度
     */
    override fun isManifestParsingEnabled(): Boolean {
        return false
    }
}
