package com.cleanerx.app.corpsefinder.ui.details.corpse

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.fragment.app.viewModels
import androidx.recyclerview.selection.SelectionTracker
import androidx.viewpager.widget.ViewPager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import com.cleanerx.app.R
import com.cleanerx.app.common.EdgeToEdgeHelper
import com.cleanerx.app.common.lists.ViewHolderBasedDivider
import com.cleanerx.app.common.lists.differ.update
import com.cleanerx.app.common.lists.installListSelection
import com.cleanerx.app.common.lists.setupDefaults
import com.cleanerx.app.common.uix.Fragment3
import com.cleanerx.app.common.viewbinding.viewBinding
import com.cleanerx.app.corpsefinder.ui.details.corpse.elements.CorpseElementFileVH
import com.cleanerx.app.corpsefinder.ui.details.corpse.elements.CorpseElementHeaderVH
import com.cleanerx.app.databinding.CorpsefinderCorpseFragmentBinding

@AndroidEntryPoint
class CorpseFragment : Fragment3(R.layout.corpsefinder_corpse_fragment) {

    override val vm: CorpseViewModel by viewModels()
    override val ui: CorpsefinderCorpseFragmentBinding by viewBinding()

    private var selectionTracker: SelectionTracker<String>? = null

    private val pageChangeListener: ViewPager.OnPageChangeListener = object : ViewPager.OnPageChangeListener {
        override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {}

        override fun onPageSelected(position: Int) {
            selectionTracker?.clearSelection()
        }

        override fun onPageScrollStateChanged(state: Int) {}

    }

    private val parentPager: ViewPager
        get() = requireParentFragment().requireView().findViewById(R.id.viewpager)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        EdgeToEdgeHelper(requireActivity()).apply {
            insetsPadding(ui.root, left = true, right = true)
            insetsPadding(ui.list, bottom = true)
        }

        val adapter = CorpseElementsAdapter()
        ui.list.apply {
            setupDefaults(adapter, verticalDividers = false)
            val divDec = ViewHolderBasedDivider(requireContext()) { _, cur, _ ->
                cur !is CorpseElementHeaderVH
            }
            addItemDecoration(divDec)
        }

        selectionTracker = installListSelection(
            adapter = adapter,
            cabMenuRes = R.menu.menu_corpsefinder_corpse_cab,
            toolbar = requireParentFragment().requireView().findViewById(R.id.toolbar),
            onSelected = { tracker: SelectionTracker<String>, item: MenuItem, selected: List<CorpseElementsAdapter.Item> ->
                when (item.itemId) {
                    R.id.action_delete_selected -> {
                        vm.delete(selected)
                        true
                    }

                    else -> false
                }
            }
        )

        parentPager.addOnPageChangeListener(pageChangeListener)

        vm.state.observe2(ui) { state ->
            if (state.progress == null) adapter.update(state.elements)
        }

        vm.events.observe2(ui) { event ->
            when (event) {
                is CorpseEvents.ConfirmDeletion -> MaterialAlertDialogBuilder(requireContext()).apply {
                    setTitle(com.cleanerx.app.common.R.string.general_delete_confirmation_title)
                    setMessage(
                        when {
                            event.items.singleOrNull() is CorpseElementHeaderVH.Item -> getString(
                                com.cleanerx.app.common.R.string.general_delete_confirmation_message_x,
                                (event.items.singleOrNull() as CorpseElementHeaderVH.Item)
                                    .corpse.lookup.userReadableName.get(requireContext()),
                            )

                            event.items.singleOrNull() is CorpseElementFileVH.Item -> getString(
                                com.cleanerx.app.common.R.string.general_delete_confirmation_message_x,
                                (event.items.singleOrNull() as CorpseElementFileVH.Item)
                                    .lookup.userReadablePath.get(requireContext()),
                            )

                            else -> getString(
                                com.cleanerx.app.common.R.string.general_delete_confirmation_message_selected_x_items,
                                event.items.size
                            )
                        }
                    )
                    setPositiveButton(com.cleanerx.app.common.R.string.general_delete_action) { _, _ ->
                        vm.delete(event.items, confirmed = true)
                        selectionTracker?.clearSelection()
                    }
                    setNegativeButton(com.cleanerx.app.common.R.string.general_cancel_action) { _, _ -> }
                }.show()
            }
        }

        super.onViewCreated(view, savedInstanceState)
    }

    override fun onDestroyView() {
        parentPager.removeOnPageChangeListener(pageChangeListener)
        super.onDestroyView()
    }
}
