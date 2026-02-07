package com.cleanerx.app.main.ui.areas

import android.os.Bundle
import android.view.View
import androidx.core.view.isGone
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import com.cleanerx.app.R
import com.cleanerx.app.common.EdgeToEdgeHelper
import com.cleanerx.app.common.WebpageTool
import com.cleanerx.app.common.lists.differ.update
import com.cleanerx.app.common.lists.setupDefaults
import com.cleanerx.app.common.progress.Progress
import com.cleanerx.app.common.uix.Fragment3
import com.cleanerx.app.common.viewbinding.viewBinding
import com.cleanerx.app.databinding.DataAreasFragmentBinding
import javax.inject.Inject

@AndroidEntryPoint
class DataAreasFragment : Fragment3(R.layout.data_areas_fragment) {

    override val vm: DataAreasViewModel by viewModels()
    override val ui: DataAreasFragmentBinding by viewBinding()
    @Inject lateinit var webpageTool: WebpageTool

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        EdgeToEdgeHelper(requireActivity()).apply {
            insetsPadding(ui.root, left = true, right = true)
            insetsPadding(ui.appbarlayout, top = true)
            insetsPadding(ui.list, bottom = true)
            insetsPadding(ui.loadingOverlay, bottom = true)
        }

        ui.toolbar.apply {
            setupWithNavController(findNavController())
            setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.menu_action_refresh -> {
                        vm.reloadDataAreas()
                        true
                    }

                    R.id.menu_action_info -> {
                        MaterialAlertDialogBuilder(requireContext()).apply {
                            setMessage(R.string.data_areas_description)
                            setNeutralButton(com.cleanerx.app.common.R.string.general_more_info_action) { _, _ ->
                                // TODO more direct link
                                webpageTool.open("https://github.com/marketsolutionsnetwork-cell/CleanerX/wiki")
                            }
                        }.show()
                        true
                    }

                    else -> false
                }
            }
        }

        val adapter = DataAreasAdapter()
        ui.list.setupDefaults(adapter)

        vm.items.observe2(ui) {
            adapter.update(it.areas)
            loadingOverlay.setProgress(if (it.areas == null) Progress.Data() else null)
            list.isGone = it.areas == null

            toolbar.menu?.findItem(R.id.menu_action_refresh)?.isVisible = it.allowReload
        }

        super.onViewCreated(view, savedInstanceState)
    }

}
