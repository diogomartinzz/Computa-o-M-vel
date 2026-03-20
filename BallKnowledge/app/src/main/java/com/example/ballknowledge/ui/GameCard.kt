package com.example.ballknowledge.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ballknowledge.model.Game
import com.example.ballknowledge.model.Team

fun parseColor(colorString: String): Color {
    return try {
        Color(android.graphics.Color.parseColor("#$colorString"))
    } catch (e: Exception) {
        Color.DarkGray
    }
}

@Composable
fun GameCard(game: Game) {
    val awayColor = parseColor(game.awayTeam.color)
    val homeColor = parseColor(game.homeTeam.color)

    val brush = Brush.horizontalGradient(
        colors = listOf(awayColor.copy(alpha = 0.8f), homeColor.copy(alpha = 0.8f))
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                if (game.date.isNotEmpty() || game.time.isNotEmpty()) {
                    Text(
                        text = "${game.date} • ${game.time}",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(bottom = 12.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TeamScoreInfo(team = game.awayTeam, score = game.awayScore, isAway = true)
                    
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.3f),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Text(
                                text = game.status,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (game.isLive) Color(0xFFFF5252) else Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    TeamScoreInfo(team = game.homeTeam, score = game.homeScore, isAway = false)
                }
            }
        }
    }
}

@Composable
fun TeamScoreInfo(team: Team, score: Int, isAway: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isAway) {
                AsyncImage(
                    model = team.logoUrl,
                    contentDescription = "${team.name} Logo",
                    modifier = Modifier.size(40.dp).clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = team.alias, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
            } else {
                Text(text = team.alias, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                AsyncImage(
                    model = team.logoUrl,
                    contentDescription = "${team.name} Logo",
                    modifier = Modifier.size(40.dp).clip(CircleShape)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = score.toString(), fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, color = Color.White)
    }
}
