package com.theo.sketchpad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.theo.sketchpad.ui.theme.SketchPadTheme
import io.ak1.drawbox.DrawBox
import io.ak1.drawbox.rememberDrawController

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val viewModel: DrawPadViewModel = viewModel(factory = DrawPadViewModelFactory(context))
            SketchPadTheme {
                val controller = rememberDrawController()
                val penColor by viewModel.penColor.collectAsState()
                val strokeWidth by viewModel.strokeWidth.collectAsState()
                val bgColor by viewModel.bgColor.collectAsState()
                val drawBoxPayLoad by viewModel.drawBoxPayLoad.collectAsState()

                var showButtons by remember { mutableStateOf(true) }
                var showBgColorPicker by remember { mutableStateOf(false) }
                var showPenColorPicker by remember { mutableStateOf(false) }
                var showPenWidthPicker by remember { mutableStateOf(false) }
                val bgColors = listOf(
                    Color.White, Color.Black, Color.Red, Color.Green, Color.Blue,
                    Color.Yellow, Color.Cyan, Color.Magenta, Color.LightGray, Color.DarkGray
                )

                val scope = rememberCoroutineScope()
                LaunchedEffect(controller) {
                    controller.trackHistory(scope) { _, _ ->
                        viewModel.setDrawBoxPayLoad(controller.exportPath())
                    }
                }

                val isLoaded = remember { mutableStateOf(false) }
                LaunchedEffect(key1 = drawBoxPayLoad) {
                    if (drawBoxPayLoad != null && !isLoaded.value) {
                        controller.importPath(drawBoxPayLoad!!)
                        isLoaded.value = true
                    }
                }

                LaunchedEffect(key1 = penColor) {
                    controller.changeColor(penColor)
                }
                LaunchedEffect(key1 = strokeWidth) {
                    controller.changeStrokeWidth(strokeWidth)
                }
                LaunchedEffect(key1 = bgColor) {
                    controller.changeBgColor(bgColor)
                }

                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .statusBarsPadding()
                        .fillMaxSize(),
                    contentAlignment = Alignment.BottomCenter
                ) {

                    DrawBox(
                        drawController = controller,
                        modifier = Modifier
                            .padding()
                            .fillMaxHeight()
                            .fillMaxWidth(),
                        backgroundColor = bgColor,
                        bitmapCallback = { y , u ->

                        },
                    )

                    Spacer(modifier = Modifier.height(8.dp)) // Added spacer for better layout

                    Row(
                        modifier = Modifier.background(bgColor)
                            .fillMaxWidth()
                            .padding(vertical = 10.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Button(onClick = { showButtons = !showButtons }, modifier = Modifier.size(100.dp, 50.dp)) {
                            if (showButtons) {
                                Icon(painter = painterResource(R.drawable.cancel), modifier = Modifier.size(50.dp), contentDescription = "cancel")
                            } else {
                                Icon(painter = painterResource(R.drawable.more), modifier = Modifier.size(50.dp), contentDescription = "tools")
                            }
                        }
                        AnimatedVisibility(showButtons) {
                            Row {
                                Button(onClick = { controller.unDo() }, modifier = Modifier.size(100.dp, 50.dp)) {
                                    Icon(painter = painterResource(R.drawable.undo), modifier = Modifier.size(50.dp), contentDescription = "undo")
                                }
                                Button(onClick = { controller.reDo() }, modifier = Modifier.size(100.dp, 50.dp)) {
                                    Icon(painter = painterResource(R.drawable.redo), contentDescription = "redo", modifier = Modifier.size(50.dp))
                                }

                                Button(onClick = { showBgColorPicker = true }, modifier = Modifier.size(100.dp, 50.dp)) {
                                    Icon(painter = painterResource(R.drawable.background), contentDescription = "background", modifier = Modifier.size(50.dp))
                                }

                                Button(onClick = { showPenColorPicker = true }, modifier = Modifier.size(100.dp, 50.dp)) {
                                    Icon(painter = painterResource(R.drawable.pen), tint = penColor, contentDescription = "pen color", modifier = Modifier.size(50.dp))
                                }
                                Button(onClick = { showPenWidthPicker = true }, modifier = Modifier.size(100.dp, 50.dp)) {
                                    Icon(painter = painterResource(R.drawable.stroke_width), contentDescription = "Stroke Width", modifier = Modifier.size(50.dp))
                                }
                            }
                        }
                        // Add more buttons for other controller actions here if needed
                    }
                }

                if (showPenWidthPicker) {
                    AlertDialog(
                        onDismissRequest = { showPenWidthPicker = false },
                        title = { Text("Select Background Color") },
                        text = {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(),
                            ) {
                                Slider(
                                    value = strokeWidth,
                                    onValueChange = { viewModel.setStrokeWidth(it) },
                                    colors = SliderDefaults.colors(
                                        thumbColor = MaterialTheme.colorScheme.secondary,
                                        activeTrackColor = MaterialTheme.colorScheme.secondary,
                                        inactiveTrackColor = MaterialTheme.colorScheme.secondaryContainer,
                                    ),
                                    steps = 5,
                                    valueRange = 2f..50f
                                )
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {

                                showPenWidthPicker = false
                            }) {
                                Text("OK")
                            }
                        }
                    )
                }

                if (showBgColorPicker) {
                    AlertDialog(
                        onDismissRequest = { showBgColorPicker = false },
                        title = { Text("Select Background Color") },
                        text = {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                bgColors.forEach { color ->
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .clickable {
                                                viewModel.setBgColor(color)
                                                showBgColorPicker = false
                                            }
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showBgColorPicker = false }) {
                                Text("Cancel")
                            }
                        }
                    )
                }

                if (showPenColorPicker) {
                    AlertDialog(
                        onDismissRequest = { showPenColorPicker = false },
                        title = { Text("Select Pen Color") },
                        text = {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                bgColors.forEach { color ->
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .clickable {
                                                viewModel.setPenColor(color)
                                                showPenColorPicker = false
                                            }
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showPenColorPicker = false }) {
                                Text("Cancel")
                            }
                        }
                    )
                }
            }
        }
    }
}
