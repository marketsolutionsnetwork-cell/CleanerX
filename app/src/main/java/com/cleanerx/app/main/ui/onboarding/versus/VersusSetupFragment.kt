package com.cleanerx.app.main.ui.onboarding.versus

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import com.cleanerx.app.R
import com.cleanerx.app.common.EdgeToEdgeHelper
import com.cleanerx.app.common.uix.Fragment3
import com.cleanerx.app.common.viewbinding.viewBinding
import com.cleanerx.app.databinding.OnboardingVersusFragmentBinding

@AndroidEntryPoint
class VersusSetupFragment : Fragment3(R.layout.onboarding_versus_fragment) {

    override val vm: VersusSetupViewModel by viewModels()
    override val ui: OnboardingVersusFragmentBinding by viewBinding()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        EdgeToEdgeHelper(requireActivity()).apply {
            insetsPadding(ui.root, top = true, left = true, right = true, bottom = true)
        }

        ui.goAction.setOnClickListener {
            VersusSetupFragmentDirections.actionVersusSetupFragmentToOnboardingPrivacyFragment().navigate()
        }
        super.onViewCreated(view, savedInstanceState)
    }

}
