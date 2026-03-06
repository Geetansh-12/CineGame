package com.example.cinegame

import android.content.res.Configuration
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cinegame.Game // Update import if needed
import com.example.cinegame.GameAdapter // Update import if needed
import com.example.cinegame.R
import com.example.cinegamehub.Constants
import com.example.cinegamehub.api.RetrofitClient
import com.example.cinegame.GameResponse
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.navigation.NavigationView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class GameFragment : Fragment() {

    private lateinit var viewModel: GameViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var etSearch: EditText
    private lateinit var drawerLayout: DrawerLayout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_game, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- Find Views ---
        recyclerView = view.findViewById(R.id.rvGames)
        progressBar = view.findViewById(R.id.progressBarGame)
        etSearch = view.findViewById(R.id.etSearchGame)
        drawerLayout = view.findViewById(R.id.drawerLayoutGame)
        val btnMenu: ImageView = view.findViewById(R.id.btnMenuGame)
        val navigationView: NavigationView = view.findViewById(R.id.navigationViewGame)
        val btnThemeToggle: ImageView = view.findViewById(R.id.btnThemeToggleGame)

        // --- Setup ViewModel ---
        viewModel = ViewModelProvider(this).get(GameViewModel::class.java)

        // --- Setup UI Listeners ---
        btnMenu.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        btnThemeToggle.setOnClickListener {
            val currentNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                Toast.makeText(context, "Light Mode", Toast.LENGTH_SHORT).show()
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                Toast.makeText(context, "Dark Mode", Toast.LENGTH_SHORT).show()
            }
        }

        navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_trending -> {
                    drawerLayout.closeDrawer(GravityCompat.START)
                    // We'll reuse the popular games fetch but shuffle it to simulate a trending page
                    applyLocalFilter("trending")
                }
                R.id.nav_popular -> {
                    drawerLayout.closeDrawer(GravityCompat.START)
                    showPopularOptionsDialog()
                }
            }
            true
        }

        // --- Setup Search Listener ---
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val searchText = s.toString()
                if (searchText.length > 2) {
                    searchGames(searchText)
                } else if (searchText.isEmpty()) {
                    if (viewModel.cachedPopularGames.isNotEmpty()) {
                        setupAdapter(viewModel.cachedPopularGames)
                    } else {
                        fetchPopularGames()
                    }
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // --- Setup List ---
        recyclerView.layoutManager = GridLayoutManager(context, 2)

        // Load data from ViewModel or fetch it if empty
        if (viewModel.cachedPopularGames.isEmpty()) {
            fetchPopularGames()
        } else {
            setupAdapter(viewModel.cachedPopularGames)
        }
    }

    // ==========================================
    // API CALLS TO RAWG
    // ==========================================

    private fun fetchPopularGames() {
        progressBar.visibility = View.VISIBLE

        // Call the RAWG API using your API key from Constants
        RetrofitClient.rawgApi.getPopularGames(Constants.RAWG_API_KEY).enqueue(object : Callback<GameResponse> {
            override fun onResponse(call: Call<GameResponse>, response: Response<GameResponse>) {
                progressBar.visibility = View.GONE
                if (response.isSuccessful && response.body() != null) {
                    // RAWG puts the list inside 'results'
                    val gamesList = response.body()!!.results
                    viewModel.cachedPopularGames = gamesList
                    setupAdapter(gamesList)
                }
            }

            override fun onFailure(call: Call<GameResponse>, t: Throwable) {
                progressBar.visibility = View.GONE
                Toast.makeText(context, "Failed to load games", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun searchGames(query: String) {
        RetrofitClient.rawgApi.searchGames(Constants.RAWG_API_KEY, query).enqueue(object : Callback<GameResponse> {
            override fun onResponse(call: Call<GameResponse>, response: Response<GameResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    setupAdapter(response.body()!!.results)
                }
            }

            override fun onFailure(call: Call<GameResponse>, t: Throwable) {}
        })
    }

    // ==========================================
    // LIST AND FILTER LOGIC
    // ==========================================

    private fun setupAdapter(games: List<Game>) {
        val adapter = GameAdapter(games) { selectedGame ->
            val fragment = GameDetailFragment()
            val bundle = Bundle()
            bundle.putSerializable("game_data", selectedGame)
            fragment.arguments = bundle

            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment) // Matches MainActivity container
                .addToBackStack(null)
                .commit()
        }
        recyclerView.adapter = adapter
    }

    private fun showPopularOptionsDialog() {
        val options = arrayOf("Top Rated", "Recent Releases", "Randomized Shuffle", "Default")
        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setTitle("Sort Games By:")
        builder.setItems(options) { dialog, which ->
            when (which) {
                0 -> applyLocalFilter("rating")
                1 -> applyLocalFilter("recent")
                2 -> applyLocalFilter("trending")
                3 -> applyLocalFilter("default")
            }
        }
        builder.show()
    }

    private fun applyLocalFilter(filterType: String) {
        if (viewModel.cachedPopularGames.isEmpty()) return

        val filteredList = when (filterType) {
            "rating" -> viewModel.cachedPopularGames.sortedByDescending { it.rating ?: 0.0 }
            "recent" -> viewModel.cachedPopularGames.sortedByDescending { it.released ?: "" }
            "trending" -> viewModel.cachedPopularGames.shuffled()
            else -> viewModel.cachedPopularGames
        }

        setupAdapter(filteredList)
        recyclerView.scrollToPosition(0)
    }
}