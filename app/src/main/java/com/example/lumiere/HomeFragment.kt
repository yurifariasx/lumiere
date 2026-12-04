package com.example.lumiere

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lumiere.databinding.FragmentHomeBinding
import com.example.lumiere.ui.HomeViewModel
import com.example.lumiere.ui.MediaKind
import com.example.lumiere.ui.SectionAdapter
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()

    private val adapter = SectionAdapter(
        onMovieClick = { movie ->
            findNavController().navigate(
                R.id.detailFragment,
                bundleOf("movieId" to movie.id, "mediaType" to (movie.mediaType ?: "movie"))
            )
        },
        onRetry = { index -> viewModel.retry(index) }
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.rvSections.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSections.adapter = adapter
        binding.toggleKind.check(
            if (viewModel.kind.value == MediaKind.TV) R.id.btnKindTv else R.id.btnKindMovies
        )
        binding.toggleKind.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                viewModel.selectKind(
                    if (checkedId == R.id.btnKindTv) MediaKind.TV else MediaKind.MOVIE
                )
                binding.rvSections.scrollToPosition(0)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.sections.collect { adapter.submitList(it) }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}