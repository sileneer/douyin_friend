package com.bytedance.douyin_friend.data.model

/**
 * 分页响应数据模型
 * @param data 当前页的数据列表
 * @param currentPage 当前页码（从1开始）
 * @param pageSize 每页大小
 * @param totalCount 总数据量
 * @param hasMore 是否还有更多数据
 */
data class PagedResponse<T>(
    val data: List<T>,
    val currentPage: Int,
    val pageSize: Int,
    val totalCount: Int,
    val hasMore: Boolean
) {
    companion object {
        /**
         * 创建分页响应
         */
        fun <T> create(
            allData: List<T>,
            page: Int,
            pageSize: Int
        ): PagedResponse<T> {
            val totalCount = allData.size
            val startIndex = (page - 1) * pageSize
            val endIndex = minOf(startIndex + pageSize, totalCount)

            val data = if (startIndex < totalCount) {
                allData.subList(startIndex, endIndex)
            } else {
                emptyList()
            }

            val hasMore = endIndex < totalCount

            return PagedResponse(
                data = data,
                currentPage = page,
                pageSize = pageSize,
                totalCount = totalCount,
                hasMore = hasMore
            )
        }
    }
}
