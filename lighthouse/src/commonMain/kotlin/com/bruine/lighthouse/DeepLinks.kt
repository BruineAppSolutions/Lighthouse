package com.bruine.lighthouse

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavController
import androidx.navigation.NavDeepLinkRequest
import androidx.navigation.NavUri
import androidx.navigation.navOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull

/**
 * Deep links from outside the navigation (a tapped push message, a link): [open] from anywhere,
 * at any moment. A link that comes in before the navigation can take it (a cold start, a splash
 * or onboarding) waits until [HandleDeepLinks] runs; a newer link replaces one that waits.
 */
object DeepLinks {
    private val pending = MutableStateFlow<String?>(null)

    /** The link that waits to be opened, if any. */
    val requests: StateFlow<String?> = pending.asStateFlow()

    fun open(uri: String) {
        pending.value = uri
    }

    internal fun take(): String? = pending.value.also { pending.value = null }
}

/**
 * Opens every [DeepLinks] link on [navController] while [enabled], directly over whatever is on
 * screen. Turn it on once the app can show a deep-linked screen (after the splash, signed in).
 */
@Composable
fun HandleDeepLinks(navController: NavController, enabled: Boolean = true) {
    if (!enabled) return
    LaunchedEffect(navController) {
        DeepLinks.requests.filterNotNull().collect {
            DeepLinks.take()?.let { uri -> navController.navigateToDeepLink(uri) }
        }
    }
}

/**
 * Navigates to the screen of a deep link, the Navigation Compose way ([NavDeepLinkRequest]).
 * When that screen is already in the back stack, it and what is above it make way for the new
 * one, so a link never stacks a second copy (for example a tab screen with another tab).
 * Returns false when no screen has this deep link; nothing happens then.
 */
fun NavController.navigateToDeepLink(uri: String): Boolean {
    val request = NavDeepLinkRequest.Builder.fromUri(NavUri(uri)).build()
    if (!graph.hasDeepLink(request)) return false
    val existing = currentBackStack.value.lastOrNull { entry ->
        entry.destination.route != null && entry.destination.hasDeepLink(request)
    }
    navigate(
        request,
        navOptions {
            if (existing != null) popUpTo(existing.destination.id) { inclusive = true }
        }
    )
    return true
}

/** `baseUri` and a path joined with exactly one slash, keeping the scheme's `://`. */
fun deepLinkUri(baseUri: String, path: String): String =
    if (baseUri.isEmpty()) "/" + path.trimStart('/') else baseUri.trimEnd('/') + "/" + path.trimStart('/')

/** The path of [Destination.deepLink]: the route's name without "Route", in kebab case. */
fun deepLinkPathOf(routeName: String): String =
    routeName.removeSuffix("Route")
        .replace(Regex("([a-z0-9])([A-Z])"), "$1-$2")
        .lowercase()
