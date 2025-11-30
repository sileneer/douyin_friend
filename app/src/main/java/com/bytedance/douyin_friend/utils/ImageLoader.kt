package com.bytedance.douyin_friend.utils

import android.content.Context
import android.graphics.drawable.Drawable
import android.widget.ImageView
import androidx.appcompat.content.res.AppCompatResources
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.request.RequestOptions

/**
 * 图片加载工具类
 * 封装 Glide 图片加载库，提供统一的图片加载接口
 */
object ImageLoader {

    /**
     * 加载圆形头像
     * @param context 上下文
     * @param imageView 目标 ImageView
     * @param url 图片 URL
     * @param placeholder 占位图
     * @param error 错误图
     */
    fun loadAvatar(
        context: Context,
        imageView: ImageView,
        url: String?,
        placeholder: Drawable? = null,
        error: Drawable? = null
    ) {
        val requestOptions = RequestOptions()
            .transform(CircleCrop())
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .override(200, 200)
            .placeholder(placeholder ?: getDefaultPlaceholder(context))
            .error(error ?: getDefaultError(context))

        when {
            url.isNullOrEmpty() -> {
                // URL 为空，显示占位图
                imageView.setImageDrawable(placeholder ?: getDefaultPlaceholder(context))
            }
            url.startsWith("http://") || url.startsWith("https://") -> {
                // 网络图片
                Glide.with(context)
                    .load(url)
                    .apply(requestOptions)
                    .into(imageView)
            }
            else -> {
                // 本地 assets 图片
                Glide.with(context)
                    .load("file:///android_asset/$url")
                    .apply(requestOptions)
                    .into(imageView)
            }
        }
    }

    /**
     * 加载普通图片
     * @param context 上下文
     * @param imageView 目标 ImageView
     * @param url 图片 URL
     * @param placeholder 占位图
     * @param error 错误图
     */
    fun loadImage(
        context: Context,
        imageView: ImageView,
        url: String?,
        placeholder: Drawable? = null,
        error: Drawable? = null
    ) {
        Glide.with(context)
            .load(url)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .placeholder(placeholder)
            .error(error)
            .into(imageView)
    }

    /**
     * 暂停图片加载（滑动时调用）
     */
    fun pauseRequests(context: Context) {
        Glide.with(context).pauseRequests()
    }

    /**
     * 恢复图片加载（停止滑动时调用）
     */
    fun resumeRequests(context: Context) {
        Glide.with(context).resumeRequests()
    }

    /**
     * 清除内存缓存
     */
    fun clearMemoryCache(context: Context) {
        Glide.get(context).clearMemory()
    }

    /**
     * 获取默认占位图
     */
    private fun getDefaultPlaceholder(context: Context): Drawable? {
        return AppCompatResources.getDrawable(context, android.R.drawable.ic_menu_gallery)
    }

    /**
     * 获取默认错误图
     */
    private fun getDefaultError(context: Context): Drawable? {
        return AppCompatResources.getDrawable(context, android.R.drawable.ic_menu_report_image)
    }
}
