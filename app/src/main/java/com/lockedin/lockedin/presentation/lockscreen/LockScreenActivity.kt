package com.lockedin.lockedin.presentation.lockscreen

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.lockedin.lockedin.domain.repository.QuestionRepository
import com.lockedin.lockedin.domain.repository.LockedAppRepository
import com.lockedin.lockedin.ui.theme.LockedInTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LockScreenActivity : ComponentActivity() {

    @Inject
    lateinit var questionRepository: QuestionRepository

    @Inject
    lateinit var lockedAppRepository: LockedAppRepository

    private var currentQuestion: com.lockedin.lockedin.domain.model.Question? = null
    private var attemptsLeft = 3
    private var lockedPackageName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Make sure this activity appears over everything else
        window.addFlags(
            android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    android.view.WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                    android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )

        lockedPackageName = intent.getStringExtra("locked_package_name") ?: ""

        // Get a random question from the database
        lifecycleScope.launch {
            currentQuestion = questionRepository.getRandomQuestion()
            if (currentQuestion == null) {
                // If no questions available, show a message and finish
                // In a real app, you'd want to show a different UI or prompt to add questions
            }
        }

        setContent {
            LockedInTheme {
                LockScreen(
                    onCorrectAnswer = { finishAndGoToLockedApp() },
                    onWrongAnswer = { handleWrongAnswer() },
                    onEmergencyUnlock = { finishAndGoToLockedApp() },
                    question = currentQuestion,
                    attemptsLeft = attemptsLeft
                )
            }
        }
    }

    private fun finishAndGoToLockedApp() {
        // Launch the originally requested app
        try {
            val intent = packageManager.getLaunchIntentForPackage(lockedPackageName)
            intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        finish()
    }

    private fun handleWrongAnswer() {
        attemptsLeft--
        if (attemptsLeft <= 0) {
            // Lock for 30 minutes after 3 wrong attempts
            finish()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LockScreen(
    onCorrectAnswer: () -> Unit,
    onWrongAnswer: () -> Unit,
    onEmergencyUnlock: () -> Unit,
    question: com.lockedin.lockedin.domain.model.Question?,
    attemptsLeft: Int
) {
    var selectedOption by remember { mutableStateOf<Int?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Unlock Challenge",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Attempts remaining: $attemptsLeft",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (attemptsLeft > 1) MaterialTheme.colorScheme.onSurface 
                           else MaterialTheme.colorScheme.error
                )

                question?.let { q ->
                    Text(
                        text = q.questionText,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    q.options.forEachIndexed { index, option ->
                        FilterChip(
                            selected = selectedOption == index,
                            onClick = { selectedOption = index },
                            label = {
                                Text(
                                    text = option,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (selectedOption != null) {
                                if (selectedOption == q.correctAnswer) {
                                    onCorrectAnswer()
                                } else {
                                    onWrongAnswer()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = selectedOption != null
                    ) {
                        Text("Submit Answer")
                    }

                    if (q.explanation.isNotEmpty()) {
                        Text(
                            text = "Explanation: ${q.explanation}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } ?: run {
                    Text(
                        text = "Unable to generate questions. Please try again.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    onClick = onEmergencyUnlock,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Emergency Unlock")
                }
            }
        }
    }
}