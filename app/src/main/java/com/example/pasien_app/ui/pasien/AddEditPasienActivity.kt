package com.example.pasien_app.ui.pasien

import android.app.Activity
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.pasien_app.R
import com.example.pasien_app.databinding.ActivityAddEditPasienBinding
import com.example.pasien_app.model.PasienRequest
import com.example.pasien_app.utils.SessionManager
import java.util.*

class AddEditPasienActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditPasienBinding
    private val viewModel: AddEditPasienViewModel by viewModels()
    private lateinit var session: SessionManager

    private var pasienId: Int? = null
    private var isEditMode: Boolean = false
    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditPasienBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        isEditMode = intent.getBooleanExtra(EXTRA_IS_EDIT, false)
        pasienId = intent.getIntExtra(EXTRA_PASIEN_ID, -1).takeIf { it > 0 }

        setupToolbar()
        setupGenderSpinner()
        setupDatePicker()
        bindFormIfEdit()
        setupObservers()
        setupActions()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = if (isEditMode) "Edit Pasien" else "Tambah Pasien"
            setDisplayHomeAsUpEnabled(true)
        }
    }

    private fun setupGenderSpinner() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            resources.getStringArray(R.array.gender_options)
        )
        binding.etJenisKelamin.setAdapter(adapter)
    }

    private fun setupDatePicker() {
        binding.etTglLahir.setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(Calendar.YEAR, year)
                    calendar.set(Calendar.MONTH, month)
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                    val dateString = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                    binding.etTglLahir.setText(dateString)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun bindFormIfEdit() {
        if (!isEditMode) return

        binding.etNama.setText(intent.getStringExtra(EXTRA_PASIEN_NAMA) ?: "")
        binding.etTglLahir.setText(intent.getStringExtra(EXTRA_PASIEN_TGL_LAHIR) ?: "")
        binding.etAlamat.setText(intent.getStringExtra(EXTRA_PASIEN_ALAMAT) ?: "")
        binding.etNoTelp.setText(intent.getStringExtra(EXTRA_PASIEN_NO_TELP) ?: "")

        val gender = (intent.getStringExtra(EXTRA_PASIEN_JK) ?: "").lowercase()
        val display = when (gender) {
            "l", "laki-laki" -> "Laki-laki"
            "p", "perempuan" -> "Perempuan"
            else -> "Laki-laki"
        }
        binding.etJenisKelamin.setText(display, false)
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSimpan.isEnabled = !isLoading
            binding.btnSimpan.text = if (isLoading) "" else "SIMPAN DATA"
        }

        viewModel.successMessage.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                setResult(Activity.RESULT_OK)
                finish()
            }
        }

        viewModel.errorMessage.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupActions() {
        binding.btnSimpan.setOnClickListener {
            submitForm()
        }
    }

    private fun submitForm() {
        val nama = binding.etNama.text.toString().trim()
        val tglLahir = binding.etTglLahir.text.toString().trim()
        val alamat = binding.etAlamat.text.toString().trim()
        val noTelp = binding.etNoTelp.text.toString().trim()
        val jenisKelamin = when (binding.etJenisKelamin.text.toString().trim()) {
            "Perempuan" -> "P"
            else -> "L"
        }

        if (!validateInput(nama, tglLahir, alamat, noTelp, jenisKelamin)) return

        val request = PasienRequest(
            nama = nama,
            tanggalLahir = tglLahir,
            jenisKelamin = jenisKelamin,
            alamat = alamat,
            noTelepon = noTelp
        )

        val token = session.getBearerToken()
        if (isEditMode && pasienId != null) {
            viewModel.updatePasien(token, pasienId!!, request)
        } else {
            viewModel.createPasien(token, request)
        }
    }

    private fun validateInput(
        nama: String,
        tglLahir: String,
        alamat: String,
        noTelp: String,
        gender: String
    ): Boolean {
        var isValid = true

        if (nama.isEmpty()) {
            binding.tilNama.error = "Nama wajib diisi"
            isValid = false
        } else {
            binding.tilNama.error = null
        }

        if (tglLahir.isEmpty()) {
            binding.tilTglLahir.error = "Tanggal lahir wajib diisi"
            isValid = false
        } else {
            binding.tilTglLahir.error = null
        }

        if (gender.isEmpty()) {
            binding.tilJenisKelamin.error = "Jenis kelamin wajib dipilih"
            isValid = false
        } else {
            binding.tilJenisKelamin.error = null
        }

        if (alamat.isEmpty()) {
            binding.tilAlamat.error = "Alamat wajib diisi"
            isValid = false
        } else {
            binding.tilAlamat.error = null
        }

        if (noTelp.isEmpty()) {
            binding.tilNoTelp.error = "No. telepon wajib diisi"
            isValid = false
        } else {
            binding.tilNoTelp.error = null
        }

        return isValid
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    companion object {
        const val EXTRA_IS_EDIT = "extra_is_edit"
        const val EXTRA_PASIEN_ID = "extra_pasien_id"
        const val EXTRA_PASIEN_NAMA = "extra_pasien_nama"
        const val EXTRA_PASIEN_JK = "extra_pasien_jk"
        const val EXTRA_PASIEN_TGL_LAHIR = "extra_pasien_tgl_lahir"
        const val EXTRA_PASIEN_ALAMAT = "extra_pasien_alamat"
        const val EXTRA_PASIEN_NO_TELP = "extra_pasien_no_telp"
    }
}
