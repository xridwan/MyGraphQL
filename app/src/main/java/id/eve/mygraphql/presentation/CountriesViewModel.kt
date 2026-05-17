package id.eve.mygraphql.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.eve.mygraphql.domain.DetailedCountry
import id.eve.mygraphql.domain.GetCountriesUseCase
import id.eve.mygraphql.domain.GetCountryUseCase
import id.eve.mygraphql.domain.SimpleCountry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CountriesViewModel(
    private val countriesUseCase: GetCountriesUseCase,
    private val countryUseCase: GetCountryUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CountriesState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = true
                )
            }
            try {
                val countries = countriesUseCase.execute()
                _state.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        countries = countries
                    )
                }
            } catch (e: Exception) {
                _state.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        countries = emptyList()
                    )
                }
            }
        }
//        viewModelScope.launch {
//            _state.update {
//                it.copy(
//                    isLoading = true
//                )
//            }
//            _state.update {
//                it.copy(
//                    countries = countriesUseCase.execute(),
//                    isLoading = false
//                )
//            }
//        }
    }

    fun selectCountry(code: String) {
        viewModelScope.launch {
            try {
                val country = countryUseCase.execute(code)
                _state.update { currentState ->
                    currentState.copy(selectedCountry = country)
                }
            } catch (e: Exception) {
                // Optional: log error atau update error state
                _state.update { currentState ->
                    currentState.copy(selectedCountry = null)
                }
            }
        }
//        viewModelScope.launch {
//            _state.update {
//                it.copy(
//                    selectedCountry = countryUseCase.execute(code)
//                )
//            }
//        }
    }

    fun dismissCountryDialog() {
        _state.update {
            it.copy(
                selectedCountry = null
            )
        }
    }
}

data class CountriesState(
    val countries: List<SimpleCountry> = emptyList(),
    val isLoading: Boolean = false,
    val selectedCountry: DetailedCountry? = null
)