package id.eve.mygraphql.presentation.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import id.eve.mygraphql.databinding.FragmentHomeBinding
import id.eve.mygraphql.presentation.CountriesAdapter
import id.eve.mygraphql.presentation.CountriesViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CountriesViewModel by viewModel()
    private val adapter = CountriesAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        getCountries()
        onClicked()
    }

    private fun getCountries() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collectLatest { state ->
                if (state.isLoading) {
                    binding.progressCircular.visibility = View.VISIBLE
                } else {
                    binding.progressCircular.visibility = View.GONE
                    binding.rvCountries.visibility = View.VISIBLE
                    adapter.submitList(state.countries)
                    binding.rvCountries.layoutManager = LinearLayoutManager(requireContext())
                    binding.rvCountries.adapter = adapter
                }
            }
        }
    }

    private fun onClicked() {
        adapter.onItemClick = {
            val action = HomeFragmentDirections.actionHomeFragmentToDetailFragment(it.code)
            findNavController().navigate(action)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}