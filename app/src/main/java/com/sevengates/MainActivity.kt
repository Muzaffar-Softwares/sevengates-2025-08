package com.sevengates

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.sevengates.db.DatabaseProvider
import com.sevengates.repository.SessionRepository
import com.sevengates.ui.LogSessionScreen
import com.sevengates.ui.LogSessionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    val repo = SessionRepository(DatabaseProvider.get(this))
                    LogSessionScreen(
                        onSave = {
                            LogSessionViewModel(repo).saveDefaultStrengthSession()
                        },
                    )
                }
            }
        }
    }
}
