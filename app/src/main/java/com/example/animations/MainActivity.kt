package com.example.animations

import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.constraintlayout.compose.ConstraintSet
import androidx.constraintlayout.compose.ExperimentalMotionApi
import androidx.constraintlayout.compose.MotionLayout
import androidx.vectordrawable.graphics.drawable.AnimatedVectorDrawableCompat
import com.example.animations.ui.theme.AnimationsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var showAnimations by remember { mutableStateOf(false) }

            AnimationsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Button(
                            onClick = { showAnimations = !showAnimations },
                            modifier = Modifier.padding(top = 20.dp, bottom = 10.dp)
                        ) {
                            Text(if (showAnimations) "Amagar Animacions" else "Mostrar Animacions")
                        }

                        AnimatedVisibility(visible = showAnimations) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                                CircleWithNameAnimation("Victor Carús")

                                Box(modifier = Modifier.size(250.dp).padding(top = 20.dp)) {
                                    MotionLayoutExample()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CircleWithNameAnimation(name: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "infinite")

    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val bgColor by infiniteTransition.animateColor(
        initialValue = Color.White,
        targetValue = Color.Black,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "color"
    )

    Box(
        modifier = Modifier
            .size(150.dp)
            .rotate(angle)
            .background(color = bgColor, shape = CircleShape)
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            color = if (bgColor.red > 0.5f) Color.Black else Color.White
        )
    }
}


@OptIn(ExperimentalMotionApi::class)
@Composable
fun MotionLayoutExample() {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2000),
                repeatMode = RepeatMode.Reverse
            )
        )
    }

    MotionLayout(
        start = ConstraintSet {
            val box = createRefFor("box")
            constrain(box) {
                top.linkTo(parent.top)
                start.linkTo(parent.start)
            }
        },
        end = ConstraintSet {
            val box = createRefFor("box")
            constrain(box) {
                bottom.linkTo(parent.bottom)
                end.linkTo(parent.end)
            }
        },
        progress = progress.value,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.LightGray.copy(alpha = 0.2f))
    ) {
        Box(
            Modifier
                .size(60.dp)
                .background(Color.Red)
                .layoutId("box")
        )
    }
}

@Composable
fun AnimatedVisibilityExample() {
    var visible by remember { mutableStateOf(true) }
    Column {
        Button(onClick = { visible = !visible }) {
            Text(if (visible) "Hide" else "Show")
        }
        AnimatedVisibility(visible) {
            Text("This text animates in/out")
        }
    }
}

@Composable
fun AnimatedContentExample() {
    var count by remember { mutableStateOf(0) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Button(onClick = { count++ }) {
            Text("Increase")
        }
        AnimatedContent(targetState = count, label = "") { targetCount ->
            Text("Count: $targetCount")
        }
    }
}

@Composable
fun DrawBehindExample() {
    Box(
        Modifier
            .size(120.dp)
            .drawBehind {
                drawCircle(Color.Red, radius = size.minDimension / 2)
            }
    ) {
        Text("Inside Circle", modifier = Modifier.align(Alignment.Center))
    }
}

@Composable
fun AnimatedVectorExample() {
    val context = LocalContext.current
    val animatedDrawable = remember {
        AnimatedVectorDrawableCompat.create(context, R.drawable.animated_check)
    }
    AndroidView(factory = {
        ImageView(it).apply {
            setImageDrawable(animatedDrawable)
            animatedDrawable?.start()
        }
    })
}

@Composable
fun CircularRevealExample() {
    val radius = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        radius.animateTo(500f, tween(1000))
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        clipPath(Path().apply {
            addOval(Rect(center = Offset(size.width / 2, size.height / 2), radius = radius.value))
        } as Path) {
            drawRect(Color.Cyan)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    AnimationsTheme {
        AnimatedVisibilityExample()
    }
}