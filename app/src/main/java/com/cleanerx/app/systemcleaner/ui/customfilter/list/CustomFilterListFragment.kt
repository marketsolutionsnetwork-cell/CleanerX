package com.cleanerx.app.systemcleaner.ui.customfilter.list

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.setupWithNavController
import androidx.recyclerview.selection.SelectionTracker
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import com.cleanerx.app.R
import com.cleanerx.app.common.EdgeToEdgeHelper
import com.cleanerx.app.common.WebpageTool
import com.cleanerx.app.common.debug.logging.Logging.Priority.WARN
import com.cleanerx.app.common.debug.logging.log
import com.cleanerx.app.common.debug.logging.logTag
import com.cleanerx.app.common.error.asErrorDialogBuilder
import com.cleanerx.app.common.lists.differ.update
import com.cleanerx.app.common.lists.installListSelection
import com.cleanerx.app.common.lists.setupDefaults
import com.cleanerx.app.common.navigation.getQuantityString2
import com.cleanerx.app.common.uix.Fragment3
import com.cleanerx.app.common.viewbinding.viewBinding
import com.cleanerx.app.databinding.SystemcleanerCustomfilterListFragmentBinding
import com.cleanerx.app.systemcleaner.ui.customfilter.editor.CustomFilterEditorOptions
import javax.inject.Inject

@AndroidEntryPoint
class CustomFilterListFragment : Fragment3(R.layout.systemcleaner_customfilter_list_fragment) {

    override val vm: CustomFilterListViewModel by viewModels()
    override val ui: SystemcleanerCustomfilterListFragmentBinding by viewBinding()
    @Inject lateinit var webpageTool: WebpageTool

    private lateinit var importPickerLauncher: ActivityResultLauncher<Intent>
    private lateinit var exportPickerLauncher: ActivityResultLauncher<Intent>

    private var currentSnackbar: Snackbar? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        EdgeToEdgeHelper(requireActivity()).apply {
            insetsPadding(ui.root, left = true, right = true)
            insetsPadding(ui.appbarlayout, top = true)
            insetsPadding(ui.list, bottom = true)
            insetsPadding(ui.loadingOverlay, bottom = true)
            insetsPadding(ui.mainActionContainer, bottom = true)
        }

        importPickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode != Activity.RESULT_OK) {
                log(TAG, WARN) { "importPickerLauncher returned ${result.resultCode}: ${result.data}" }
                return@registerForActivityResult
            }

            val uriList = mutableListOf<Uri>()

            val clipData = result.data?.clipData
            if (clipData != null) {
                (0 until clipData.itemCount).forEach {
                    uriList.add(clipData.getItemAt(it).uri)
                }
            } else {
                result.data?.data?.let { uriList.add(it) }
            }

            vm.importFilter(uriList)
        }

        exportPickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode != Activity.RESULT_OK) {
                log(TAG, WARN) { "exportPickerLauncher returned ${result.resultCode}: ${result.data}" }
                return@registerForActivityResult
            }

            result.data?.data?.let { uri ->
                vm.performExport(uri)
            }
        }

        ui.toolbar.apply {
            setupWithNavController(findNavController())
            setOnMenuItemClickListener { menuItem ->
                currentSnackbar?.let {
                    it.dismiss()
                    currentSnackbar = null
                }
                when (menuItem.itemId) {
                    R.id.menu_action_help -> {
                        webpageTool.open("https://github.com/d4rken-org/sdmaid-se/wiki/SystemCleaner#custom-filter")
                        true
                    }

                    R.id.menu_action_import -> {
                        vm.importFilter()
                        true
                    }

                    else -> false
                }
            }
        }

        val adapter = CustomFilterListAdapter()
        ui.list.setupDefaults(adapter)
        installListSelection(
            adapter = adapter,
            cabMenuRes = R.menu.menu_systemcleaner_customfilter_list_cab,
            onPrepare = { tracker, _, menu ->
                menu.findItem(R.id.action_edit_selected)?.isVisible = tracker.selection.size() == 1
                currentSnackbar?.let {
                    it.dismiss()
                    currentSnackbar = null
                }
                true
            },
            onSelected = { tracker: SelectionTracker<String>, item: MenuItem, selected: List<CustomFilterListAdapter.Item> ->
                when (item.itemId) {
                    R.id.action_remove_selected -> {
                        vm.remove(selected)
                        tracker.clearSelection()
                        true
                    }

                    R.id.action_edit_selected -> {
                        vm.edit(selected.first())
                        tracker.clearSelection()
                        true
                    }

                    R.id.menu_action_export -> {
                        vm.exportFilter(selected)
                        tracker.clearSelection()
                        true
                    }

                    else -> false
                }
            },
            onChange = {
                ui.mainAction.isVisible = !it.hasSelection()
            }
        )

        vm.state.observe2(ui) { state ->
            mainAction.apply {
                isGone = state.isPro == null
                setOnClickListener {
                    if (state.isPro == true) {
                        CustomFilterListFragmentDirections.actionCustomFilterListFragmentToCustomFilterEditorFragment(
                            initial = CustomFilterEditorOptions(),
                            identifier = null,
                        ).navigate()
                    } else if (state.isPro == false) {
                        CustomFilterListFragmentDirections.goToUpgradeFragment().navigate()
                    }
                }
            }

            adapter.update(state.items)
            loadingOverlay.isVisible = state.loading
            emptyOverlay.isVisible = state.items.isEmpty() && !state.loading
        }

        vm.events.observe2 { event ->
            when (event) {
                is CustomFilterListEvents.UndoRemove -> Snackbar
                    .make(
                        requireView(),
                        getQuantityString2(
                            com.cleanerx.app.common.R.plurals.general_remove_success_x_items,
                            event.exclusions.size
                        ),
                        Snackbar.LENGTH_INDEFINITE
                    )
                    .setAction(com.cleanerx.app.common.R.string.general_undo_action) {
                        vm.restore(event.exclusions)
                    }
                    .also { currentSnackbar = it }
                    .show()

                is CustomFilterListEvents.ImportEvent -> {
                    importPickerLauncher.launch(event.intent)
                }

                is CustomFilterListEvents.ExportEvent -> {
                    exportPickerLauncher.launch(event.intent)
                }

                is CustomFilterListEvents.ExportFinished -> {
                    Snackbar
                        .make(
                            requireView(),
                            getQuantityString2(com.cleanerx.app.common.R.plurals.result_x_successful, event.files.size),
                            Snackbar.LENGTH_LONG
                        )
                        .setAction(com.cleanerx.app.common.R.string.general_view_action) {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(event.path.uri, event.path.type)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                startActivity(intent)
                            } catch (e: ActivityNotFoundException) {
                                e.asErrorDialogBuilder(requireActivity()).show()
                            }
                        }
                        .show()
                }
            }
        }

        super.onViewCreated(view, savedInstanceState)
    }

    companion object {
        private val TAG = logTag("SystemCleaner", "CustomFilter", "List")
    }
}
