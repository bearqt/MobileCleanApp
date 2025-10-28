package com.example.cleanapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cleanapp.details.DetailsScreen
import com.example.cleanapp.main.MainScreen
import com.example.cleanapp.main.vm.MainViewModel
import com.example.cleanapp.ui.theme.CleanAppTheme
import com.example.domain.entity.ListElementEntity
import org.koin.androidx.compose.koinViewModel
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CleanAppTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, end = 16.dp),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()


                    NavHost(
                        navController = navController,
                        startDestination = "main"
                    ) {

                        composable("main") {
                            val viewModel: MainViewModel = koinViewModel()
                            val state by viewModel.state.collectAsStateWithLifecycle()


                            LaunchedEffect(Unit) {
                                viewModel.navigationEvent.collect { elementId ->

                                    val element = when (state) {
                                        is com.example.cleanapp.main.vm.MainState.Content -> {
                                            (state as com.example.cleanapp.main.vm.MainState.Content)
                                                .list.find { it.id == elementId }
                                        }
                                        else -> null
                                    }

                                    element?.let { foundElement ->

                                        val encodedTitle = URLEncoder.encode(foundElement.title, StandardCharsets.UTF_8.name())
                                        val encodedImage = URLEncoder.encode(foundElement.image, StandardCharsets.UTF_8.name())


                                        val route = "details/" +
                                                "${foundElement.id}/" +
                                                "$encodedTitle/" +
                                                "$encodedImage/" +
                                                "${foundElement.like}"
                                        navController.navigate(route)
                                    }
                                }
                            }


                            MainScreen(
                                state = state,
                                onElementClick = { elementId ->
                                    viewModel.onElementClick(elementId)
                                }
                            )
                        }


                        composable(
                            "details/{id}/{title}/{image}/{like}",
                            arguments = listOf(
                                navArgument("id") { type = NavType.StringType },
                                navArgument("title") { type = NavType.StringType },
                                navArgument("image") { type = NavType.StringType },
                                navArgument("like") { type = NavType.BoolType }
                            )
                        ) { backStackEntry ->

                            val id = backStackEntry.arguments?.getString("id") ?: ""
                            val title = backStackEntry.arguments?.getString("title") ?: ""
                            val image = backStackEntry.arguments?.getString("image") ?: ""
                            val like = backStackEntry.arguments?.getBoolean("like") ?: false


                            val decodedTitle = java.net.URLDecoder.decode(title, StandardCharsets.UTF_8.name())
                            val decodedImage = java.net.URLDecoder.decode(image, StandardCharsets.UTF_8.name())


                            val element = ListElementEntity(
                                id = id,
                                title = decodedTitle,
                                image = decodedImage,
                                like = like
                            )

                            DetailsScreen(element = element)
                        }
                    }
                }
            }
        }
    }
}