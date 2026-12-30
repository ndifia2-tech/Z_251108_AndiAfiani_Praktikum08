
package com.veltix.praktikum8

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var filmViewModel: FilmViewModel
    private lateinit var adapter: FilmAdapter
    private lateinit var progress: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var tvMemberSession: TextView

    private lateinit var btnLoad: Button
    private lateinit var btnNext: Button
    private lateinit var btnRegister: Button
    private lateinit var btnLogout: Button
    private lateinit var etSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var listFilm: ListView

    private val films = mutableListOf<Film>()
    private fun observeFilmViewModel() {

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                // Mengamati daftar film
                launch {
                    filmViewModel.films.collect { data ->
                        films.clear()
                        films.addAll(data)

                        adapter.submit(data)
                    }
                }

                // Mengamati proses loading
                launch {
                    filmViewModel.isLoading.collect { loading ->
                        progress.visibility = if (loading) {
                            View.VISIBLE
                        } else {
                            View.GONE
                        }

                        btnLoad.isEnabled = !loading
                    }
                }

                // Mengamati pesan error
                launch {
                    filmViewModel.error.collect { message ->
                        if (message != null) {
                            tvStatus.text = message
                        }
                    }
                }

                // Mengamati informasi halaman
                launch {
                    kotlinx.coroutines.flow.combine(
                        filmViewModel.offset,
                        filmViewModel.total,
                        filmViewModel.films
                    ) { currentOffset, total, data ->
                        Triple(currentOffset, total, data.size)
                    }.collect { (currentOffset, total, jumlahFilm) ->

                        if (total == 0 && jumlahFilm == 0) {
                            tvStatus.text = "Belum ada film"
                        } else {
                            val page = currentOffset / LIMIT + 1
                            val totalPages = (total + LIMIT - 1) / LIMIT

                            tvStatus.text =
                                "Halaman $page dari $totalPages | " +
                                        "Menampilkan $jumlahFilm dari $total film"
                        }
                    }
                }

                // Mengatur tombol halaman berikutnya
                launch {
                    kotlinx.coroutines.flow.combine(
                        filmViewModel.isLoading,
                        filmViewModel.endReached,
                        filmViewModel.offset,
                        filmViewModel.total
                    ) { loading, end, currentOffset, total ->
                        !loading && !end && currentOffset + LIMIT < total
                    }.collect { canNext ->
                        btnNext.isEnabled = canNext
                    }
                }
            }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Menghubungkan FilmViewModel
        filmViewModel = ViewModelProvider(this)[FilmViewModel::class.java]

        Log.d("MainActivity", "Halaman utama berhasil dibuka")
        // Mengambil data sesi Member
        val sessionManager = SessionManager(this)

        // Menghubungkan komponen XML
        tvMemberSession = findViewById(R.id.tvMemberSession)
        progress = findViewById(R.id.progress)
        tvStatus = findViewById(R.id.tvStatus)
        btnLoad = findViewById(R.id.btnLoad)
        btnNext = findViewById(R.id.btnNext)
        btnRegister = findViewById(R.id.btnRegister)
        btnLogout = findViewById(R.id.btnLogout)
        listFilm = findViewById(R.id.listFilm)

        // Menghubungkan komponen pencarian
        etSearch = findViewById(R.id.etSearch)
        btnSearch = findViewById(R.id.btnSearch)

        // Menampilkan nama Member
        val namaMember = sessionManager.getMemberName()

        tvMemberSession.text =
            "Member: ${namaMember ?: "Tidak diketahui"}"

        // Membuat adapter film
        adapter = FilmAdapter(this, films)
        listFilm.adapter = adapter

        observeFilmViewModel()

        // Klik daftar film untuk membuka detail
        listFilm.setOnItemClickListener { _, _, position, _ ->

            val intent = Intent(
                this,
                DetailActivity::class.java
            )

            intent.putExtra(
                DetailActivity.EXTRA_ID,
                films[position].id
            )

            startActivity(intent)
        }

        // Tombol muat ulang
        btnLoad.setOnClickListener {
            etSearch.text.clear()
            filmViewModel.loadAllFilms()
        }

        // Tombol pencarian film
        btnSearch.setOnClickListener {
            val kataKunci = etSearch.text.toString().trim()
            filmViewModel.search(kataKunci)
        }

// Tombol halaman berikutnya
        btnNext.setOnClickListener {
            filmViewModel.loadNextPage()
        }

        // Tombol registrasi Member
        btnRegister.setOnClickListener {
            val intent = Intent(
                this,
                RegisterActivity::class.java
            )
            startActivity(intent)
        }

        // Tombol Logout Member
        btnLogout.setOnClickListener {

            // Menghapus sesi Member
            sessionManager.clearSession()

            // Kembali ke halaman Login
            val intent = Intent(
                this,
                LoginActivity::class.java
            )

            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }

    }

    companion object {
        private const val LIMIT = 5
  }
}
