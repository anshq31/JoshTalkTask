package com.ansh.joshtask

import androidx.compose.ui.window.ComposeUIViewController
import com.ansh.joshtask.di.DependencyContainer
import com.ansh.joshtask.platform.DatabaseDriverFactory

fun MainViewController() = ComposeUIViewController { App() }

fun doInit(){
    val driver = DatabaseDriverFactory().createDriver()
    DependencyContainer.initialize(driver)
}