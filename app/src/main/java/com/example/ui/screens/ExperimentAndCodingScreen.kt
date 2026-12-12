package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.CodingProject
import com.example.model.Experiment
import com.example.model.UserProfile
import com.example.ui.components.ButteryTipBanner
import com.example.ui.components.GoldenGradientButton
import com.example.ui.theme.ButterSuccess
import com.example.ui.theme.DarkChocolateBrown
import com.example.ui.theme.DeepGolden
import com.example.ui.theme.GoldenYellow
import com.example.ui.theme.LightButterCream
import com.example.ui.theme.SoftOrange
import com.example.ui.theme.WarmButter

@Composable
fun ExperimentAndCodingScreen(
    profile: UserProfile,
    experiments: List<Experiment>,
    codingProjects: List<CodingProject>,
    initialMode: Int = 0,
    onUploadExperimentToRedstone: (String, String) -> Unit,
    onSaveCodingProject: (String, String, String, String) -> Unit,
    onShareCodeToRedstone: (String, String, String) -> Unit
) {
    var mode by remember(initialMode) { mutableIntStateOf(initialMode) } // 0 = Experiment Lab, 1 = Coding Lab
    var activeExperiment by remember { mutableStateOf<Experiment?>(null) }
    var showUploadExpDialog by remember { mutableStateOf(false) }

    if (activeExperiment != null) {
        ExperimentDetailScreen(
            experiment = activeExperiment!!,
            onBack = { activeExperiment = null },
            onShareToRedstone = {
                onUploadExperimentToRedstone(
                    "Tried ${activeExperiment!!.title}!",
                    "Aim: ${activeExperiment!!.aim}\nResult: ${activeExperiment!!.observation}"
                )
            }
        )
        return
    }

    if (showUploadExpDialog) {
        UploadExperimentDialog(
            onDismiss = { showUploadExpDialog = false },
            onSubmit = { title, steps ->
                onUploadExperimentToRedstone(title, steps)
                showUploadExpDialog = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LabSwitchChip(
                label = "Experiment Lab",
                icon = Icons.Filled.Science,
                selected = mode == 0,
                modifier = Modifier.weight(1f).testTag("tab_experiment_lab")
            ) { mode = 0 }
            LabSwitchChip(
                label = "Coding Corner",
                icon = Icons.Filled.Code,
                selected = mode == 1,
                modifier = Modifier.weight(1f).testTag("tab_coding_lab")
            ) { mode = 1 }
        }

        if (mode == 0) {
            var categoryFilter by remember { mutableStateOf("All") }
            val filteredExps = remember(experiments, categoryFilter) {
                if (categoryFilter == "All") experiments else experiments.filter { it.category == categoryFilter }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_lab_banner),
                                contentDescription = "EduFly Virtual Science Lab",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Virtual Experiment Lab", style = MaterialTheme.typography.titleLarge)
                                    Text("Tap, drag & simulate safely!", style = MaterialTheme.typography.bodySmall)
                                }
                                OutlinedButton(
                                    onClick = { showUploadExpDialog = true },
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Upload")
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "Physics", "Chemistry", "Biology", "Environmental").forEach { cat ->
                            FilterChip(
                                selected = categoryFilter == cat,
                                onClick = { categoryFilter = cat },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldenYellow)
                            )
                        }
                    }
                }

                items(filteredExps, key = { it.id }) { exp ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeExperiment = exp }
                            .testTag("experiment_card_${exp.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = WarmButter,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.Science, contentDescription = null, tint = DarkChocolateBrown)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(exp.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${exp.category} • Class ${exp.studentClass} • Interactive Sim",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftOrange
                                )
                                Text(exp.aim, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                            }
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Launch Sim", tint = DeepGolden)
                        }
                    }
                }
            }
        } else {
            CodingLabSection(
                profile = profile,
                lessons = codingProjects,
                onSaveProject = onSaveCodingProject,
                onShareToRedstone = onShareCodeToRedstone
            )
        }
    }
}

