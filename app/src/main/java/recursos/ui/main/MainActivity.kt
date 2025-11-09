package recursos.ui.main

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.recursos.R
import com.example.recursos.databinding.ActivityMainBinding
import recursos.data.model.Resource
import recursos.util.AuthManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import recursos.ui.auth.LoginActivity
import recursos.util.viewmodel.RecursosViewModel

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel = RecursosViewModel()
    private lateinit var adapter: ResourceAdapter
    private lateinit var authManager: AuthManager

    private var currentList: List<Resource> = emptyList()

    private val addEditLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val res = data?.getSerializableExtra("resource") as? Resource
            if (res != null) {
                // Distinguish create/update by presence of id
                if (res.id.isNullOrEmpty()) {
                    // create
                    viewModel.addResource(res) { ok ->
                        runOnUiThread {
                            if (ok) Toast.makeText(this, "Recurso creado", Toast.LENGTH_SHORT).show()
                            else Toast.makeText(this, "Error al crear", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    viewModel.updateResource(res.id!!, res) { ok ->
                        runOnUiThread {
                            if (ok) Toast.makeText(this, "Recurso actualizado", Toast.LENGTH_SHORT).show()
                            else Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        authManager = AuthManager(this)

        setSupportActionBar(binding.toolbar)

        adapter = ResourceAdapter(emptyList(),
            onEdit = { resource ->
                val i = Intent(this, AddEditResourceActivity::class.java)
                i.putExtra(AddEditResourceActivity.EXTRA_RESOURCE, resource)
                addEditLauncher.launch(i)
            },
            onDelete = { resource ->
                AlertDialog.Builder(this)
                    .setTitle("Eliminar")
                    .setMessage("¿Eliminar recurso \"${resource.title}\"?")
                    .setPositiveButton("Eliminar") { _, _ ->
                        viewModel.deleteResource(resource.id ?: "") { ok ->
                            runOnUiThread {
                                if (ok) Toast.makeText(this, "Eliminado", Toast.LENGTH_SHORT).show()
                                else Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            },
            onOpen = { resource ->
                // abrir enlace en navegador
                val i = Intent(Intent.ACTION_VIEW, Uri.parse(resource.link))
                startActivity(i)
            }
        )

        binding.rvResources.layoutManager = LinearLayoutManager(this)
        binding.rvResources.adapter = adapter

        setupFilterSpinner()
        setupSearch()

        binding.fabAdd.setOnClickListener {
            val i = Intent(this, AddEditResourceActivity::class.java)
            addEditLauncher.launch(i)
        }

        binding.swipe.setOnRefreshListener {
            viewModel.loadResources()
        }

        // Observers
        lifecycleScope.launch {
            viewModel.error.collectLatest { err ->
                err?.let {
                    runOnUiThread {
                        Toast.makeText(this@MainActivity, "Error: $it", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.resources.collectLatest { list ->
                currentList = list
                adapter.update(list)
                binding.swipe.isRefreshing = false
            }
        }

        viewModel.loadResources()
    }

    private fun setupFilterSpinner() {
        val types = arrayOf("Todos", "Libro", "Video", "Tutorial")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, types)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerFilter.adapter = spinnerAdapter
        binding.spinnerFilter.setSelection(0)
        binding.spinnerFilter.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                applyFilters(binding.searchView.query?.toString(), types[position])
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>) {}
        })
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener{
            override fun onQueryTextSubmit(query: String?): Boolean {
                applyFilters(query, binding.spinnerFilter.selectedItem.toString())
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                applyFilters(newText, binding.spinnerFilter.selectedItem.toString())
                return true
            }
        })
    }

    private fun applyFilters(query: String?, tipo: String?) {
        var list = currentList
        if (!query.isNullOrBlank()) {
            list = list.filter {
                it.title.contains(query, true) || it.id == query || it.type.contains(query, true)
            }
        }
        if (!tipo.isNullOrBlank() && tipo != "Todos") {
            list = list.filter { it.type.equals(tipo, true) }
        }
        adapter.update(list)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId) {
            R.id.action_logout -> {
                authManager.logout()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                return true
            }
            R.id.action_refresh -> {
                viewModel.loadResources()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }
}
