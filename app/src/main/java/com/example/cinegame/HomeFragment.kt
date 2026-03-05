package com.example.cinegame.ui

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
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cinegame.DetailFragment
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
    private var cachedPopularShows: List<TvShow> = emptyList()
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var etSearch: EditText

    // NEW: Declare DrawerLayout
    private lateinit var drawerLayout: DrawerLayout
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
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState) // Moved this to the top (best practice)

        // --- Find Views ---
        recyclerView = view.findViewById(R.id.rvTvShows)
        progressBar = view.findViewById(R.id.progressBar)
        etSearch = view.findViewById(R.id.etSearch)

        // NEW: Find Drawer components
        drawerLayout = view.findViewById(R.id.drawerLayout)
        val btnMenu: ImageView = view.findViewById(R.id.btnMenu)
        val navigationView: NavigationView = view.findViewById(R.id.navigationView)
        val btnSettings: ImageView = view.findViewById(R.id.btnSettings)

        // --- Setup Click Listeners ---

        // NEW: Open Drawer when Hamburger Menu is clicked
        btnMenu.setOnClickListener {
            // GravityCompat.START tells it to open from the left side
            drawerLayout.openDrawer(GravityCompat.START)
        }

        // NEW: Handle clicks on the items inside the sliding drawer
        navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_trending -> {
                    // Close the drawer first so they see the loading indicator
                    drawerLayout.closeDrawer(GravityCompat.START)
                    // Call our new trending function
                    fetchTrendingShows()
                }
                R.id.nav_popular -> {
                    // Close the drawer and show the timeframe options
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
        btnSettings.setOnClickListener {
            val currentMode = AppCompatDelegate.getDefaultNightMode()
            if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                Toast.makeText(context, "Light Mode", Toast.LENGTH_SHORT).show()
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                Toast.makeText(context, "Dark Mode", Toast.LENGTH_SHORT).show()
            }
        }

        // --- Setup List and Data ---
        recyclerView.layoutManager = GridLayoutManager(context, 2)
        fetchPopularShows()

        // --- Setup Search Listener ---
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val searchText = s.toString()
                if (searchText.length > 2) {
                    searchShows(searchText)
                } else if (searchText.isEmpty()) {
                    fetchPopularShows()
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun fetchPopularShows() {
        progressBar.visibility = View.VISIBLE
        RetrofitClient.api.getPopularShows().enqueue(object : Callback<List<TvShow>> {
            override fun onResponse(call: Call<List<TvShow>>, response: Response<List<TvShow>>) {
                progressBar.visibility = View.GONE
                if (response.isSuccessful && response.body() != null) {
                    // Save the master list to memory!
                    cachedPopularShows = response.body()!!
                    setupAdapter(cachedPopularShows)
                }
            }
            override fun onFailure(call: Call<List<TvShow>>, t: Throwable) {
                progressBar.visibility = View.GONE
            }
        })
    }
    private fun applyLocalFilter(filterType: String) {
        if (cachedPopularShows.isEmpty()) {
            Toast.makeText(context, "Shows are still loading...", Toast.LENGTH_SHORT).show()
            return
        }

        val filteredList = when (filterType) {
            "recent" -> {
                // Sorts by the premiere date in descending order (newest first)
                // Note: make sure your TvShow data model has a 'premiered' String value!
                cachedPopularShows.sortedByDescending { it.premiered ?: "" }
            }
            "year" -> {
                // Filters for anything starting with the current or previous year
                cachedPopularShows.filter {
                    it.premiered?.startsWith("2025") == true || it.premiered?.startsWith("2024") == true
                }
            }
            "month" -> {
                // Simulating a "this month" trending shift by shuffling and taking a subset
                // (Since we are limited to the specific page 0 list of TVMaze)
                cachedPopularShows.shuffled().take(20)
            }
            else -> {
                // "overall" default fallback
                cachedPopularShows
            }
        }

        // Push the freshly sorted list to your existing adapter
        setupAdapter(filteredList)

        // Scroll back to the top of the list so the user sees the new results
        recyclerView.scrollToPosition(0)
    }
    private fun fetchTrendingShows() {
        progressBar.visibility = View.VISIBLE

        // NOTE: You will need to add getTrendingShows() to your TvMazeApi interface!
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
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }
        recyclerView.adapter = adapter
    }
}