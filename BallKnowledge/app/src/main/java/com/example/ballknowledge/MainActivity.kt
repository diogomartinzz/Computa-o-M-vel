package com.example.ballknowledge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.ballknowledge.model.Game
import com.example.ballknowledge.ui.GameDetailScreen
import com.example.ballknowledge.ui.GameListScreen
import com.example.ballknowledge.ui.RosterScreen
import com.example.ballknowledge.ui.theme.BallKnowledgeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BallKnowledgeTheme {
                var selectedGame by remember { mutableStateOf<Game?>(null) }
                var rosterGame by remember { mutableStateOf<Game?>(null) }

                when {
                    rosterGame != null -> {
                        BackHandler { rosterGame = null }
                        RosterScreen(
                            initialGame = rosterGame!!,
                            onBack = { rosterGame = null }
                        )
                    }
                    selectedGame != null -> {
                        BackHandler { selectedGame = null }
                        GameDetailScreen(
                            initialGame = selectedGame!!,
                            onBack = { selectedGame = null },
                            onViewRosters = { game -> rosterGame = game }
                        )
                    }
                    else -> {
                        GameListScreen(onGameClick = { selectedGame = it })
                    }
                }
            }
        }
    }
}