@Composable
private fun LabSwitchChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) GoldenYellow else MaterialTheme.colorScheme.surface,
        border = if (selected) null else BorderStroke(1.dp, DeepGolden.copy(alpha = 0.4f)),
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = DarkChocolateBrown, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = DarkChocolateBrown,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExperimentDetailScreen(
    experiment: Experiment,
    onBack: () -> Unit,
    onShareToRedstone: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(experiment.title, style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            InteractiveExperimentSimulator(experiment.simulationType)

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Aim", style = MaterialTheme.typography.titleSmall, color = SoftOrange)
                    Text(experiment.aim, style = MaterialTheme.typography.bodyLarge)

                    Text("Household Materials", style = MaterialTheme.typography.titleSmall, color = SoftOrange)
                    experiment.materials.forEach { m -> Text("• $m", style = MaterialTheme.typography.bodyMedium) }

                    Text("Step-by-Step Procedure", style = MaterialTheme.typography.titleSmall, color = SoftOrange)
                    experiment.steps.forEachIndexed { i, s -> Text("${i + 1}. $s", style = MaterialTheme.typography.bodyMedium) }

                    Text("Observation & Conclusion", style = MaterialTheme.typography.titleSmall, color = ButterSuccess)
                    Text("${experiment.observation}\n${experiment.conclusion}", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = WarmButter,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Warning, contentDescription = "Safety", tint = SoftOrange)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Try at Home — With Parent Permission!", style = MaterialTheme.typography.titleSmall, color = DarkChocolateBrown)
                        Text(experiment.safetyWarning, style = MaterialTheme.typography.bodySmall, color = DarkChocolateBrown)
                    }
                }
            }

            GoldenGradientButton(
                text = "Share My Experiment to Redstone",
                onClick = onShareToRedstone,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun InteractiveExperimentSimulator(simType: String) {
    var intensity by remember(simType) { mutableFloatStateOf(0.4f) }
    var switchClosed by remember(simType) { mutableStateOf(true) }
    val animatedLevel by animateFloatAsState(targetValue = if (switchClosed) intensity else 0.05f, label = "sim")

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = DarkChocolateBrown),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Interactive Simulation: ${simType.uppercase()}",
                    style = MaterialTheme.typography.titleSmall,
                    color = GoldenYellow
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (switchClosed) "Active" else "Paused", color = WarmButter, style = MaterialTheme.typography.labelSmall)
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(checked = switchClosed, onCheckedChange = { switchClosed = it })
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(LightButterCream)
            ) {
                val w = size.width
                val h = size.height
                when (simType) {
                    "volcano" -> {
                        val path = Path().apply {
                            moveTo(w * 0.25f, h)
                            lineTo(w * 0.44f, h * 0.38f)
                            lineTo(w * 0.56f, h * 0.38f)
                            lineTo(w * 0.75f, h)
                            close()
                        }
                        drawPath(path, color = Color(0xFF795548))
                        val foamRadius = 18f + animatedLevel * 58f
                        drawCircle(GoldenYellow, radius = foamRadius, center = Offset(w * 0.5f, h * 0.34f))
                        drawCircle(SoftOrange, radius = foamRadius * 0.65f, center = Offset(w * 0.46f, h * 0.22f))
                        drawCircle(SoftOrange, radius = foamRadius * 0.5f, center = Offset(w * 0.55f, h * 0.18f))
                    }
                    "circuit" -> {
                        drawRect(
                            color = DarkChocolateBrown,
                            topLeft = Offset(w * 0.18f, h * 0.25f),
                            size = Size(w * 0.64f, h * 0.5f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8f)
                        )
                        drawCircle(
                            color = if (switchClosed) GoldenYellow else Color.LightGray,
                            radius = 28f + animatedLevel * 20f,
                            center = Offset(w * 0.5f, h * 0.25f)
                        )
                        drawRect(
                            color = SoftOrange,
                            topLeft = Offset(w * 0.43f, h * 0.68f),
                            size = Size(w * 0.14f, 24f)
                        )
                    }
                    "prism" -> {
                        val prism = Path().apply {
                            moveTo(w * 0.5f, h * 0.2f)
                            lineTo(w * 0.36f, h * 0.8f)
                            lineTo(w * 0.64f, h * 0.8f)
                            close()
                        }
                        drawLine(Color.Gray, Offset(0f, h * 0.55f), Offset(w * 0.43f, h * 0.55f), strokeWidth = 10f)
                        drawPath(prism, color = Color(0xFF90CAF9))
                        val colors = listOf(Color.Red, SoftOrange, GoldenYellow, Color.Green, Color.Blue, Color(0xFF6A1B9A))
                        colors.forEachIndexed { idx, col ->
                            val spread = (idx - 2.5f) * (12f + animatedLevel * 26f)
                            drawLine(
                                color = col,
                                start = Offset(w * 0.56f, h * 0.55f),
                                end = Offset(w, h * 0.55f + spread),
                                strokeWidth = 8f
                            )
                        }
                    }
                    else -> {
                        // Adaptive visual meter for Plant, Magnet, Density, Rocket, Filter, Pendulum, Lungs
                        val barCount = 5
                        val colors = listOf(Color(0xFF4CAF50), GoldenYellow, SoftOrange, Color(0xFF29B6F6), DeepGolden)
                        for (i in 0 until barCount) {
                            val ratio = ((animatedLevel * (i + 1) * 0.35f)).coerceIn(0.15f, 0.9f)
                            val barH = h * ratio
                            drawRect(
                                color = colors[i % colors.size],
                                topLeft = Offset(w * (0.12f + i * 0.16f), h - barH),
                                size = Size(w * 0.11f, barH)
                            )
                        }
                    }
                }
            }

            Text(
                "Adjust Intensity / Variable Slider: ${(intensity * 100).toInt()}%",
                color = WarmButter,
                style = MaterialTheme.typography.labelMedium
            )
            Slider(
                value = intensity,
                onValueChange = { intensity = it },
                colors = SliderDefaults.colors(thumbColor = GoldenYellow, activeTrackColor = GoldenYellow)
            )
        }
    }
}

