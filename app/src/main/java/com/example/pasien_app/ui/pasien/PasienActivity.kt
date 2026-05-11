package com.example.pasien_app.ui.pasien

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pasien_app.R
import com.example.pasien_app.databinding.ActivityPasienBinding
import com.example.pasien_app.model.Pasien
import com.example.pasien_app.ui.login.LoginActivity
import com.example.pasien_app.utils.SessionManager

class PasienActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPasienBinding
    private val viewModel: PasienViewModel by viewModels()
    private lateinit var session: SessionManager
    private lateinit var adapter: PasienAdapter
    private lateinit var addEditLauncher: androidx.activity.result.ActivityResultLauncher<Intent>
    private lateinit var detailLauncher: androidx.activity.result.ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPasienBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Data Pasien"

        setupActivityLaunchers()
        setupRecyclerView()
        setupObservers()
        setupSwipeRefresh()
        setupFab()

        // Load data pertama kali
        loadPasien()
    }

    private fun setupActivityLaunchers() {
        addEditLauncher = registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                loadPasien()
            }
        }

        detailLauncher = registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                loadPasien()
            }
        }
    }

    private fun setupFab() {
        binding.fabAddPasien.setOnClickListener {
            val intent = Intent(this, AddEditPasienActivity::class.java)
            addEditLauncher.launch(intent)
        }
    }

    private fun setupRecyclerView() {
        adapter = PasienAdapter(
            onItemClick = { pasien -> openDetail(pasien) }
        )
        binding.rvPasien.apply {
            layoutManager = LinearLayoutManager(this@PasienActivity)
            adapter = this@PasienActivity.adapter
            setHasFixedSize(true)
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            loadPasien()
        }
    }

    private fun loadPasien() {
        viewModel.fetchPasien(session.getBearerToken())
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) {
                binding.shimmerLayout.startShimmer()
                binding.shimmerLayout.visibility = View.VISIBLE
                binding.rvPasien.visibility = View.GONE
                binding.layoutEmpty.visibility = View.GONE
            } else {
                binding.shimmerLayout.stopShimmer()
                binding.shimmerLayout.visibility = View.GONE
                binding.swipeRefresh.isRefreshing = false
            }
        }

        viewModel.pasienList.observe(this) { list ->
            if (list.isNullOrEmpty()) {
                binding.layoutEmpty.visibility = View.VISIBLE
                binding.rvPasien.visibility = View.GONE
            } else {
                binding.layoutEmpty.visibility = View.GONE
                binding.rvPasien.visibility = View.VISIBLE
                adapter.submitList(list)
                binding.tvJumlahPasien.text = "${list.size} pasien ditemukan"
            }
        }

        viewModel.errorMessage.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
                if (it.contains("Unauthorized") || it.contains("401")) {
                    handleUnauthorized()
                }
            }
        }
    }

    private fun openDetail(pasien: Pasien) {
        val intent = Intent(this, DetailPasienActivity::class.java)
        intent.putExtra(DetailPasienActivity.EXTRA_PASIEN_ID, pasien.id)
        intent.putExtra(DetailPasienActivity.EXTRA_PASIEN_NAMA, pasien.getNamaDisplay())
        intent.putExtra(DetailPasienActivity.EXTRA_PASIEN_NO_RM, pasien.noRm ?: "-")
        intent.putExtra(DetailPasienActivity.EXTRA_PASIEN_JK, pasien.jenisKelamin ?: "-")
        intent.putExtra(DetailPasienActivity.EXTRA_PASIEN_ALAMAT, pasien.alamat ?: "-")
        intent.putExtra(DetailPasienActivity.EXTRA_PASIEN_NO_TELP, pasien.noTelp ?: "-")
        intent.putExtra(DetailPasienActivity.EXTRA_PASIEN_TGL_LAHIR, pasien.tanggalLahir ?: "-")
        intent.putExtra(DetailPasienActivity.EXTRA_PASIEN_EMAIL, pasien.email ?: "-")
        detailLauncher.launch(intent)
    }

    private fun handleUnauthorized() {
        AlertDialog.Builder(this)
            .setTitle("Sesi Berakhir")
            .setMessage("Sesi Anda telah berakhir. Silakan login kembali.")
            .setPositiveButton("Login") { _, _ -> logout() }
            .setCancelable(false)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_pasien, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_refresh -> {
                loadPasien()
                true
            }
            R.id.action_logout -> {
                showLogoutDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Keluar")
            .setMessage("Apakah Anda yakin ingin keluar?")
            .setPositiveButton("Ya") { _, _ -> logout() }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun logout() {
        session.clearSession()
        startActivity(Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}