package com.cleanerx.app.analyzer.ui.storage.content

import android.content.ActivityNotFoundException
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.OnBackPressedCallback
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
import com.cleanerx.app.common.ByteFormatter
import com.cleanerx.app.common.EdgeToEdgeHelper
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.error.asErrorDialogBuilder
import com.cleanerx.app.common.lists.differ.update
import com.cleanerx.app.common.lists.installListSelection
import com.cleanerx.app.common.lists.setupDefaults
import com.cleanerx.app.common.navigation.getQuantityString2
import com.cleanerx.app.common.navigation.getSpanCount
import com.cleanerx.app.common.uix.Fragment3
import com.cleanerx.app.common.viewbinding.viewBinding
import com.cleanerx.app.databinding.AnalyzerContentFragmentBinding

@AndroidEntryPoint
class ContentFragment : Fragment3(R.layout.analyzer_content_fragment) {

    override val vm: ContentViewModel by viewModels()
    override val ui: AnalyzerContentFragmentBinding by viewBinding()

    private val onBackPressedcallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            vm.onNavigateBack()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressedcallback)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        EdgeToEdgeHelper(requireActivity()).apply {
            insetsPadding(ui.root, left = true, right = true)
            insetsPadding(ui.appbarlayout, top = true)
            insetsPadding(ui.list, bottom = true)
            insetsPadding(ui.loadingOverlay, top = true, bottom = true)
        }

        ui.toolbar.apply {
            setupWithNavController(findNavController())
            setNavigationOnClickListener { vm.onNavigateBack() }
            setOnMenuItemClickListener {
                when (it.itemId) {
                    else -> false
                }
            }

        }

        val adapter = ContentAdapter()
        ui.list.setupDefaults(
            adapter,
            horizontalDividers = true,
            layouter = GridLayoutManager(context, getSpanCount(), GridLayoutManager.VERTICAL, false),
        )

        installListSelection(
            adapter = adapter,
            cabMenuRes = R.menu.menu_analyzer_content_list_cab,
            onPrepare = { tracker, mode, menu ->
                val selectedItems = tracker.selection.map { key -> adapter.data.first { it.itemSelectionKey == key } }
                val hasInaccessible = selectedItems.any { it !is ContentItemVH.Item || it.content.inaccessible }
                menu.findItem(R.id.action_delete_selected)?.isVisible = !hasInaccessible
                menu.findItem(R.id.action_create_filter_selected)?.isVisible = !hasInaccessible
                true
            },
            onSelected = { tracker: SelectionTracker<String>, item: MenuItem, selected: List<ContentAdapter.Item> ->
                when (item.itemId) {
                    R.id.action_exclude_selected -> {
                        vm.exclude(selected)
                        tracker.clearSelection()
                        true
                    }

                    R.id.action_delete_selected -> {
                        MaterialAlertDialogBuilder(requireContext()).apply {
                            setTitle(com.cleanerx.app.common.R.string.general_delete_confirmation_title)
                            setMessage(
                                getString(
                                    com.cleanerx.app.common.R.string.general_delete_confirmation_message_selected_x_items,
                                    selected.size,
                                )
                            )
                            setPositiveButton(com.cleanerx.app.common.R.string.general_delete_action) { _, _ ->
                                vm.delete(selected)
                                tracker.clearSelection()
                            }
                            setNegativeButton(com.cleanerx.app.common.R.string.general_cancel_action) { _, _ -> }
                        }.show()
                        true
                    }

                    R.id.action_create_filter_selected -> {
                        vm.createFilter(selected)
                        tracker.clearSelection()
                        true
                    }

                    else -> false
                }
            }
        )

        vm.state.observe2(ui) { state ->
            toolbar.title = state.title?.get(requireContext())
            toolbar.subtitle = state.subtitle?.get(requireContext())

            loadingOverlay.setProgress(state.progress)
            if (state.progress == null) adapter.update(state.items)
            list.isInvisible = state.progress != null
        }

        vm.events.observe2 { event ->
            when (event) {
                is ContentItemEvents.ShowNoAccessHint -> Snackbar.make(
                    requireView(),
                    R.string.analyzer_content_access_opaque,
                    Snackbar.LENGTH_SHORT
                ).show()

                is ContentItemEvents.ExclusionsCreated -> Snackbar
                    .make(
                        requireView(),
                        getQuantityString2(R.plurals.exclusion_x_new_exclusions, event.items.size),
                        Snackbar.LENGTH_LONG
                    )
                    .setAction(com.cleanerx.app.common.R.string.general_view_action) {
                        if (event.items.size == 1) {
                            vm.openExclusion(event.items.single())
                        } else {
                            ContentFragmentDirections.goToExclusions().navigate()
                        }
                    }
                    .show()

                is ContentItemEvents.ContentDeleted -> Snackbar.make(
                    requireView(),
                    run {
                        val itemText = getQuantityString2(
                            com.cleanerx.app.common.R.plurals.general_delete_success_deleted_x,
                            event.count,
                        )
                        val spaceText = run {
                            val (spaceFormatted, spaceQuantity) = ByteFormatter.formatSize(
                                requireContext(),
                                event.freedSpace
                            )
                            getQuantityString2(
                                com.cleanerx.app.common.R.plurals.general_result_x_space_freed,
                                spaceQuantity,
                                spaceFormatted,
                            )
                        }
                        "$itemText $spaceText"
                    },
                    Snackbar.LENGTH_LONG
                ).show()

                is ContentItemEvents.OpenContent -> {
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

    companion object {
        private val TAG = logTag("Analyzer", "Content", "Fragment")
    }
}