@Composable
private fun CodingLabSection(
    profile: UserProfile,
    lessons: List<CodingProject>,
    onSaveProject: (String, String, String, String) -> Unit,
    onShareToRedstone: (String, String, String) -> Unit
) {
    var selectedLang by remember { mutableStateOf("Python") }
    var projectTitle by remember { mutableStateOf("My Golden Calculator") }
    var codeText by remember {
        mutableStateOf("a = 12\nb = 8\nprint('Sum =', a + b)\nprint('Square =', (a + b) * (a + b))")
    }
    var outputText by remember { mutableStateOf("Tap Run Code to see your output!") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ButteryTipBanner("Weekly Coding Challenge: Write a smart calculator or greeting card and share it on Redstone!")

        Text("Starter Lessons (Tap to Load)", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            lessons.forEach { lesson ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, DeepGolden.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .width(210.dp)
                        .clickable {
                            selectedLang = lesson.language
                            projectTitle = lesson.title
                            codeText = lesson.code
                            outputText = lesson.outputPreview.ifBlank { evaluateMiniCode(lesson.code) }
                        }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(lesson.language, style = MaterialTheme.typography.labelSmall, color = SoftOrange)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(lesson.title, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                    }
                }
            }
        }

        Text("Interactive Coding Playground", style = MaterialTheme.typography.titleMedium)

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Python", "Scratch", "HTML/CSS/JS", "AI Logic").forEach { lang ->
                FilterChip(
                    selected = selectedLang == lang,
                    onClick = { selectedLang = lang },
                    label = { Text(lang) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldenYellow)
                )
            }
        }

        OutlinedTextField(
            value = projectTitle,
            onValueChange = { projectTitle = it },
            label = { Text("Project Title") },
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = codeText,
            onValueChange = { codeText = it },
            label = { Text("Write $selectedLang Code") },
            shape = RoundedCornerShape(16.dp),
            minLines = 6,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("coding_playground_input")
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { outputText = evaluateMiniCode(codeText) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow, contentColor = DarkChocolateBrown),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("run_code_button")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Run Code", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = {
                    val evaluated = evaluateMiniCode(codeText)
                    outputText = evaluated
                    onSaveProject(projectTitle, selectedLang, codeText, evaluated)
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("Save Project")
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = DarkChocolateBrown),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Console Output", style = MaterialTheme.typography.labelMedium, color = GoldenYellow)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = outputText,
                    fontFamily = FontFamily.Monospace,
                    color = LightButterCream,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        GoldenGradientButton(
            text = "Publish Code to Redstone Feed",
            onClick = { onShareToRedstone(projectTitle, selectedLang, codeText) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun evaluateMiniCode(code: String): String {
    val lines = code.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val vars = mutableMapOf<String, Double>()
    val outputs = mutableListOf<String>()

    for (line in lines) {
        if (line.startsWith("#") || line.startsWith("//")) continue
        val assignMatch = Regex("^([a-zA-Z_][a-zA-Z0-9_]*)\\s*=\\s*(.+)$").find(line)
        if (assignMatch != null && !line.startsWith("if") && !line.startsWith("print")) {
            val name = assignMatch.groupValues[1]
            val expr = assignMatch.groupValues[2]
            evalSimpleMath(expr, vars)?.let { vars[name] = it }
            continue
        }
        val printMatch = Regex("^(?:print|console\\.log|SAY)\\s*\\((.+)\\);?$", RegexOption.IGNORE_CASE).find(line)
        if (printMatch != null) {
            val inner = printMatch.groupValues[1]
            val parts = inner.split(",").map { part ->
                val p = part.trim()
                if ((p.startsWith("'") && p.endsWith("'")) || (p.startsWith("\"") && p.endsWith("\""))) {
                    p.substring(1, p.length - 1)
                } else {
                    evalSimpleMath(p, vars)?.let { num ->
                        if (num % 1.0 == 0.0) num.toInt().toString() else num.toString()
                    } ?: p
                }
            }
            outputs.add(parts.joinToString(" "))
        }
    }

    if (outputs.isEmpty()) {
        if (code.contains("<div") || code.contains("<h")) {
            return "HTML/CSS Rendered Preview:\n" + code.replace(Regex("<[^>]*>"), " ").replace(Regex("\\s+"), " ").trim()
        }
        return "Program executed cleanly (${lines.size} lines)!"
    }
    return outputs.joinToString("\n")
}

private fun evalSimpleMath(expr: String, vars: Map<String, Double>): Double? {
    var cleaned = expr.trim()
    vars.forEach { (k, v) ->
        cleaned = cleaned.replace(Regex("\\b$k\\b"), v.toString())
    }
    cleaned = cleaned.replace("(", "").replace(")", "").trim()
    return when {
        cleaned.contains("+") -> cleaned.split("+").mapNotNull { it.trim().toDoubleOrNull() }.takeIf { it.size >= 2 }?.sum()
        cleaned.contains("*") -> cleaned.split("*").mapNotNull { it.trim().toDoubleOrNull() }.takeIf { it.size >= 2 }?.reduce { a, b -> a * b }
        cleaned.contains("-") -> {
            val pts = cleaned.split("-").mapNotNull { it.trim().toDoubleOrNull() }
            if (pts.size >= 2) pts[0] - pts[1] else null
        }
        cleaned.contains("/") -> {
            val pts = cleaned.split("/").mapNotNull { it.trim().toDoubleOrNull() }
            if (pts.size >= 2 && pts[1] != 0.0) pts[0] / pts[1] else null
        }
        else -> cleaned.toDoubleOrNull()
    }
}

@Composable
private fun UploadExperimentDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var steps by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Upload Your Experiment", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Owner Sarwar Alam approves safe kid experiments before they shine on Redstone!",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Experiment Title") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = steps,
                    onValueChange = { steps = it },
                    label = { Text("Steps & Observation") },
                    shape = RoundedCornerShape(14.dp),
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                    Button(
                        onClick = { if (title.isNotBlank() && steps.isNotBlank()) onSubmit(title, steps) },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldenYellow, contentColor = DarkChocolateBrown),
                        modifier = Modifier.weight(1f)
                    ) { Text("Submit", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
