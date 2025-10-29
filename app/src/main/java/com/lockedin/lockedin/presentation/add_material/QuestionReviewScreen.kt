package com.lockedin.lockedin.presentation.add_material

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionReviewScreen(
    initialQuestions: List<com.lockedin.lockedin.domain.model.Question>,
    onQuestionsSaved: () -> Unit,
    onBack: () -> Unit
) {
    var questions by remember { mutableStateOf(initialQuestions) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Review Questions",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(questions) { question ->
                QuestionItem(
                    question = question,
                    onQuestionChange = { updatedQuestion ->
                        questions = questions.map { 
                            if (it.id == updatedQuestion.id) updatedQuestion else it 
                        }
                    },
                    onDelete = {
                        questions = questions.filter { it.id != question.id }
                    }
                )
            }
        }
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.weight(1f)
            ) {
                Text("Back")
            }
            
            Button(
                onClick = {
                    // Save questions to database
                    onQuestionsSaved()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Save to Question Bank")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionItem(
    question: com.lockedin.lockedin.domain.model.Question,
    onQuestionChange: (com.lockedin.lockedin.domain.model.Question) -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var editedQuestion by remember { mutableStateOf(question.questionText) }
    var editedOptions by remember { mutableStateOf(question.options.toMutableList()) }
    var editedExplanation by remember { mutableStateOf(question.explanation) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Question text
            OutlinedTextField(
                value = editedQuestion,
                onValueChange = { 
                    editedQuestion = it
                    onQuestionChange(
                        question.copy(questionText = it)
                    )
                },
                label = { Text("Question") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Options
            question.options.forEachIndexed { index, option ->
                OutlinedTextField(
                    value = editedOptions[index],
                    onValueChange = { 
                        editedOptions[index] = it
                        onQuestionChange(
                            question.copy(options = editedOptions.toList())
                        )
                    },
                    label = { Text("Option ${('A' + index).toString()}") },
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Explanation
            OutlinedTextField(
                value = editedExplanation,
                onValueChange = { 
                    editedExplanation = it
                    onQuestionChange(
                        question.copy(explanation = it)
                    )
                },
                label = { Text("Explanation") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Delete button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete question",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}