package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TicketPriority
import com.example.data.TicketStatus
import com.example.viewmodel.CineSparkViewModel

@Composable
fun SupportCenterScreen(viewModel: CineSparkViewModel) {
    val tickets by viewModel.supportTickets.collectAsState()
    val feedbackList by viewModel.userFeedbackList.collectAsState()

    var subject by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Bug Report") }
    var description by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(TicketPriority.MEDIUM) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }

    var starRating by remember { mutableIntStateOf(5) }
    var ratingComment by remember { mutableStateOf("") }
    var csatBanner by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = { viewModel.navigateBack() }, modifier = Modifier.testTag("support_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Column {
                Text("Customer Support & Help Center", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("cinesparkai.com • Tickets, FAQs & Feedback", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Submit Ticket Form
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Submit Support Ticket / Feedback", fontSize = 14.sp, fontWeight = FontWeight.Bold)

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Bug Report", "Billing & GST", "Feature Request", "Account Help").forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 10.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("support_subject_input")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Describe the issue or feature request...") },
                    modifier = Modifier.fillMaxWidth().height(100.dp).testTag("support_desc_input")
                )

                Text("Priority", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TicketPriority.entries.forEach { prio ->
                        FilterChip(
                            selected = priority == prio,
                            onClick = { priority = prio },
                            label = { Text(prio.name, fontSize = 10.sp) }
                        )
                    }
                }

                feedbackBanner?.let {
                    Text(it, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                }

                Button(
                    onClick = {
                        val created = viewModel.submitSupportTicket(subject, category, description, priority)
                        if (created) {
                            subject = ""
                            description = ""
                            feedbackBanner = "Support ticket logged locally and added to Admin triage."
                        } else {
                            feedbackBanner = "Please enter both a subject and description."
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(46.dp).testTag("submit_ticket_btn")
                ) {
                    Text("Submit Ticket", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Ticket Tracking List
        Text("Your Tickets (${tickets.size})", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        tickets.forEach { t ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${t.id} • ${t.subject}", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when (t.status) {
                                TicketStatus.RESOLVED -> Color(0xFF10B981).copy(alpha = 0.2f)
                                TicketStatus.IN_REVIEW -> Color(0xFFF59E0B).copy(alpha = 0.2f)
                                TicketStatus.OPEN -> MaterialTheme.colorScheme.primaryContainer
                            }
                        ) {
                            Text(t.status.label, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Text("${t.category} • Priority: ${t.priority.name} • ${t.createdAt}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(t.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        // User Feedback & Satisfaction Analytics
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val avg = viewModel.averageCsatRating()
                Text("Rate Your Experience (CSAT Analytics)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = if (feedbackList.isEmpty()) "No ratings submitted yet." else "Average Rating: ${String.format("%.1f", avg)} / 5.0 (${feedbackList.size} review(s))",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { star ->
                        FilterChip(
                            selected = starRating == star,
                            onClick = { starRating = star },
                            label = { Text("$star ★", fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = ratingComment,
                    onValueChange = { ratingComment = it },
                    label = { Text("Share what you liked or what needs polish...") },
                    modifier = Modifier.fillMaxWidth().testTag("csat_comment_input")
                )
                csatBanner?.let { Text(it, fontSize = 11.sp, color = Color(0xFF10B981)) }
                Button(
                    onClick = {
                        if (viewModel.submitUserFeedback(starRating, ratingComment)) {
                            ratingComment = ""
                            csatBanner = "Thank you! Rating recorded in Customer Satisfaction Analytics."
                        } else {
                            csatBanner = "Please enter a brief feedback note."
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("submit_csat_btn")
                ) { Text("Submit Rating & Feedback") }
            }
        }

        // FAQs & Legal Link
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Frequently Asked Questions", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Q: Which features run live on-device right now?", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("A: Live CameraX preview, Android TTS (English/Hindi), ColorMatrix photo retouching, multi-track timeline editing, interactive 3D wireframe viewport, and local JSON backup/restore.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider()
                Text("Q: How do Cloud Gemini AI and Razorpay billing go live?", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("A: Enable Firebase AI Logic for Gemini generation and configure verified Razorpay merchant keys + backend webhook verification before production charges.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedButton(onClick = { viewModel.navigateTo("legal_privacy") }, modifier = Modifier.fillMaxWidth()) {
                    Text("Open Legal, Privacy & Refund Policies")
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
