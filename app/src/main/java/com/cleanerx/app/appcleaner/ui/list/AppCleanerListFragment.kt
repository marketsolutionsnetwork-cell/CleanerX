package com.cleanerx.app.appcleaner.ui.list

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.core.view.isInvisible
import androidx.fragment.app.viewModels
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.selection.SelectionTracker
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import com.cleanerx.app.R
import com.cleanerx.app.common.EdgeToEdgeHelper
import com.cleanerx.app.common.getQuantityString2
import com.cleanerx.app.common.lists.differ.update
import com.cleanerx.app.common.lists.installListSelection
import com.cleanerx.app.common.lists.setupDefaults
import com.cleanerx.app.common.navigation.getQuantityString2
import com.cleanerx.app.common.navigation.getSpanCount
import com.cleanerx.app.common.uix.Fragment3
import com.cleanerx.app.common.viewbinding.viewBinding
import com.cleanerx.app.databinding.AppcleanerListFragmentBinding

@AndroidEntryPoint
class AppCleanerListFragment : Fragment3(R.layout.appcleaner_list_fragment) {

    override val vm: AppCleanerListViewModel by viewModels()
    override val ui: AppcleanerListFragmentBinding by viewBinding()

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
                    else -> super.onOptionsItemSelected(it)
                }
            }
        }

        val adapter = AppCleanerListAdapter()
        ui.list.setupDefaults(
            adapter,
            horizontalDividers = true,
            layouter = GridLayoutManager(context, getSpanCount(), GridLayoutManager.VERTICAL, false),
        )

        vm.state.observe2(ui) { state ->
            list.isInvisible = state.progress != null
            loadingOverlay.setProgress(state.progress)

            if (state.progress == null) adapter.update(state.items)

            toolbar.subtitle = if (state.progress == null) {
                getQuantityString2(com.cleanerx.app.common.R.plurals.result_x_items, state.items.size)
            } else {
                null
            }
        }

        val selectionTracker = installListSelection(
            adapter = adapter,
            cabMenuRes = R.menu.menu_appcleaner_list_cab,
            onSelected = { tracker: SelectionTracker<String>, item: MenuItem, selected: List<AppCleanerListAdapter.Item> ->
                when (item.itemId) {
                    R.id.action_exclude_selected -> {
                        vm.exclude(selected)
                        tracker.clearSelection()
                        true
                    }

                    R.id.action_delete_selected -> {
                        vm.delete(selected)
                        true
                    }

                    else -> false
                }
            }
        )

        vm.events.observe2(ui) { event ->
            when (event) {
                is AppCleanerListEvents.ConfirmDeletion -> MaterialAlertDialogBuilder(requireContext()).apply {
                    setTitle(com.cleanerx.app.common.R.string.general_delete_confirmation_title)
                    setMessage(
                        if (event.items.size == 1) {
                            getString(
                                R.string.appcleaner_delete_confirmation_message_x,
                                event.items.single().junk.label.get(context)
                            )
                        } else {
                            requireContext().getQuantityString2(
                                R.plurals.appcleaner_delete_confirmation_message_selected_x_items,
                                event.items.size,
                                event.items.size,
                            )
                        }
                    )
                    setPositiveButton(
                        if (event.items.size == 1) com.cleanerx.app.common.R.string.general_delete_action
                        else com.cleanerx.app.common.R.string.general_delete_selected_action
                    ) { _, _ ->
                        selectionTracker.clearSelection()
                        vm.delete(event.items, confirmed = true)
                    }
                    setNegativeButton(com.cleanerx.app.common.R.string.general_cancel_action) { _, _ -> }
                    if (event.items.size == 1) {
                        setNeutralButton(com.cleanerx.app.common.R.string.general_show_details_action) { _, _ ->
                            vm.showDetails(event.items.single())
                        }
                    }
                }.show()

                is AppCleanerListEvents.TaskResult -> Snackbar.make(
                    requireView(),
                    event.result.primaryInfo.get(requireContext()),
                    Snackbar.LENGTH_LONG
                ).show()

                is AppCleanerListEvents.ExclusionsCreated -> Snackbar
                    .make(
                        requireView(),
                        getQuantityString2(R.plurals.exclusion_x_new_exclusions, event.count),
                        Snackbar.LENGTH_LONG
                    )
                    .setAction(com.cleanerx.app.common.R.string.general_view_action) {
                        AppCleanerListFragmentDirections.goToExclusions().navigate()
                    }
                    .show()
            }
        }

        super.onViewCreated(view, savedInstanceState)
    }
}
