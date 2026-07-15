package com.qqlkys.wearguba.ui

import androidx.compose.runtime.*
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController

@Composable
fun GubaApp(vm: GubaVM) {
    val nc = rememberSwipeDismissableNavController()
    SwipeDismissableNavHost(navController = nc, startDestination = "home") {
        composable("home") {
            HomeScreen(vm,
                onSearch = { nc.navigate("search") },
                onDetail = { a -> vm.setArticle(a); nc.navigate("detail") },
                onQuotes = { nc.navigate("quotes") },
                onHot = { nc.navigate("hot") })
        }
        composable("search") { SearchScreen(vm, onBack = { nc.popBackStack() }) }
        composable("detail") { val a = vm.getArticle(); if (a != null) DetailScreen(a, onBack = { nc.popBackStack() }) }
        composable("quotes") { QuotesScreen(vm, onBack = { nc.popBackStack() }) }
        composable("hot") { HotStockScreen(vm, onBack = { nc.popBackStack() }) }
    }
}
