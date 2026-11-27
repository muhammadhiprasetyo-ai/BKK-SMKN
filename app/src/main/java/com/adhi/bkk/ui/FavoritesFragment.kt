package com.adhi.bkk.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.adhi.bkk.R
import com.adhi.bkk.data.FavoriteStore
import kotlinx.coroutines.launch

class FavoritesFragment : Fragment(R.layout.fragment_favorites) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val recycler = view.findViewById<RecyclerView>(R.id.recycler)
        val tvEmpty = view.findViewById<TextView>(R.id.tvEmpty)

        val adapter = LowonganAdapter {
            DetailActivity.open(requireContext(), DetailActivity.TYPE_JOB, it.id)
        }
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                FavoriteStore.flow(requireContext()).collect { daftar ->
                    adapter.submitList(daftar)
                    tvEmpty.isVisible = daftar.isEmpty()
                }
            }
        }
    }
}