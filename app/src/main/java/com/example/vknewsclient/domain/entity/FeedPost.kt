package com.example.vknewsclient.domain.entity

data class FeedPost(
    val id: Long,
    val groupId: Long,
    val groupName: String,
    val publishDate: String,
    val groupImageUrl: String,
    val contentText: String,
    val contentImageUrl: String?,
    val statistics: Map<StatisticsType, Int>,
    val isLiked: Boolean
)