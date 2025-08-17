package com.cleanerx.app.common.trash

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.cleanerx.app.common.trash.adapter.TrashAdapter
import com.cleanerx.app.common.trash.databinding.ActivityTrashBinding
import com.cleanerx.app.common.trash.db.TrashDatabaseSingleton

class TrashActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrashBinding

    private lateinit var adapter: TrashAdapter
    private lateinit var viewModel: TrashViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val recycler = binding.recycler
        val swipeRefresh = binding.swipeRefresh
        val btnEmptyNow = binding.btnEmptyNow
        val emptyView = binding.emptyView

        // Obtain DB and TrashManager (use DI if you have it)
        val db = TrashDatabaseSingleton.getInstance(applicationContext)
        val manager = TrashManagerImpl(applicationContext, db)

        viewModel = ViewModelProvider(this, TrashViewModelFactory(application, db, manager)).get(TrashViewModel::class.java)

        adapter = TrashAdapter(
            onRestore = { entry ->
                viewModel.restore(entry) { ok ->
                    runOnUiThread {
                        Toast.makeText(this, if (ok) "Restored" else "Restore failed", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onDelete = { entry ->
                viewModel.delete(entry) { ok ->
                    runOnUiThread {
                        Toast.makeText(this, if (ok) "Deleted" else "Delete failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        swipeRefresh.setOnRefreshListener {
            viewModel.load()
            swipeRefresh.isRefreshing = false
        }

        btnEmptyNow.setOnClickListener {
            viewModel.emptyAll { ok ->
                runOnUiThread {
                    Toast.makeText(this, if (ok) "Trash emptied" else "Failed to empty", Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.entries.observe(this) { list ->
            adapter.submitList(list)
            emptyView.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }

        // initial load
        viewModel.load()
    }
}
