package com.cleanerx.app.main.ui.onboarding.privacy

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import com.cleanerx.app.R
import com.cleanerx.app.common.EdgeToEdgeHelper
import com.cleanerx.app.common.setChecked2
import com.cleanerx.app.common.uix.Fragment3
import com.cleanerx.app.common.viewbinding.viewBinding
import com.cleanerx.app.databinding.OnboardingPrivacyFragmentBinding

@AndroidEntryPoint
class OnboardingPrivacyFragment : Fragment3(R.layout.onboarding_privacy_fragment) {

    override val vm: OnboardingPrivacyViewModel by viewModels()
    override val ui: OnboardingPrivacyFragmentBinding by viewBinding()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        EdgeToEdgeHelper(requireActivity()).apply {
            insetsPadding(ui.root, top = true, left = true, right = true, bottom = true)
        }

        ui.goAction.setOnClickListener {
            OnboardingPrivacyFragmentDirections.actionOnboardingPrivacyFragmentToOnboardingSetupFragment().navigate()
        }

        ui.privacyPolicyAction.setOnClickListener { vm.goPrivacyPolicy() }

        ui.motdContainer.setOnClickListener { vm.toggleMotd() }
        ui.updateContainer.setOnClickListener { vm.toggleUpdateCheck() }

        vm.state.observe2(ui) { state ->
            motdToggle.setChecked2(state.isMotdEnabled, false)
            updateToggle.setChecked2(state.isUpdateCheckEnabled, false)
            updateContainer.isVisible = state.isUpdateCheckSupported
        }

        super.onViewCreated(view, savedInstanceState)
    }

}
