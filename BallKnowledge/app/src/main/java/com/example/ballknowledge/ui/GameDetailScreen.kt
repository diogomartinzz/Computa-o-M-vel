package com.example.ballknowledge.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.ballknowledge.model.Game
import com.example.ballknowledge.model.GameLeaders
import com.example.ballknowledge.model.PlayerLeader
import com.example.ballknowledge.model.Starter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailScreen(
    initialGame: Game,
    onBack: () -> Unit,
    onViewRosters: (Game) -> Unit = {},
    gameViewModel: GameViewModel = viewModel()
) {
    val games by gameViewModel.games.collectAsState()
    val game = games.find { it.id == initialGame.id } ?: initialGame

    val awayColor = parseColor(game.awayTeam.color)
    val homeColor = parseColor(game.homeTeam.color)
    val gradientBrush = Brush.horizontalGradient(colors = listOf(awayColor, homeColor))

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "${game.awayTeam.alias} @ ${game.homeTeam.alias}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1D428A))
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF3F4F6)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Scoreboard Header ──────────────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(gradientBrush)
                        .padding(20.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "${game.date} • ${game.time}",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Away
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AsyncImage(model = game.awayTeam.logoUrl, contentDescription = game.awayTeam.name,
                                    modifier = Modifier.size(56.dp).clip(CircleShape))
                                Spacer(Modifier.height(8.dp))
                                Text(game.awayTeam.alias, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 20.sp)
                                Text(game.awayTeam.name, color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(8.dp))
                                Text(game.awayScore.toString(), fontWeight = FontWeight.ExtraBold, fontSize = 42.sp, color = Color.White)
                            }
                            // Status
                            Surface(shape = RoundedCornerShape(8.dp), color = Color.Black.copy(alpha = 0.35f)) {
                                Text(
                                    text = game.status,
                                    color = if (game.isLive) Color(0xFFFF5252) else Color.White,
                                    fontWeight = FontWeight.Bold, fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                            // Home
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AsyncImage(model = game.homeTeam.logoUrl, contentDescription = game.homeTeam.name,
                                    modifier = Modifier.size(56.dp).clip(CircleShape))
                                Spacer(Modifier.height(8.dp))
                                Text(game.homeTeam.alias, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 20.sp)
                                Text(game.homeTeam.name, color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(8.dp))
                                Text(game.homeScore.toString(), fontWeight = FontWeight.ExtraBold, fontSize = 42.sp, color = Color.White)
                            }
                        }
                    }
                }
            }

            // ── Away Leaders ──────────────────────────────────────────────
            game.awayLeaders?.let { leaders ->
                if (leaders.points != null || leaders.rebounds != null || leaders.assists != null) {
                    item {
                        TeamLeadersCard(teamName = game.awayTeam.name, teamColor = awayColor, leaders = leaders)
                    }
                }
            }

            // ── Home Leaders ──────────────────────────────────────────────
            game.homeLeaders?.let { leaders ->
                if (leaders.points != null || leaders.rebounds != null || leaders.assists != null) {
                    item {
                        TeamLeadersCard(teamName = game.homeTeam.name, teamColor = homeColor, leaders = leaders)
                    }
                }
            }

            // ── View Roster Button ────────────────────────────────────
            item {
                Button(
                    onClick = { onViewRosters(game) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D428A))
                ) {
                    Text(
                        text = "🏀  View Team Rosters",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun StartersLineupCard(teamName: String, teamColor: Color, starters: List<Starter>) {
    // Determine a contrasting color for jersey number text
    val luminance = (0.299f * teamColor.red + 0.587f * teamColor.green + 0.114f * teamColor.blue)
    val contrastColor = if (luminance > 0.5f) Color(0xFF1A1A2E) else Color.White

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
    ) {
        // Team name header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(teamColor)
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "STARTING LINEUP  •  ${teamName.uppercase()}",
                color = contrastColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                letterSpacing = 1.sp
            )
        }

        // 5 player panels side by side
        Row(modifier = Modifier.fillMaxWidth().height(220.dp)) {
            starters.take(5).forEachIndexed { index, player ->
                val isLast = index == starters.take(5).lastIndex
                PlayerBroadcastPanel(
                    player = player,
                    teamColor = teamColor,
                    contrastColor = contrastColor,
                    modifier = Modifier.weight(1f),
                    showDivider = !isLast
                )
            }
        }
    }

    // Intentionally NOT including bench — user just wants starters
}

