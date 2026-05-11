package android.cs.stir.ac.uk.diaryapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import android.cs.stir.ac.uk.diaryapp.adapters.HeatmapAdapter
import android.cs.stir.ac.uk.diaryapp.data.AppContainer
import android.cs.stir.ac.uk.diaryapp.databinding.FragmentHeatmapBinding
import android.cs.stir.ac.uk.diaryapp.viewmodels.HeatmapViewModel
import kotlinx.coroutines.launch

class HeatmapFragment : Fragment() {

    private var _binding: FragmentHeatmapBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HeatmapViewModel by viewModels {
        HeatmapViewModel.Companion.Factory(AppContainer.repository(requireContext()))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHeatmapBinding.inflate(inflater, container, false)

        val adapter = HeatmapAdapter()
        // 7 rows (Mon..Sun) × 12 cols (weeks). HORIZONTAL fill order means
        // items go top→bottom within a column, then advance to the next
        // column — exactly the GitHub-heatmap visual.
        binding.heatmapRecyclerView.layoutManager =
            GridLayoutManager(requireContext(), 7, GridLayoutManager.HORIZONTAL, false)
        binding.heatmapRecyclerView.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.cells.collect { cells ->
                        adapter.submitList(cells)
                        val total = cells.sumOf { it.entryCount }
                        val activeDays = cells.count { it.entryCount > 0 }
                        binding.tvHeatmapStats.text = if (total == 0) {
                            "No entries in the last 12 weeks — start writing to fill the grid."
                        } else {
                            "$total entries across $activeDays of ${cells.size} days"
                        }
                    }
                }
                launch {
                    viewModel.currentStreak.collect { streak ->
                        binding.tvStreakNumber.text = streak.toString()
                        binding.tvStreakLabel.text = when (streak) {
                            0 -> "Start a streak today"
                            1 -> "day streak — keep it up!"
                            else -> "day streak — keep it up!"
                        }
                    }
                }
            }
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
