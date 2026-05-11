package com.example.pasien_app.ui.pasien

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.pasien_app.databinding.ActivityDetailPasienBinding
import kotlinx.coroutines.launch

class DetailPasienActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailPasienBinding
    private lateinit var session: com.example.pasien_app.utils.SessionManager
    private lateinit var editLauncher: androidx.activity.result.ActivityResultLauncher<android.content.Intent>
    private var pasienId: Int = -1

    companion object {
        const val EXTRA_PASIEN_ID = "extra_pasien_id"
        const val EXTRA_PASIEN_NAMA = "extra_pasien_nama"
        const val EXTRA_PASIEN_NO_RM = "extra_pasien_no_rm"
        const val EXTRA_PASIEN_JK = "extra_pasien_jk"
        const val EXTRA_PASIEN_ALAMAT = "extra_pasien_alamat"
        const val EXTRA_PASIEN_NO_TELP = "extra_pasien_no_telp"
        const val EXTRA_PASIEN_TGL_LAHIR = "extra_pasien_tgl_lahir"
        const val EXTRA_PASIEN_EMAIL = "extra_pasien_email"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailPasienBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = com.example.pasien_app.utils.SessionManager(this)
        pasienId = intent.getIntExtra(EXTRA_PASIEN_ID, -1)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Detail Pasien"
            setDisplayHomeAsUpEnabled(true)
        }

        setupEditLauncher()
        loadData()
    }

    private fun setupEditLauncher() {
        editLauncher = registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                setResult(RESULT_OK)
                finish()
            }
        }
    }

    private fun loadData() {
        val nama = intent.getStringExtra(EXTRA_PASIEN_NAMA) ?: "-"
        val noRm = intent.getStringExtra(EXTRA_PASIEN_NO_RM) ?: "-"
        val jk = intent.getStringExtra(EXTRA_PASIEN_JK) ?: "-"
        val alamat = intent.getStringExtra(EXTRA_PASIEN_ALAMAT) ?: "-"
        val noTelp = intent.getStringExtra(EXTRA_PASIEN_NO_TELP) ?: "-"
        val tglLahir = intent.getStringExtra(EXTRA_PASIEN_TGL_LAHIR) ?: "-"
        val email = intent.getStringExtra(EXTRA_PASIEN_EMAIL) ?: "-"

        val inisial = nama.split(" ")
            .take(2)
            .joinToString("") { it.firstOrNull()?.uppercase() ?: "" }

        binding.apply {
            tvInisialDetail.text = inisial.ifEmpty { "?" }
            tvNamaDetail.text = nama
            tvNoRmDetail.text = noRm

            tvNamaValue.text = nama
            tvNoRmValue.text = noRm
            tvJkValue.text = when (jk.lowercase()) {
                "l", "laki-laki" -> "Laki-laki"
                "p", "perempuan" -> "Perempuan"
                else -> jk
            }
            tvTglLahirValue.text = tglLahir
            tvAlamatValue.text = alamat
            tvNoTelpValue.text = noTelp
            tvEmailValue.text = email
        }
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu): Boolean {
        menuInflater.inflate(com.example.pasien_app.R.menu.menu_detail_pasien, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            com.example.pasien_app.R.id.action_edit -> {
                openEdit()
                true
            }
            com.example.pasien_app.R.id.action_delete -> {
                confirmDelete()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun openEdit() {
        if (pasienId <= 0) return

        val intent = android.content.Intent(this, AddEditPasienActivity::class.java).apply {
            putExtra(AddEditPasienActivity.EXTRA_IS_EDIT, true)
            putExtra(AddEditPasienActivity.EXTRA_PASIEN_ID, pasienId)
            putExtra(AddEditPasienActivity.EXTRA_PASIEN_NAMA, intent.getStringExtra(EXTRA_PASIEN_NAMA))
            putExtra(AddEditPasienActivity.EXTRA_PASIEN_JK, intent.getStringExtra(EXTRA_PASIEN_JK))
            putExtra(AddEditPasienActivity.EXTRA_PASIEN_TGL_LAHIR, intent.getStringExtra(EXTRA_PASIEN_TGL_LAHIR))
            putExtra(AddEditPasienActivity.EXTRA_PASIEN_ALAMAT, intent.getStringExtra(EXTRA_PASIEN_ALAMAT))
            putExtra(AddEditPasienActivity.EXTRA_PASIEN_NO_TELP, intent.getStringExtra(EXTRA_PASIEN_NO_TELP))
        }
        editLauncher.launch(intent)
    }

    private fun confirmDelete() {
        if (pasienId <= 0) return

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Hapus Pasien")
            .setMessage("Apakah Anda yakin ingin menghapus pasien ini?")
            .setPositiveButton("Hapus") { _, _ -> deletePasien() }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deletePasien() {
        if (pasienId <= 0) return

        lifecycleScope.launch {
            try {
                val response = com.example.pasien_app.api.RetrofitClient.instance.deletePasien(
                    session.getBearerToken(),
                    pasienId
                )
                if (response.isSuccessful) {
                    android.widget.Toast.makeText(
                        this@DetailPasienActivity,
                        "Pasien berhasil dihapus",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    android.widget.Toast.makeText(
                        this@DetailPasienActivity,
                        "Gagal menghapus (kode: ${response.code()})",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                android.widget.Toast.makeText(
                    this@DetailPasienActivity,
                    "Error: ${e.localizedMessage}",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}