package com.cleanerx.app.main.ui.onboarding.welcome

import android.os.Bundle
import android.view.View
import androidx.core.view.isGone
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import com.cleanerx.app.R
import com.cleanerx.app.common.BuildConfigWrap
import com.cleanerx.app.common.EdgeToEdgeHelper
import com.cleanerx.app.common.pkgs.getPackageInfo2
import com.cleanerx.app.common.pkgs.toPkgId
import com.cleanerx.app.common.uix.Fragment3
import com.cleanerx.app.common.viewbinding.viewBinding
import com.cleanerx.app.databinding.OnboardingWelcomeFragmentBinding

@AndroidEntryPoint
class OnboardingWelcomeFragment : Fragment3(R.layout.onboarding_welcome_fragment) {

    override val vm: OnboardingWelcomeViewModel by viewModels()
    override val ui: OnboardingWelcomeFragmentBinding by viewBinding()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        EdgeToEdgeHelper(requireActivity()).apply {
            insetsPadding(ui.root, top = true, left = true, right = true, bottom = true)
        }

        ui.goAction.setOnClickListener {
            val legacySdm = requireContext().packageManager.getPackageInfo2("eu.thedarken.sdm".toPkgId(), 0)
            if (legacySdm != null) {
                OnboardingWelcomeFragmentDirections.actionOnboardingWelcomeFragmentToVersusSetupFragment()
                    .navigate()
            } else {
                OnboardingWelcomeFragmentDirections.actionOnboardingWelcomeFragmentToOnboardingPrivacyFragment()
                    .navigate()
            }
        }

        ui.betaHint.isGone = BuildConfigWrap.BUILD_TYPE == BuildConfigWrap.BuildType.RELEASE
        super.onViewCreated(view, savedInstanceState)
    }

}
