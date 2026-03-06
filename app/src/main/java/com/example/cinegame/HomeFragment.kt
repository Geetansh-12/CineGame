package com.example.cinegame.ui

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
import androidx.lifecycle.ViewModelProvider // <-- Added this for ViewModel
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cinegame.DetailFragment
import com.example.cinegame.HomeViewModel
import com.example.cinegame.R
import com.example.cinegamehub.adapters.TvShowAdapter
import com.example.cinegamehub.api.RetrofitClient
import com.example.cinegamehub.models.SearchResult
import com.example.cinegamehub.models.TvShow
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.navigation.NavigationView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeFragment : Fragment() {

    // Removed the old list variable. Everything goes through the ViewModel now!
    private lateinit var viewModel: HomeViewModel

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var etSearch: EditText
    private lateinit var drawerLayout: DrawerLayout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- Find Views ---
        recyclerView = view.findViewById(R.id.rvTvShows)
        progressBar = view.findViewById(R.id.progressBar)
        etSearch = view.findViewById(R.id.etSearch)
        drawerLayout = view.findViewById(R.id.drawerLayout)
        val btnMenu: ImageView = view.findViewById(R.id.btnMenu)
        val navigationView: NavigationView = view.findViewById(R.id.navigationView)
        val btnThemeToggle: ImageView = view.findViewById(R.id.btnSettings) // ID is btnSettings, logic is theme toggle

        // --- Setup ViewModel ---
        viewModel = ViewModelProvider(this).get(HomeViewModel::class.java)

        // --- Setup Click Listeners ---
        btnMenu.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_trending -> {
                    drawerLayout.closeDrawer(GravityCompat.START)
                    fetchTrendingShows()
                }
                R.id.nav_popular -> {
                    drawerLayout.closeDrawer(GravityCompat.START)
                    showPopularOptionsDialog()
                }
                R.id.nav_more -> {
                    drawerLayout.closeDrawer(GravityCompat.START)
                    Toast.makeText(context, "More Selected", Toast.LENGTH_SHORT).show()
                }
            }
            true
        }

        // Settings (Theme Toggle)
        btnThemeToggle.setOnClickListener {
            val currentNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                Toast.makeText(context, "Switched to Light Mode", Toast.LENGTH_SHORT).show()
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                Toast.makeText(context, "Switched to Dark Mode", Toast.LENGTH_SHORT).show()
            }
        }

        // --- Setup List and Initial Data ---
        recyclerView.layoutManager = GridLayoutManager(context, 2)

        // Use ViewModel to prevent reloading on theme change
        if (viewModel.cachedPopularShows.isEmpty()) {
            fetchPopularShows()
        } else {
            setupAdapter(viewModel.cachedPopularShows)
        }

        // --- Setup Search Listener ---
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val searchText = s.toString()
                if (searchText.length > 2) {
                    searchShows(searchText)
                } else if (searchText.isEmpty()) {
                    // Optimized: Load from memory instantly instead of fetching again!
                    if (viewModel.cachedPopularShows.isNotEmpty()) {
                        setupAdapter(viewModel.cachedPopularShows)
                    } else {
                        fetchPopularShows()
                    }
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun showPopularOptionsDialog() {
        val options = arrayOf("Popular This Month", "Recent", "Popular Past Year", "Overall Popular")

        val builder = MaterialAlertDialogBuilder(requireContext())
        builder.setTitle("Select Timeframe")
        builder.setItems(options) { dialog, which ->
            when (which) {
                0 -> applyLocalFilter("month")
                1 -> applyLocalFilter("recent")
                2 -> applyLocalFilter("year")
                3 -> applyLocalFilter("overall")
            }
        }
        builder.show()
    }

    private fun fetchPopularShows() {
        progressBar.visibility = View.VISIBLE
        RetrofitClient.api.getPopularShows().enqueue(object : Callback<List<TvShow>> {
            override fun onResponse(call: Call<List<TvShow>>, response: Response<List<TvShow>>) {
                progressBar.visibility = View.GONE
                if (response.isSuccessful && response.body() != null) {
                    // Save to ViewModel!
                    viewModel.cachedPopularShows = response.body()!!
                    setupAdapter(viewModel.cachedPopularShows)
                }
            }
            override fun onFailure(call: Call<List<TvShow>>, t: Throwable) {
                progressBar.visibility = View.GONE
                Toast.makeText(context, "Failed to load shows", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun applyLocalFilter(filterType: String) {
        if (viewModel.cachedPopularShows.isEmpty()) {
            Toast.makeText(context, "Shows are still loading...", Toast.LENGTH_SHORT).show()
            return
        }

        val filteredList = when (filterType) {
            "recent" -> {
                viewModel.cachedPopularShows.sortedByDescending { it.premiered ?: "" }
            }
            "year" -> {
                // Updated to 2026/2025 to reflect the current dates!
                viewModel.cachedPopularShows.filter {
                    it.premiered?.startsWith("2026") == true || it.premiered?.startsWith("2025") == true
                }
            }
            "month" -> {
                viewModel.cachedPopularShows.shuffled().take(20)
            }
            else -> {
                viewModel.cachedPopularShows
            }
        }

        setupAdapter(filteredList)
        recyclerView.scrollToPosition(0)
    }

    private fun fetchTrendingShows() {
        progressBar.visibility = View.VISIBLE
        RetrofitClient.api.getTrendingShows().enqueue(object : Callback<List<TvShow>> {
            override fun onResponse(call: Call<List<TvShow>>, response: Response<List<TvShow>>) {
                progressBar.visibility = View.GONE
                if (response.isSuccessful && response.body() != null) {
                    setupAdapter(response.body()!!)
                }
            }
            override fun onFailure(call: Call<List<TvShow>>, t: Throwable) {
                progressBar.visibility = View.GONE
                Toast.makeText(context, "Failed to load trending shows", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun searchShows(query: String) {
        RetrofitClient.api.searchShows(query).enqueue(object : Callback<List<SearchResult>> {
            override fun onResponse(call: Call<List<SearchResult>>, response: Response<List<SearchResult>>) {
                if (response.isSuccessful && response.body() != null) {
                    val shows = response.body()!!.map { it.show }
                    setupAdapter(shows)
                }
            }
            override fun onFailure(call: Call<List<SearchResult>>, t: Throwable) {}
        })
    }

    private fun setupAdapter(shows: List<TvShow>) {
        val adapter = TvShowAdapter(shows) { selectedShow ->
            val fragment = DetailFragment()
            val bundle = Bundle()
            bundle.putSerializable("show_data", selectedShow)
            fragment.arguments = bundle

            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment) // Make sure this ID matches your MainActivity's container!
                .addToBackStack(null)
                .commit()
        }
        recyclerView.adapter = adapter
    }
}