package com.cleanerx.app.scheduler.ui.manager

import android.content.ActivityNotFoundException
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
import com.cleanerx.app.common.debug.Bugs
import com.cleanerx.app.common.error.asErrorDialogBuilder
import com.cleanerx.app.common.lists.differ.update
import com.cleanerx.app.common.lists.setupDefaults
import com.cleanerx.app.common.uix.Fragment3
import com.cleanerx.app.common.viewbinding.viewBinding
import com.cleanerx.app.databinding.SchedulerCommandsEditDialogBinding
import com.cleanerx.app.databinding.SchedulerManagerFragmentBinding
import javax.inject.Inject

@AndroidEntryPoint
class SchedulerManagerFragment : Fragment3(R.layout.scheduler_manager_fragment) {

    override val vm: SchedulerManagerViewModel by viewModels()
    override val ui: SchedulerManagerFragmentBinding by viewBinding()
    @Inject lateinit var webpageTool: WebpageTool

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        EdgeToEdgeHelper(requireActivity()).apply {
            insetsPadding(ui.root, left = true, right = true)
            insetsPadding(ui.appbarlayout, top = true)
            insetsPadding(ui.list, bottom = true)
            insetsPadding(ui.loadingOverlay, bottom = true)
            insetsPadding(ui.mainActionContainer, bottom = true)
        }

        ui.toolbar.apply {
            setupWithNavController(findNavController())
            setOnMenuItemClickListener {
                when (it.itemId) {
                    R.id.menu_action_info -> {
                        webpageTool.open("https://github.com/marketsolutionsnetwork-cell/CleanerX/wiki/Scheduler")
                        true
                    }

                    R.id.menu_debug_schedule -> {
                        vm.debugSchedule()
                        true
                    }

                    else -> false
                }
            }
            menu?.findItem(R.id.menu_debug_schedule)?.isVisible = Bugs.isDebug
        }

        ui.mainAction.setOnClickListener { vm.createNew() }

        val adapter = SchedulerAdapter()
        ui.list.setupDefaults(adapter, verticalDividers = false)

        vm.items.observe2(ui) {
            adapter.update(it.listItems)
            loadingOverlay.isGone = it.listItems != null
            list.isGone = it.listItems == null
        }

        vm.events.observe2(ui) { event ->
            when (event) {
                is SchedulerManagerEvents.FinalCommandsEdit -> {
                    MaterialAlertDialogBuilder(requireContext()).apply {
                        val binding = SchedulerCommandsEditDialogBinding.inflate(layoutInflater, null, false)
                        binding.commandInput.setText(event.schedule.commandsAfterSchedule.joinToString("\n"))
                        setView(binding.root)

                        setTitle(R.string.scheduler_commands_after_schedule_label)
                        setMessage(R.string.scheduler_commands_after_schedule_desc)
                        setPositiveButton(com.cleanerx.app.common.R.string.general_save_action) { _, _ ->
                            val cmdsRaw = binding.commandInput.text?.toString() ?: ""
                            vm.updateCommandsAfterSchedule(event.schedule.id, cmdsRaw)
                        }
                        setNegativeButton(com.cleanerx.app.common.R.string.general_cancel_action) { _, _ -> }
                    }.show()
                }

                is SchedulerManagerEvents.ShowBatteryOptimizationSettings -> {
                    try {
                        startActivity(event.intent)
                    } catch (e: ActivityNotFoundException) {
                        e.asErrorDialogBuilder(requireActivity()).show()
                    }
                }
            }
        }

        super.onViewCreated(view, savedInstanceState)
    }

}
