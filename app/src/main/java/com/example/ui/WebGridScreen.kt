package com.example.ui

import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.engine.TabRuntimeBridge
import com.example.model.TabSlotState
import com.example.ui.theme.DeepSpaceBg
import com.example.ui.theme.DeepSpaceCard
import com.example.ui.theme.DeepSpaceCardBorder
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRed
import com.example.ui.theme.SolarOrange
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun WebGridScreen(
  tabStates: List<TabSlotState>,
  zoomedTabIndex: Int?,
  isGridVisible: Boolean,
  tabBridge: TabRuntimeBridge,
  onRunTab: (Int) -> Unit,
  onStopTab: (Int) -> Unit,
  onWipeTab: (Int) -> Unit,
  onCloseTab: (Int) -> Unit,
  onToggleZoom: (Int) -> Unit,
  onExitZoom: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(enabled = isGridVisible && zoomedTabIndex != null) { onExitZoom() }

  Box(
    modifier = modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 4.dp)
  ) {
    // Keep the worker host mounted so automation timers continue while the user scrolls.
    AndroidView(
      factory = {
        tabBridge.getWorkerContainer().also { parent ->
          (parent.parent as? ViewGroup)?.removeView(parent)
        }
      },
      modifier = Modifier.size(1.dp).alpha(0.01f),
    )

    // Dynamic browser tabs in a two-column grid. Keep active WebViews composed, including while one is zoomed.
    Column(
      modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(if (zoomedTabIndex == null) 6.dp else 0.dp),
    ) {
      tabStates.chunked(2).forEach { rowSlots ->
        val rowHasZoomedTab = zoomedTabIndex != null && rowSlots.any { it.tabIndex == zoomedTabIndex }
        Row(
          modifier = Modifier.fillMaxWidth().height(
            when {
              zoomedTabIndex == null -> 300.dp
              rowHasZoomedTab -> 600.dp
              else -> 0.dp
            }
          ),
          horizontalArrangement = Arrangement.spacedBy(if (zoomedTabIndex == null) 6.dp else 0.dp),
        ) {
          rowSlots.forEach { slot ->
            val index = slot.tabIndex
            val isSelectedZoom = zoomedTabIndex == index
            val isHidden = zoomedTabIndex != null && !isSelectedZoom
            TabQuadrantCell(
              slot = slot,
              isZoomed = isSelectedZoom,
              isHidden = isHidden,
              tabBridge = tabBridge,
              onRun = { onRunTab(index) },
              onStop = { onStopTab(index) },
              onWipe = { onWipeTab(index) },
              onClose = { onCloseTab(index) },
              onZoom = { onToggleZoom(index) },
              modifier = if (isHidden) Modifier.size(0.dp) else Modifier.weight(1f).fillMaxSize(),
            )
          }
          if (rowSlots.size == 1) Box(Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
private fun TabQuadrantCell(
  slot: TabSlotState,
  isZoomed: Boolean,
  isHidden: Boolean,
  tabBridge: TabRuntimeBridge,
  onRun: () -> Unit,
  onStop: () -> Unit,
  onWipe: () -> Unit,
  onClose: () -> Unit,
  onZoom: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val borderColor =
    when {
      slot.isRunning -> SolarOrange.copy(alpha = 0.85f)
      isZoomed -> NeonPurple
      else -> DeepSpaceCardBorder
    }

  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(10.dp))
        .background(DeepSpaceBg)
        .border(1.dp, borderColor, RoundedCornerShape(10.dp))
        .testTag("tab_cell_t${slot.tabIndex + 1}")
  ) {
    if (!isHidden) {
      // Compact Per-Tab Header Bar: [T1 + Step] [Run/Stop] [Wipe] [Zoom]
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .background(DeepSpaceCard)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          val indicator =
            when {
              slot.lastError != null -> NeonRed
              slot.isRunning -> SolarOrange
              slot.isWorkerReady -> NeonGreen
              else -> TextMuted
            }
          Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(indicator))
          Text(
            text = slot.label,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = slot.currentStep,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = if (slot.isRunning) SolarOrange else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          MiniTabActionChip(
            label =
              if (slot.isRunning) stringResource(R.string.action_stop)
              else stringResource(R.string.action_run),
            accent = if (slot.isRunning) NeonRed else NeonGreen,
            onClick = if (slot.isRunning) onStop else onRun,
            modifier = Modifier.testTag("tab_run_t${slot.tabIndex + 1}"),
          )
          MiniTabActionChip(
            label = "−",
            accent = NeonRed,
            onClick = onClose,
            modifier = Modifier.testTag("tab_close_t${slot.tabIndex + 1}"),
          )
          MiniTabActionChip(
            label = "CLR",
            accent = SolarOrange,
            onClick = onWipe,
            modifier = Modifier.testTag("tab_wipe_t${slot.tabIndex + 1}"),
          )
          MiniTabActionChip(
            label =
              if (isZoomed) stringResource(R.string.action_unzoom)
              else stringResource(R.string.action_zoom),
            accent = if (isZoomed) ElectricBlue else NeonPurple,
            onClick = onZoom,
            modifier = Modifier.testTag("tab_zoom_t${slot.tabIndex + 1}"),
          )
        }
      }

      if (slot.isLoading) {
        LinearProgressIndicator(
          progress = { (slot.pageProgress / 100f).coerceIn(0.05f, 1f) },
          color = NeonPurple,
          trackColor = DeepSpaceBg,
          modifier = Modifier.fillMaxWidth().height(2.dp),
        )
      }
    }

    // Mounted WebView Container
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .weight(1f)
          .background(DeepSpaceBg)
    ) {
      AndroidView(
        factory = {
          tabBridge.getPageContainer(slot.tabIndex).also { container ->
            (container.parent as? ViewGroup)?.removeView(container)
          }
        },
        modifier = Modifier.fillMaxSize(),
      )

      if (!isHidden && (slot.currentUrl.isBlank() || slot.currentUrl == "about:blank")) {
        Box(
          modifier = Modifier.fillMaxSize().background(DeepSpaceBg.copy(alpha = 0.45f)),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = slot.label,
              style = MaterialTheme.typography.titleMedium.copy(
                brush = Brush.horizontalGradient(listOf(NeonPurple, SolarOrange))
              ),
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = if (slot.isWorkerReady) "Ready to automate" else "Warming engine...",
              style = MaterialTheme.typography.labelSmall,
              color = TextMuted,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MiniTabActionChip(
  label: String,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(6.dp))
        .background(accent.copy(alpha = 0.16f))
        .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 6.dp, vertical = 4.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
      color = accent,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
    )
  }
}
