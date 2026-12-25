package com.chooloo.www.koler.ui.call

import com.chooloo.www.chooloolib.ui.neo.Design
import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.PeopleAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.chooloo.www.chooloolib.ui.neo.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.chooloo.www.chooloolib.R
import com.chooloo.www.chooloolib.domain.enum.AnswerStyle
import com.chooloo.www.chooloolib.domain.enum.CallBackground
import com.chooloo.www.chooloolib.ui.components.Avatar
import com.chooloo.www.chooloolib.ui.theme.Sizes
import com.chooloo.www.chooloolib.ui.theme.Spacing
import com.chooloo.www.koler.domain.enum.CallsState

@Composable
fun CallContent(
    callerName: String,
    avatarName: String?,
    status: String?,
    note: String?,
    callerPhotoUri: String?,
    callsState: CallsState,
    actions: List<CallAction>,
    background: CallBackground,
    answerStyle: AnswerStyle,
    canReply: Boolean,
    onActionClick: (CallActionType) -> Unit,
    onAccept: () -> Unit,
    onHangup: () -> Unit,
    onReply: () -> Unit,
    onManage: () -> Unit,
) {
    val photo = callerPhotoUri.takeIf { background == CallBackground.PHOTO }
    Backdrop(background, photo)
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 12.dp),
    ) {
        val header = @Composable {
            CallerHeader(callerName, avatarName, status, note, callerPhotoUri, photo == null)
        }
        val buttons = @Composable {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (callsState.showsActions) {
                    CallActions(actions = actions, onActionClick = onActionClick)
                }
                if (callsState == CallsState.INCOMING && canReply) {
                    TextButton(onClick = onReply) {
                        Icon(Icons.AutoMirrored.Rounded.Message, contentDescription = null)
                        Text(
                            text = stringResource(R.string.call_reply),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(start = Spacing.Small),
                        )
                    }
                }
                when {
                    callsState.isEnded -> Unit

                    callsState == CallsState.INCOMING && answerStyle == AnswerStyle.SLIDE ->
                        SlideToAnswer(onAccept = onAccept, onDecline = onHangup)

                    else -> CallControls(callsState, onAccept, onHangup, onManage)
                }
            }
        }
        val height = maxHeight
        if (maxWidth > height) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxSize()) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f)) {
                    header()
                }
                ScrollingColumn(minHeight = height, modifier = Modifier.weight(1f)) { buttons() }
            }
        } else {
            ScrollingColumn(minHeight = height, modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.padding(top = Spacing.ExtraLarge)) { header() }
                buttons()
            }
        }
    }
}

@Composable
private fun Backdrop(background: CallBackground, photoUri: String?) {
    val colors = MaterialTheme.colorScheme
    if (background == CallBackground.PLAIN) return
    if (photoUri != null) {
        AsyncImage(
            model = photoUri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Dims the photo enough for the text over it to stay readable.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            colors.surface.copy(alpha = 0.65f),
                            colors.surface.copy(alpha = 0.45f),
                            colors.surface.copy(alpha = 0.92f),
                        ),
                    ),
                ),
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (Design.material) {
                        Modifier.background(
                            Brush.verticalGradient(
                                0f to colors.primaryContainer,
                                0.55f to colors.surface,
                                1f to colors.surface,
                            ),
                        )
                    } else {
                        Modifier.background(colors.surfaceContainerHigh)
                    },
                ),
        )
    }
}

@Composable
private fun ScrollingColumn(minHeight: Dp, modifier: Modifier, content: @Composable () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .heightIn(min = minHeight)
            .padding(vertical = Spacing.Medium),
    ) {
        content()
    }
}

@Composable
private fun CallerHeader(
    name: String,
    avatarName: String?,
    status: String?,
    note: String?,
    photoUri: String?,
    showsAvatar: Boolean,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showsAvatar) {
            Avatar(name = avatarName, photoUri = photoUri, size = Sizes.AvatarCall)
        }
        Text(
            text = name,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = if (Design.material) FontWeight.Medium else FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        status?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        note?.let {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            ) {
                Text(
                    text = it,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun CallControls(
    callsState: CallsState,
    onAccept: () -> Unit,
    onHangup: () -> Unit,
    onManage: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (callsState == CallsState.ACTIVE_MULTI) {
            WideButton(
                icon = Icons.Rounded.PeopleAlt,
                label = stringResource(R.string.cd_manage_call),
                container = colors.surfaceContainerHighest,
                content = colors.onSurface,
                onClick = onManage,
                modifier = Modifier.weight(1f),
            )
        }
        WideButton(
            icon = Icons.Rounded.CallEnd,
            label = stringResource(R.string.cd_hangup_call),
            container = colors.error,
            content = colors.onError,
            onClick = onHangup,
            modifier = Modifier.weight(2f),
        )
        if (callsState == CallsState.INCOMING) {
            WideButton(
                icon = Icons.Rounded.Call,
                label = stringResource(R.string.cd_accept_call),
                container = colors.primary,
                content = colors.onPrimary,
                onClick = onAccept,
                modifier = Modifier.weight(2f),
            )
        }
    }
}

@Composable
private fun WideButton(
    icon: ImageVector,
    label: String,
    container: Color,
    content: Color,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.extraLarge,
        color = container,
        contentColor = content,
        modifier = modifier.heightIn(min = 84.dp),
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = label) }
    }
}

fun callStatus(elapsedSeconds: Long?, stateLabel: String?): String? =
    elapsedSeconds?.let(DateUtils::formatElapsedTime) ?: stateLabel
