package com.yten0chek.lectionsappzmsh.feature.schedule.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yten0chek.lectionsappzmsh.feature.schedule.domain.model.Event
import com.yten0chek.lectionsappzmsh.feature.schedule.domain.model.ScheduleDay
import com.yten0chek.lectionsappzmsh.feature.schedule.domain.model.Speaker
import androidx.compose.ui.res.stringResource
import com.yten0chek.lectionsappzmsh.R
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

private val CardGrey = Color(0xFFCBC5C5)
private val TodayRed = Color(0xFFFF1023)
private val Weekdays = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

@Composable
fun ScheduleScreenRoute(viewModel: ScheduleViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ScheduleScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
fun ScheduleScreen(
    state: ScheduleUiState,
    onAction: (ScheduleUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val dates = remember(state.daysSchedule) { state.daysSchedule.map { it.date } }
    val selected = dates.indexOf(state.selectedDate).coerceAtLeast(0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .safeDrawingPadding()
    ) {
        if (dates.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = when {
                        state.isLoading -> stringResource(R.string.schedule_loading)
                        state.error != null -> stringResource(R.string.schedule_loading_error)
                        else -> stringResource(R.string.schedule_empty)
                    },
                    color = Color.Black,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            ScheduleCalendar(dates, selected, state.currentDate, onAction)

            PullToRefreshBox(
                isRefreshing = state.isLoading,
                onRefresh = {
                    onAction(ScheduleUiAction.UiRefreshAction)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (dates.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.schedule_update_error),
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                            color = Color(0xFF9C1521),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                } else {
                    SchedulePages(
                        state = state,
                        dates = dates,
                        selected = selected,
                        onAction = onAction,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleHeader(
    isLoading: Boolean,
    onAction: (ScheduleUiAction) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(modifier = Modifier.weight(1f))
        IconButton(
            enabled = !isLoading,
            onClick = { onAction(ScheduleUiAction.UiRefreshAction) },
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    Modifier.size(22.dp),
                    color = Color.Black,
                    strokeWidth = 2.dp
                )
            } else {
                RefreshIcon()
            }
        }
    }
}

@Composable
private fun RefreshIcon() {
    Canvas(Modifier.size(24.dp)) {
        val u = size.width / 24f
        drawArc(
            color = Color.Black,
            startAngle = 32f,
            sweepAngle = 283f,
            useCenter = false,
            topLeft = Offset(4 * u, 4 * u),
            size = Size(16 * u, 16 * u),
            style = Stroke(2.3f * u, cap = StrokeCap.Round)
        )
        drawPath(Path().apply {
            moveTo(19 * u, 1.5f * u)
            lineTo(19 * u, 8 * u)
            lineTo(12.5f * u, 8 * u)
            close()
        }, Color.Black)
    }
}

@Composable
private fun ScheduleCalendar(
    dates: List<LocalDate>,
    selected: Int,
    today: LocalDate,
    onAction: (ScheduleUiAction) -> Unit
) {
    val listState = rememberLazyListState()
    val slot = 60.dp
    val sidePadding = 10.dp
    val slotPx = with(LocalDensity.current) { slot.roundToPx() }
    val paddingPx = with(LocalDensity.current) { sidePadding.roundToPx() }

    LaunchedEffect(selected, dates, slotPx) {
        val width = snapshotFlow { listState.layoutInfo.viewportSize.width }
            .first { it > 0 }
        val centerOffset = (width - slotPx) / 2 - paddingPx
        listState.animateScrollToItem(selected, -centerOffset)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .height(76.dp),
        contentAlignment = Alignment.Center
    ) {
        // Полоса и ряд — соседи. Края выбранного круга остаются видимыми.
        Box(
            Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(Color.Black, CircleShape)
        )
        LazyRow(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(25.dp)),
            contentPadding = PaddingValues(horizontal = sidePadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(dates, key = { it.toString() }) { date ->
                CalendarDay(
                    date = date,
                    isToday = date == today,
                    isSelected = date == dates[selected],
                    onAction = onAction,
                    modifier = Modifier
                        .width(slot)
                        .height(64.dp)
                )
            }
        }
    }
}

@Composable
private fun CalendarDay(
    date: LocalDate,
    isToday: Boolean,
    isSelected: Boolean,
    onAction: (ScheduleUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val largeFont = LocalDensity.current.fontScale > 1.3f
    val diameter by animateDpAsState(
        targetValue = if (isSelected) 58.dp else 44.dp,
        label = "Размер даты"
    )
    val fill = when {
        isSelected -> Color.White
        isToday -> TodayRed
        else -> CardGrey
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .selectable(
                selected = isSelected,
                role = Role.Tab,
                onClick = { onAction(ScheduleUiAction.UiSelectDayAction(date)) }
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .size(diameter)
                .shadow(if (isSelected) 2.dp else 0.dp, CircleShape)
                .background(fill, CircleShape)
                .then(
                    if (isSelected && isToday) Modifier.border(3.dp, TodayRed, CircleShape)
                    else Modifier
                ),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!largeFont) {
                Text(
                    text = stringArrayResource(R.array.schedule_weekdays)[date.dayOfWeek.ordinal],
                    color = Color.Black, fontSize = 10.sp, lineHeight = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = stringResource(R.string.schedule_day_number, date.dayOfMonth),
                color = Color.Black, fontSize = 18.sp, lineHeight = 20.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun SchedulePages(
    state: ScheduleUiState,
    dates: List<LocalDate>,
    selected: Int,
    onAction: (ScheduleUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val pager = rememberPagerState(initialPage = selected) { dates.size }
    val currentOnAction by rememberUpdatedState(onAction)

    LaunchedEffect(pager, dates, selected) {
        // Нажатие в календаре меняет selected. Не отправляем промежуточные страницы обратно.
        if (pager.currentPage != selected) pager.animateScrollToPage(selected)
        snapshotFlow { pager.settledPage }.collect { page ->
            if (page != selected && page in dates.indices) {
                currentOnAction(ScheduleUiAction.UiSelectDayAction(dates[page]))
            }
        }
    }

    HorizontalPager(
        state = pager,
        modifier = modifier.fillMaxWidth(),
        key = { dates[it].toString() },
        verticalAlignment = Alignment.Top
    ) { index ->
        ScheduleDayList(state.daysSchedule[index], state.ongoingEventId, onAction)
    }
}

@Composable
private fun ScheduleDayList(
    day: ScheduleDay,
    ongoingEventId: String?,
    onAction: (ScheduleUiAction) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 24.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (day.events.isEmpty()) {
            item { Text(stringResource(R.string.schedule_day_empty), color = Color.Black) }
        }
        items(day.events, key = { it.id }) { event ->
            EventCard(event, event.id == ongoingEventId, onAction)
        }
    }
}

@Composable
private fun EventCard(
    event: Event,
    isOngoing: Boolean,
    onAction: (ScheduleUiAction) -> Unit
) {
    Surface(
        onClick = { onAction(ScheduleUiAction.UiSelectEventAction(event.id)) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = if (isOngoing) Color.Black else CardGrey,
        contentColor = if (isOngoing) Color.White else Color.Black
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 13.dp)) {
            EventHeader(event)
            EventDetails(event)
        }
    }
}

@Composable
private fun EventHeader(event: Event) {
    val start = event.startTime.shortTime()

    val time = event.endTime?.let {
        stringResource(
            R.string.schedule_event_time_range,
            start,
            it.shortTime()
        )
    } ?: start
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = event.title,
            modifier = Modifier.weight(1f),
            fontSize = 23.sp,
            lineHeight = 27.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = time,
            modifier = Modifier.padding(top = 3.dp),
            fontSize = 14.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

private fun LocalTime.shortTime() =
    hour.toString().padStart(2, '0') + ":" + minute.toString().padStart(2, '0')

@Composable
private fun EventDetails(event: Event) {
    val hasDetails = !event.description.isNullOrBlank() ||
            !event.speaker?.credentials.isNullOrBlank()
    var expanded by rememberSaveable(event.id) { mutableStateOf(false) }

    if (!hasDetails) {
        event.speaker?.let { EventSpeaker(it, expanded = false) }
        return
    }

    val angle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = 380f),
        label = "Поворот стрелки"
    )
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(
                role = Role.Button,
                onClick = { expanded = !expanded }
            )
            .padding(end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            stringResource(R.string.schedule_event_description),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp
        )
        DescriptionArrow(angle)
    }
    EventDescription(event.description, expanded)
    event.speaker?.let { EventSpeaker(it, expanded) }
}

@Composable
private fun DescriptionArrow(angle: Float) {
    val color = LocalContentColor.current
    Canvas(
        Modifier
            .size(14.dp)
            .rotate(angle)
    ) {
        drawPath(Path().apply {
            moveTo(0f, size.height * 0.2f)
            lineTo(size.width, size.height * 0.2f)
            lineTo(center.x, size.height * 0.9f)
            close()
        }, color)
    }
}

@Composable
private fun EventDescription(description: String?, expanded: Boolean) {
    if (description.isNullOrBlank()) return
    AnimatedVisibility(
        visible = expanded,
        enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
        exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut()
    ) {
        Text(
            text = description,
            modifier = Modifier.padding(bottom = 8.dp),
            fontSize = 16.sp,
            lineHeight = 22.sp
        )
    }
}

@Composable
private fun EventSpeaker(speaker: Speaker, expanded: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = speaker.name,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.End,
            fontSize = 17.sp,
            lineHeight = 21.sp
        )
        val credentials = speaker.credentials
        if (!credentials.isNullOrBlank()) {
            AnimatedVisibility(visible = expanded) {
                Text(
                    text = credentials,
                    modifier = Modifier.padding(top = 6.dp),
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End,
                    fontSize = 14.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
