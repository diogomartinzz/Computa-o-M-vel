package com.example.ballknowledge.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ballknowledge.model.Starter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RosterScreen(
    initialGame: Game,
    onBack: () -> Unit,
    gameViewModel: GameViewModel = viewModel()
) {
    // Observe the games flow for live updates when starters load
    val games by gameViewModel.games.collectAsState()
    val game = games.find { it.id == initialGame.id } ?: initialGame

    val awayColor = parseColor(game.awayTeam.color)
    val homeColor = parseColor(game.homeTeam.color)

    // Trigger starters fetch when this screen opens
    LaunchedEffect(game.eventId) {
        gameViewModel.fetchGameStarters(game.eventId, game.id)
    }

    val startersReady = !game.homeStarters.isNullOrEmpty() && !game.awayStarters.isNullOrEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "${game.awayTeam.alias} @ ${game.homeTeam.alias}  —  Rosters",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1D428A))
            )
        }
    ) { paddingValues ->
        if (!startersReady) {
            // Loading state — simple centered spinner
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color(0xFF111827)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color(0xFFC89B3C), strokeWidth = 4.dp)
                    Spacer(Modifier.height(16.dp))
                    Text("Loading rosters…", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color(0xFF111827)),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Away team card
                item {
                    TeamLineupBroadcastCard(
                        teamName = game.awayTeam.name,
                        teamColor = awayColor,
                        starters = game.awayStarters ?: emptyList()
                    )
                }
                // Home team card
                item {
                    TeamLineupBroadcastCard(
                        teamName = game.homeTeam.name,
                        teamColor = homeColor,
                        starters = game.homeStarters ?: emptyList()
                    )
                }
            }
        }
    }
}

@Composable
fun TeamLineupBroadcastCard(
    teamName: String,
    teamColor: Color,
    starters: List<Starter>
) {
    // Compute contrast: dark text on light backgrounds, white on dark
    val luminance = 0.299f * teamColor.red + 0.587f * teamColor.green + 0.114f * teamColor.blue
    val textColor = if (luminance > 0.45f) Color(0xFF111827) else Color.White

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        // ── Team header ───────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(teamColor)
                .padding(vertical = 12.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "STARTING LINEUP  •  ${teamName.uppercase()}",
                color = textColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )
        }

        // ── 5 player panels ───────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(teamColor)
        ) {
            starters.take(5).forEachIndexed { index, player ->
                val isLast = index == minOf(starters.size, 5) - 1
                BroadcastPlayerPanel(
                    player = player,
                    teamColor = teamColor,
                    jerseyTextColor = textColor,
                    modifier = Modifier.weight(1f),
                    showDivider = !isLast
                )
            }
        }
    }
}

@Composable
fun BroadcastPlayerPanel(
    player: Starter,
    teamColor: Color,
    jerseyTextColor: Color,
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
            // Player headshot – upper two-thirds of the panel
            AsyncImage(
                model = player.headshotUrl,
                contentDescription = player.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.6f)
                    .background(teamColor),
                contentScale = ContentScale.Crop
            )

            // Jersey number – large, bold, team contrast color
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.8f)
                    .background(teamColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = player.jersey,
                    color = jerseyTextColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp
                )
            }

            // Footer: position + last name on a dark bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.75f))
                    .padding(vertical = 5.dp, horizontal = 3.dp),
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

        // Subtle divider line between players
        if (showDivider) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(Color.White.copy(alpha = 0.25f))
            )
        }
    }
}
