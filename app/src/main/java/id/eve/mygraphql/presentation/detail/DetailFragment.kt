package id.eve.mygraphql.presentation.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import id.eve.mygraphql.databinding.FragmentDetailBinding
import id.eve.mygraphql.presentation.CountriesViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CountriesViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args: DetailFragmentArgs by navArgs()
        val code = args.code
        viewModel.selectCountry(code)
        getDetail()
    }

    private fun getDetail() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collectLatest {
                if (it.isLoading) {
                    binding.progressCircular.visibility = View.VISIBLE
                } else {
                    binding.progressCircular.visibility = View.GONE
                    binding.tvCode.text = it.selectedCountry?.code
                    binding.tvName.text = it.selectedCountry?.name
                    binding.tvEmoji.text = it.selectedCountry?.emoji
                    binding.tvCapital.text = it.selectedCountry?.capital
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}