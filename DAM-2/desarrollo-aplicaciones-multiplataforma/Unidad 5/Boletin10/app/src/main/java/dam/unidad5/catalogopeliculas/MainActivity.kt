package dam.unidad5.catalogopeliculas

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.lifecycleScope
import coil.load
import dam.unidad5.catalogopeliculas.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val apiKey = "c734687b"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSearchView()
    }

    private fun setupSearchView() {
        binding.svMovies.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                val cleanQuery = query?.trim()
                if (!cleanQuery.isNullOrEmpty()) {
                    searchMovie(cleanQuery)
                    binding.svMovies.clearFocus()
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                return false
            }
        })
    }

    private fun searchMovie(title: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getMovieByTitle(title, apiKey)

                if (response.isSuccessful && response.body() != null) {
                    val movie = response.body()!!

                    if (movie.response.equals("True", ignoreCase = true)) {
                        binding.tvTitle.text = movie.title ?: "Sin título"
                        binding.tvPlot.text = movie.plot ?: "Sin sinopsis disponible"

                        if (!movie.poster.isNullOrEmpty() && movie.poster != "N/A") {
                            binding.ivPoster.load(movie.poster) {
                                crossfade(true)
                            }
                        } else {
                            binding.ivPoster.setImageDrawable(null)
                        }
                    } else {
                        clearCard()
                        Toast.makeText(
                            this@MainActivity,
                            "No se encuentra ninguna película con ese nombre",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Se ha producido un error en la consulta (${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Error de conexión: no se pudo contactar con el servidor",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun clearCard() {
        binding.tvTitle.text = ""
        binding.tvPlot.text = ""
        binding.ivPoster.setImageDrawable(null)
    }
}