package com.example.vknewsclient.presentation.news

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.vknewsclient.R
import com.example.vknewsclient.domain.entity.FeedPost
import com.example.vknewsclient.domain.entity.StatisticsType
import com.example.vknewsclient.presentation.common.IconWithText
import com.example.vknewsclient.util.formatStatisticsCount

@Composable
fun PostCard(
    modifier: Modifier = Modifier,
    feedPost: FeedPost,
    onCommentsClickListener: () -> Unit,
    onLikeClickListener: () -> Unit
) {
    Card(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            PostHeader(feedPost = feedPost)
            Spacer(modifier = Modifier.height(8.dp))
            PostBody(
                contentText = feedPost.contentText,
                contentImageUrl = feedPost.contentImageUrl
            )
            Spacer(modifier = Modifier.height(8.dp))
            Statistics(
                statistics = feedPost.statistics,
                onCommentsClickListener = onCommentsClickListener,
                onLikeClickListener = onLikeClickListener,
                isFavourite = feedPost.isLiked
            )
        }
    }
}

@Composable
private fun PostHeader(
    feedPost: FeedPost
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = feedPost.groupImageUrl,
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape),
            contentDescription = null
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(
            modifier = Modifier
                .weight(1f)
        ) {
            Text(text = feedPost.groupName)
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = feedPost.publishDate)
        }
        Icon(
            imageVector = Icons.Rounded.MoreVert,
            contentDescription = null
        )
    }
}

@Composable
private fun PostBody(
    contentText: String,
    contentImageUrl: String?
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = contentText
        )
        Spacer(modifier = Modifier.height(8.dp))
        AsyncImage(
            model = contentImageUrl,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            contentDescription = null,
            contentScale = ContentScale.FillWidth
        )
    }
}

@Composable
private fun Statistics(
    statistics: Map<StatisticsType, Int>,
    onCommentsClickListener: () -> Unit,
    onLikeClickListener: () -> Unit,
    isFavourite: Boolean
) {
    Row {
        Row(
            modifier = Modifier.weight(1f)
        ) {
            val viewsCount = statistics.getOrDefault(StatisticsType.VIEWS, 0)
            IconWithText(
                iconResId = R.drawable.ic_views_count,
                text = formatStatisticsCount(viewsCount)
            )
        }
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val sharesCount = statistics.getOrDefault(StatisticsType.SHARES, 0)
            IconWithText(
                iconResId = R.drawable.ic_share,
                text = formatStatisticsCount(sharesCount)
            )
            val commentsCount = statistics.getOrDefault(StatisticsType.COMMENTS, 0)
            IconWithText(
                iconResId = R.drawable.ic_comment,
                text = formatStatisticsCount(commentsCount),
                onItemClickListener = {
                    onCommentsClickListener()
                }
            )
            val likesCount = statistics.getOrDefault(StatisticsType.LIKES, 0)
            IconWithText(
                iconResId = if (isFavourite) R.drawable.ic_like_set else R.drawable.ic_like,
                text = formatStatisticsCount(likesCount),
                onItemClickListener = {
                    onLikeClickListener()
                }
            )
        }
    }
}