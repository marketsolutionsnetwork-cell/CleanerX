package com.cleanerx.app.main.ui

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import com.cleanerx.app.R
import com.cleanerx.app.common.debug.Bugs
import com.cleanerx.app.common.debug.logging.Logging.Priority.VERBOSE
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.recorder.core.RecorderModule
import com.cleanerx.app.common.error.asErrorDialogBuilder
import com.cleanerx.app.common.navigation.findNavController
import com.cleanerx.app.common.theming.Theming
import com.cleanerx.app.common.uix.Activity2
import com.cleanerx.app.common.upgrade.ui.UpgradeViewModel
import com.cleanerx.app.databinding.MainActivityBinding
import com.cleanerx.app.main.core.CurriculumVitae
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : Activity2() {

    private val vm: MainViewModel by viewModels()
    private lateinit var ui: MainActivityBinding

    val vm1: UpgradeViewModel by viewModels()

    @Suppress("unused")
    private val navController by lazy { supportFragmentManager.findNavController(R.id.nav_host) }

    @Inject lateinit var curriculumVitae: CurriculumVitae
    @Inject lateinit var theming: Theming

    var showSplashScreen = true

    @Inject lateinit var recorderModule: RecorderModule

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val splashScreen = installSplashScreen()
        enableEdgeToEdge()
        theming.notifySplashScreenDone(this)
        splashScreen.setKeepOnScreenCondition { showSplashScreen && savedInstanceState == null }

        ui = MainActivityBinding.inflate(layoutInflater)
        setContentView(ui.root)

        vm1.goGithubSponsors()

        curriculumVitae.updateAppOpened()

        vm.readyState.observe2 { showSplashScreen = false }

        vm.keepScreenOn.observe2 { keepOn ->
            if (keepOn) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }

        navController.addOnDestinationChangedListener { _, destination, bundle ->
            Bugs.leaveBreadCrumb("Navigated to $destination with args $bundle")
        }

        vm.errorEvents.observe2 {
            log(tag, VERBOSE) { "Error event: $it" }
            it.asErrorDialogBuilder(this).show()
        }
    }

    override fun onResume() {
        super.onResume()
        vm.checkUpgrades()
        vm.checkErrors()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(B_KEY_SPLASH, showSplashScreen)
        super.onSaveInstanceState(outState)
    }

    companion object {
        private const val B_KEY_SPLASH = "showSplashScreen"
    }
}
