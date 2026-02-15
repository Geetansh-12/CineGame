package com.example.cinegame.ui
// Inside HomeFragment.kt, make sure the top line is:

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.appcompat.app.AppCompatDelegate
import androidx.recyclerview.widget.RecyclerView
import com.example.cinegame.DetailFragment
import com.example.cinegame.R
import com.example.cinegamehub.adapters.TvShowAdapter
import com.example.cinegamehub.api.RetrofitClient
import com.example.cinegamehub.models.SearchResult
import com.example.cinegamehub.models.TvShow
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var etSearch: EditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val btnSettings: ImageView = view.findViewById(R.id.btnSettings)

        btnSettings.setOnClickListener {
            // Check current mode
            val currentMode = AppCompatDelegate.getDefaultNightMode()

            if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
                // Switch to Light
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                Toast.makeText(context, "Light Mode", Toast.LENGTH_SHORT).show()
            } else {
                // Switch to Dark
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                Toast.makeText(context, "Dark Mode", Toast.LENGTH_SHORT).show()
            }
        }
        super.onViewCreated(view, savedInstanceState)

        // 1. Find Views
        recyclerView = view.findViewById(R.id.rvTvShows)
        progressBar = view.findViewById(R.id.progressBar)
        etSearch = view.findViewById(R.id.etSearch)

        // 2. Setup List (Grid Layout looks better like Netflix)
        // '2' means 2 columns side-by-side
        recyclerView.layoutManager = GridLayoutManager(context, 2)

        // 3. Load Default Data (Popular)
        fetchPopularShows()

        // 4. Setup Search Listener
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val searchText = s.toString()
                if (searchText.length > 2) {
                    // Only search if user typed more than 2 letters
                    searchShows(searchText)
                } else if (searchText.isEmpty()) {
                    // If they cleared the text, show popular again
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
                    setupAdapter(response.body()!!)
                }
            }
            override fun onFailure(call: Call<List<TvShow>>, t: Throwable) {
                progressBar.visibility = View.GONE
            }
        })
    }

    private fun searchShows(query: String) {
        // Don't show loader for every letter, it flickers too much
        RetrofitClient.api.searchShows(query).enqueue(object : Callback<List<SearchResult>> {
            override fun onResponse(call: Call<List<SearchResult>>, response: Response<List<SearchResult>>) {
                if (response.isSuccessful && response.body() != null) {
                    // Convert "SearchResult" list to "TvShow" list
                    // The API wraps the show inside a "show" object, so we unwrap it here:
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