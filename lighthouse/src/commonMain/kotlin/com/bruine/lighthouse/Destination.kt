package com.bruine.lighthouse

import kotlin.reflect.KClass

/**
 * A screen in the generated nav graph.
 *
 * Deep links are per screen, with Navigation Compose's typed deep links
 * (`navDeepLink<Route>(basePath)`): the fields of the route become the path and query arguments
 * by themselves.
 * - [deepLink] `true`: a deep link on a path made from the route's name (`FoodLogRoute` is
 *   `<baseUri>/food-log`).
 * - [deepLinkPath]: a deep link on this path (`"proeflog"` is `<baseUri>/proeflog`). A path with
 *   `{argument}` placeholders is taken as a full uri pattern instead, as before.
 * - [extraDeepLinks]: more paths for the same screen, optionally on another base uri.
 *
 * The base uri is the `baseUri` of `LighthouseNavHost`; open a deep link with [DeepLinks.open].
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.SOURCE)
annotation class Destination(
    val route: KClass<out Route>,
    val screenType: ScreenType = ScreenType.FULL,
    val deepLinkPath: String = "",
    val extraDeepLinks: Array<DeepLink> = [],
    val deepLink: Boolean = false
)
