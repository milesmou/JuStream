package dev.margbug.mydouyin.tv.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.ViewModule
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.margbug.mydouyin.tv.core.Mode
import dev.margbug.mydouyin.tv.remote.UiIntent
import dev.margbug.mydouyin.tv.ui.theme.LocalAccent
import dev.margbug.mydouyin.tv.ui.theme.TvColors
import dev.margbug.mydouyin.tv.ui.theme.TvDims

/** The fixed-width navigation rail, with a scrollable list of the current mode's channels. */
@Composable
fun Rail(vm: AppViewModel, requester: FocusRequester) {
    val isTv = LocalIsTv.current
    val focusManager = LocalFocusManager.current
    val interaction = if (isTv) Modifier
        .focusRequester(requester)
        .focusRestorer()
        .onFocusChanged { if (it.hasFocus) vm.intent(UiIntent.FocusedRail) }
        .focusProperties {
            onEnter = {
                if (requestedFocusDirection == FocusDirection.Up || requestedFocusDirection == FocusDirection.Down) cancelFocusChange()
            }
        }
        .focusGroup()
    else Modifier
    val overscanH = if (isTv) TvDims.overscanH else 0.dp
    val overscanV = if (isTv) TvDims.overscanV else 4.dp

    fun leaveRailAfterPointerClick() {
        focusManager.clearFocus()
        vm.intent(UiIntent.FocusedContent)
    }

    fun openPage(page: Page) {
        vm.showPage(page)
        if (!isTv) vm.intent(UiIntent.FocusedContent)
    }

    Column(
        Modifier.fillMaxHeight()
            .width(overscanH + TvDims.railWidth)
            .background(TvColors.ground.copy(alpha = 0.92f))
            .padding(start = overscanH, top = overscanV, bottom = overscanV)
            .then(interaction),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        RailItem(
            "搜索", Icons.Outlined.Search, selected = vm.page == Page.SEARCH,
            afterPointerClick = ::leaveRailAfterPointerClick,
        ) { openPage(Page.SEARCH) }
        RailItem(
            "续看", Icons.Outlined.History, selected = vm.page == Page.HISTORY,
            afterPointerClick = ::leaveRailAfterPointerClick,
        ) { openPage(Page.HISTORY) }
        RailItem(
            "模式", Icons.Outlined.ViewModule,
            description = "${vm.modeInfo().label} · 切换模式",
        ) { vm.intent(UiIntent.OpenModePicker) }

        Box(Modifier.padding(vertical = 4.dp, horizontal = 10.dp).fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(vm.channels.valueOrNull.orEmpty(), key = { it.id }) { tab ->
                RailItem(
                    label = tab.title,
                    icon = if (isTv) channelIcon(vm.mode, tab.id) else null,
                    selected = vm.page == Page.FEED && vm.channelId == tab.id,
                    afterPointerClick = ::leaveRailAfterPointerClick,
                ) {
                    vm.selectChannel(tab)
                    if (!isTv) vm.intent(UiIntent.FocusedContent)
                }
            }
        }
        RailItem(
            "设置", Icons.Outlined.Settings,
            selected = vm.page == Page.SETTINGS || vm.page == Page.COMPANION,
            afterPointerClick = ::leaveRailAfterPointerClick,
        ) { openPage(Page.SETTINGS) }
    }
}

// Menus use stable channel IDs. Provider-defined categories keep the text-only layout.
private fun channelIcon(mode: Mode, channelId: String): ImageVector? = when (channelId) {
    "recommend" -> Icons.Outlined.StarBorder
    "live_action" -> Icons.Outlined.Movie
    "comic" -> Icons.AutoMirrored.Outlined.MenuBook
    "rank" -> Icons.Outlined.Leaderboard
    "track" -> Icons.Outlined.BookmarkBorder
    "home" -> if (mode == Mode.RENREN) Icons.Outlined.StarBorder else Icons.Outlined.Home
    "dynamic" -> Icons.Outlined.DynamicFeed
    "hot" -> Icons.Outlined.LocalFireDepartment
    "pgc" -> Icons.Outlined.Animation
    "live" -> Icons.Outlined.LiveTv
    "mine" -> if (mode == Mode.RENREN) Icons.Outlined.BookmarkBorder else Icons.Outlined.Person
    "filter", "library" -> Icons.Outlined.VideoLibrary
    "discover" -> Icons.Outlined.Explore
    "disk" -> Icons.Outlined.CloudQueue
    "sources" -> Icons.Outlined.Link
    "follow" -> Icons.Outlined.PersonAdd
    "history" -> Icons.Outlined.History
    else -> null
}

@Composable
private fun RailItem(
    label: String,
    icon: ImageVector? = null,
    selected: Boolean = false,
    description: String? = null,
    afterPointerClick: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    val accent = LocalAccent.current
    TvSurface(
        onClick = onClick,
        onPointerClick = afterPointerClick?.let { afterClick ->
            {
                onClick()
                afterClick()
            }
        },
        modifier = Modifier.fillMaxWidth()
            .semantics { if (description != null) contentDescription = description },
        shape = RoundedCornerShape(10.dp),
        container = if (selected) accent.copy(alpha = 0.22f) else Color.Transparent,
        focusedContainer = if (selected) accent.copy(alpha = 0.4f) else TvColors.focusFill,
    ) {
        Column(
            Modifier.fillMaxWidth().heightIn(min = if (icon == null) 44.dp else 54.dp)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (icon != null) {
                Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                    Image(icon, null, colorFilter = ColorFilter.tint(if (selected) accent else TvColors.text), modifier = Modifier.size(22.dp))
                }
            }
            Text(
                label,
                style = if (icon == null) MaterialTheme.typography.titleSmall else MaterialTheme.typography.labelSmall,
                color = TvColors.text,
                textAlign = TextAlign.Center,
                maxLines = if (icon == null) 2 else 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
