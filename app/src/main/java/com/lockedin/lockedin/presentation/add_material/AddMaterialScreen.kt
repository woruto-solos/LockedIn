package com.lockedin.lockedin.presentation.add_material

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMaterialScreen(
    onNavigateToQuestionReview: (List<com.lockedin.lockedin.domain.model.Question>) -> Unit,
    viewModel: AddMaterialViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Add Study Material",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // YouTube section
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "YouTube Video",
                    style = MaterialTheme.typography.titleMedium
                )
                
                var youtubeUrl by remember { mutableStateOf("") }
                
                OutlinedTextField(
                    value = youtubeUrl,
                    onValueChange = { youtubeUrl = it },
                    label = { Text("YouTube URL") },
                    placeholder = { Text("https://www.youtube.com/watch?v=...") },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
                
                Button(
                    onClick = {
                        if (youtubeUrl.isNotEmpty()) {
                            viewModel.generateQuestionsFromYouTube(youtubeUrl)
                        }
                    },
                    modifier = Modifier.padding(top = 8.dp),
                    enabled = youtubeUrl.isNotEmpty() && isValidYouTubeUrl(youtubeUrl)
                ) {
                    Text("Generate Questions")
                }
                
                if (youtubeUrl.isNotEmpty() && !isValidYouTubeUrl(youtubeUrl)) {
                    Text(
                        text = "Please enter a valid YouTube URL",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // PDF section
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "PDF Document",
                    style = MaterialTheme.typography.titleMedium
                )
                
                var selectedPdfPath by remember { mutableStateOf<String?>(null) }
                
                Button(
                    onClick = {
                        // For now, we'll use a file picker intent
                        // In a real implementation, this would open a file picker
                        // Since we can't directly access Android's file picker from Compose UI
                        // without Activity callbacks, we'll implement this properly later
                    },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Select PDF File")
                }
                
                selectedPdfPath?.let {
                    Text(
                        text = "Selected: ${it.substringAfterLast("/")}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                
                Button(
                    onClick = { 
                        selectedPdfPath?.let { path ->
                            viewModel.generateQuestionsFromPDF(path)
                        } ?: run {
                            // For now, simulate with a sample path if no file selected
                            viewModel.generateQuestionsFromPDF("/sample/path.pdf")
                        }
                    },
                    modifier = Modifier.padding(top = 8.dp),
                    enabled = selectedPdfPath != null || true // Enable for now with sample
                ) {
                    Text("Generate from PDF")
                }
            }
        }

        // Loading indicator
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        // Error message
        uiState.error?.let { error ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.onError,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        // Success message
        if (uiState.success && uiState.questions.isNotEmpty()) {
            Button(
                onClick = { 
                    onNavigateToQuestionReview(uiState.questions) 
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Review & Save Questions")
            }
        }
    }
}

private fun isValidYouTubeUrl(url: String): Boolean {
    val youtubePattern = "(?:https?:\\/\\/)?(?:www\\.|m\\.)?(?:youtube\\.com\\/watch\\?v=|youtu\\.be\\/|youtube\\.com\\/embed\\/|youtube\\.com\\/v\\/|youtube\\.com\\/shorts\\/|youtube\\.com\\/live\\/)[\\w-]+"
    return url.matches(Regex(youtubePattern, RegexOption.IGNORE_CASE))
}