@Composable
fun PlayerBroadcastPanel(
    player: Starter,
    teamColor: Color,
    contrastColor: Color,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .background(teamColor)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Headshot – fills the upper portion
            AsyncImage(
                model = player.headshotUrl,
                contentDescription = player.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.4f)
                    .background(teamColor),
                contentScale = ContentScale.Crop
            )

            // Jersey number – big, bold
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.8f)
                    .background(teamColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = player.jersey,
                    color = contrastColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp
                )
            }

            // Name + Position footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.75f))
                    .padding(vertical = 4.dp, horizontal = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = player.position,
                    color = teamColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 8.sp,
                    modifier = Modifier.padding(end = 3.dp)
                )
                Text(
                    text = player.name.split(" ").takeLast(2).joinToString(" ").uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 7.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Right divider between players
        if (showDivider) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(Color.White.copy(alpha = 0.3f))
            )
        }
    }
}

@Composable
fun TeamRosterUI(teamName: String, teamColor: Color, starters: List<Starter>, bench: List<Starter>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(teamColor.copy(alpha=0.8f), teamColor.copy(alpha=1f))))
                .padding(vertical = 12.dp)
        ) {
            // Team Name Header
            Text(
                text = teamName.uppercase(),
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            )

            // Starters Section
            SectionHeader(title = "STARTING LINEUP")
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                starters.forEach { player ->
                    RosterPlayerIcon(player = player, isStarter = true)
                }
            }

            Spacer(Modifier.height(8.dp))

            // Bench Section
            if (bench.isNotEmpty()) {
                SectionHeader(title = "BENCH")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .horizontalScroll(androidx.compose.foundation.rememberScrollState())
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    bench.forEach { player ->
                        RosterPlayerIcon(player = player, isStarter = false)
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Box(
        modifier = Modifier.fillMaxWidth()
            .background(Color.White.copy(alpha = 0.2f))
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun RosterPlayerIcon(player: Starter, isStarter: Boolean) {
    val imageSize = if (isStarter) 70.dp else 55.dp
    val fontSize = if (isStarter) 11.sp else 9.sp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(if (isStarter) 72.dp else 60.dp)
    ) {
        Box {
            // Headshot
            AsyncImage(
                model = player.headshotUrl,
                contentDescription = player.name,
                modifier = Modifier.size(imageSize)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.9f)),
                contentScale = ContentScale.Crop
            )
            // Jersey Number Badge
            if (player.jersey.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(topStart = 6.dp, bottomEnd = 6.dp),
                    color = Color.Black.copy(alpha = 0.7f),
                    modifier = Modifier.align(Alignment.BottomEnd)
                ) {
                    Text(
                        text = player.jersey,
                        color = Color.White,
                        fontSize = fontSize,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        // Name
        Text(
            text = player.name.split(" ").last(), // Last name
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = fontSize,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

// ... the rest of the existing Card functions ...
@Composable
fun TeamLeadersCard(teamName: String, teamColor: Color, leaders: GameLeaders) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(teamColor.copy(alpha = 0.85f))
                    .padding(vertical = 8.dp, horizontal = 12.dp)
            ) {
                Text(teamName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            Spacer(Modifier.height(12.dp))
            listOfNotNull(
                leaders.points?.let { "POINTS" to it },
                leaders.rebounds?.let { "REBOUNDS" to it },
                leaders.assists?.let { "ASSISTS" to it }
            ).forEachIndexed { index, (label, player) ->
                if (index > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFEEEEEE))
                PlayerLeaderRow(label = label, player = player, accentColor = teamColor)
            }
        }
    }
}

@Composable
fun PlayerLeaderRow(label: String, player: PlayerLeader, accentColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = RoundedCornerShape(6.dp), color = accentColor.copy(alpha = 0.15f)) {
            Text(label, color = accentColor, fontWeight = FontWeight.Bold, fontSize = 10.sp,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
        }
        Spacer(Modifier.width(10.dp))
        AsyncImage(model = player.headshotUrl, contentDescription = player.name,
            modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFFE0E0E0)))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(player.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color(0xFF212121))
        }
        Surface(shape = RoundedCornerShape(8.dp), color = accentColor) {
            Text(player.statLine, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
        }
    }
}
