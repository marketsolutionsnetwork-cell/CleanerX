package com.cleanerx.app.deduplicator.ui.list

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.core.view.isInvisible
import androidx.fragment.app.viewModels
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.selection.SelectionTracker
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView.VERTICAL
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import com.cleanerx.app.R
import com.cleanerx.app.common.EdgeToEdgeHelper
import com.cleanerx.app.common.lists.differ.update
import com.cleanerx.app.common.lists.installListSelection
import com.cleanerx.app.common.lists.setupDefaults
import com.cleanerx.app.common.navigation.getQuantityString2
import com.cleanerx.app.common.navigation.getSpanCount
import com.cleanerx.app.common.previews.PreviewFragmentArgs
import com.cleanerx.app.common.ui.LayoutMode
import com.cleanerx.app.common.uix.Fragment3
import com.cleanerx.app.common.viewbinding.viewBinding
import com.cleanerx.app.databinding.DeduplicatorListFragmentBinding
import com.cleanerx.app.deduplicator.ui.PreviewDeletionDialog
import java.lang.Integer.max
import javax.inject.Inject

@AndroidEntryPoint
class DeduplicatorListFragment : Fragment3(R.layout.deduplicator_list_fragment) {

    override val vm: DeduplicatorListViewModel by viewModels()
    override val ui: DeduplicatorListFragmentBinding by viewBinding()

    @Inject lateinit var previewDialog: PreviewDeletionDialog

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
                    R.id.action_toggle_layout_mode -> {
                        vm.toggleLayoutMode()
                        true
                    }

                    else -> super.onOptionsItemSelected(it)
                }
            }
        }

        fun determineSpanCount(mode: LayoutMode): Int = when (mode) {
            LayoutMode.LINEAR -> getSpanCount()
            LayoutMode.GRID -> max(getSpanCount(widthDp = 144), 3)
        }

        val adapter = DeduplicatorListAdapter()
        ui.list.setupDefaults(
            adapter = adapter,
            layouter = GridLayoutManager(
                context,
                determineSpanCount(vm.layoutMode),
                VERTICAL,
                false,
            ),
            verticalDividers = false,
        )

        val selectionTracker = installListSelection(
            adapter = adapter,
            cabMenuRes = R.menu.menu_deduplicator_list_cab,
            onSelected = { tracker: SelectionTracker<String>, item: MenuItem, selected: List<DeduplicatorListAdapter.Item> ->
                when (item.itemId) {
                    R.id.action_delete_selected -> {
                        vm.delete(selected)
                        true
                    }

                    R.id.action_exclude_selected -> {
                        vm.exclude(selected)
                        tracker.clearSelection()
                        true
                    }

                    else -> false
                }
            }
        )

        vm.state.observe2(ui) { state ->
            list.isInvisible = state.progress != null
            loadingOverlay.setProgress(state.progress)

            if (state.progress == null) adapter.update(state.items)

            (list.layoutManager as GridLayoutManager).spanCount = determineSpanCount(state.layoutMode)

            toolbar.apply {
                subtitle = if (state.progress == null) {
                    getQuantityString2(com.cleanerx.app.common.R.plurals.result_x_items, state.items.size)
                } else {
                    null
                }
                menu.findItem(R.id.action_toggle_layout_mode).apply {
                    isVisible = state.progress == null
                    setIcon(
                        when (state.layoutMode) {
                            LayoutMode.LINEAR -> R.drawable.baseline_grid_view_24
                            LayoutMode.GRID -> R.drawable.baseline_list_alt_24
                        }
                    )
                }
            }
        }

        vm.events.observe2(ui) { event ->
            when (event) {
                is DeduplicatorListEvents.ConfirmDeletion -> previewDialog.show(
                    mode = PreviewDeletionDialog.Mode.Clusters(
                        clusters = event.items.map { it.cluster },
                        allowDeleteAll = event.allowDeleteAll
                    ),
                    onPositive = { deleteAll ->
                        vm.delete(event.items, confirmed = true, deleteAll = deleteAll)
                        selectionTracker.clearSelection()
                    },
                    onNegative = {

                    },
                    onNeutral = {
                        vm.showDetails(event.items.first().cluster.identifier)
                        selectionTracker.clearSelection()
                    },
                )


                is DeduplicatorListEvents.ConfirmDupeDeletion -> previewDialog.show(
                    mode = PreviewDeletionDialog.Mode.Duplicates(
                        duplicates = event.items.map { it.dupe },
                    ),
                    onPositive = { deleteAll ->
                        vm.delete(event.items, confirmed = true)
                        selectionTracker.clearSelection()
                    },
                    onNegative = {

                    },
                    onNeutral = {
                        vm.showDetails(event.items.first().cluster.identifier)
                        selectionTracker.clearSelection()
                    },
                )

                is DeduplicatorListEvents.ExclusionsCreated -> Snackbar
                    .make(
                        requireView(),
                        getQuantityString2(R.plurals.exclusion_x_new_exclusions, event.count),
                        Snackbar.LENGTH_LONG
                    )
                    .setAction(com.cleanerx.app.common.R.string.general_view_action) {
                        DeduplicatorListFragmentDirections.goToExclusions().navigate()
                    }
                    .show()

                is DeduplicatorListEvents.TaskResult -> Snackbar.make(
                    requireView(),
                    event.result.primaryInfo.get(requireContext()),
                    Snackbar.LENGTH_LONG
                ).show()

                is DeduplicatorListEvents.PreviewEvent -> {
                    findNavController().navigate(
                        resId = R.id.goToPreview,
                        args = PreviewFragmentArgs(options = event.options).toBundle()
                    )
                }
            }
        }

        super.onViewCreated(view, savedInstanceState)
    }
}
