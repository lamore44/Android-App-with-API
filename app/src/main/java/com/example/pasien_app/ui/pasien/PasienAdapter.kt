package com.example.pasien_app.ui.pasien

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pasien_app.databinding.ItemPasienBinding
import com.example.pasien_app.model.Pasien

class PasienAdapter(
    private val onItemClick: (Pasien) -> Unit
) : ListAdapter<Pasien, PasienAdapter.PasienViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PasienViewHolder {
        val binding = ItemPasienBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PasienViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PasienViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PasienViewHolder(
        private val binding: ItemPasienBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(pasien: Pasien) {
            val nama = pasien.getNamaDisplay()

            binding.apply {
                tvNamaPasien.text = nama
                tvTanggalLahir.text = pasien.tanggalLahir ?: "-"
                tvJenisKelamin.text = pasien.jenisKelamin?.let {
                    if (it.lowercase() == "l" || it.lowercase() == "laki-laki") "Laki-laki"
                    else if (it.lowercase() == "p" || it.lowercase() == "perempuan") "Perempuan"
                    else it
                } ?: "-"
                tvAlamat.text = pasien.alamat ?: "-"
                tvNoTelepon.text = pasien.noTelp ?: "-"

                // Inisial avatar
                val inisial = nama.split(" ")
                    .take(2)
                    .joinToString("") { it.firstOrNull()?.uppercase() ?: "" }
                tvInisial.text = inisial.ifEmpty { "?" }

                // Warna avatar berdasarkan index
                val colors = listOf(
                    0xFF1976D2.toInt(), // blue
                    0xFF388E3C.toInt(), // green
                    0xFFF57C00.toInt(), // orange
                    0xFF7B1FA2.toInt(), // purple
                    0xFFD32F2F.toInt(), // red
                    0xFF0097A7.toInt(), // teal
                )
                val colorIndex = (bindingAdapterPosition % colors.size).coerceAtLeast(0)
                cvInisial.setCardBackgroundColor(colors[colorIndex])

                root.setOnClickListener { onItemClick(pasien) }
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Pasien>() {
            override fun areItemsTheSame(oldItem: Pasien, newItem: Pasien) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Pasien, newItem: Pasien) =
                oldItem == newItem
        }
    }
}