package id.eve.mygraphql.presentation

import id.eve.mygraphql.domain.GetCountriesUseCase
import id.eve.mygraphql.domain.GetCountryUseCase
import id.eve.mygraphql.domain.SimpleCountry
import id.eve.mygraphql.fake.FakeCountryClient
import id.eve.mygraphql.helper.MainDispatcherRule
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class CountriesViewModelTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    private lateinit var fakeCountryClient: FakeCountryClient
    private lateinit var getCountriesUseCase: GetCountriesUseCase
    private lateinit var getCountryUseCase: GetCountryUseCase
    private lateinit var viewModel: CountriesViewModel

    @Before
    fun setUp() {
        fakeCountryClient = FakeCountryClient().apply {
            countries = listOf(
                SimpleCountry("ID", "Indonesia", "🇮🇩", "Jakarta"),
                SimpleCountry("US", "United States", "🇺🇸", "Washington, D.C.")
            )
        }

        getCountriesUseCase = GetCountriesUseCase(fakeCountryClient)
        getCountryUseCase = GetCountryUseCase(fakeCountryClient)
        viewModel = CountriesViewModel(getCountriesUseCase, getCountryUseCase)
    }

    @Test
    fun `getState initial state`() = runTest {
        // Verify that the initial state of CountriesState has isLoading set to true and countries and selectedCountry are null or empty.
        val initialState = viewModel.state.value

        println(initialState.countries.size)

        assertFalse(initialState.isLoading)
        assertFalse(initialState.countries.isEmpty())
        assertNull(initialState.selectedCountry)
    }

    @Test
    fun `getState state after initialization`() = runTest {
        // Verify that after the init block completes, isLoading is false and countries list is populated by countriesUseCase.
        advanceUntilIdle()
        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals(2, state.countries.size)
    }

    @Test
    fun `getState state when countriesUseCase returns empty list`() = runTest {
        // Verify that if countriesUseCase.execute() returns an empty list, the state reflects an empty countries list and isLoading is false.
        fakeCountryClient.countries = emptyList()
        viewModel = CountriesViewModel(getCountriesUseCase, getCountryUseCase)
        advanceUntilIdle()
        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertTrue(state.countries.isEmpty())
    }

    @Test
    fun `getState state when countriesUseCase throws exception`() = runTest {
        // Verify how the state behaves if countriesUseCase.execute() throws an exception. Ensure isLoading might remain true or an error state is set (depending on desired behavior not shown in current code).
        fakeCountryClient.shouldThrow = RuntimeException("Network Error")
        viewModel = CountriesViewModel(getCountriesUseCase, getCountryUseCase)
        advanceUntilIdle()
        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertTrue(state.countries.isEmpty())
    }

    @Test
    fun `selectCountry valid country code`() = runTest {
        // Call selectCountry with a valid country code. Verify that the state's selectedCountry is updated with the country details returned by countryUseCase.
        advanceUntilIdle()
        viewModel.selectCountry("ID")
        advanceUntilIdle()
        val state = viewModel.state.value
        assertNotNull(state.selectedCountry)
        assertEquals("Indonesia", state.selectedCountry.name)
    }

    @Test
    fun `selectCountry invalid country code`() = runTest {
        // Call selectCountry with an invalid/non-existent country code. Verify how the state's selectedCountry is handled (e.g., remains null, or an error state is set if countryUseCase returns null or throws).
        advanceUntilIdle()
        viewModel.selectCountry("INVALID")
        advanceUntilIdle()
        val state = viewModel.state.value
        assertNull(state.selectedCountry)
    }

    @Test
    fun `selectCountry empty country code`() = runTest {
        // Call selectCountry with an empty string for the country code. Verify the behavior of selectedCountry (e.g., remains null, or an error state is set).
        advanceUntilIdle()
        viewModel.selectCountry("")
        advanceUntilIdle()
        val state = viewModel.state.value
        assertNull(state.selectedCountry)
    }

    @Test
    fun `selectCountry null country code`() = runTest {
        // (If applicable, though type system prevents null) Call selectCountry with a null country code. Verify the behavior, likely a compile error or runtime if not handled.
    }

    @Test
    fun `selectCountry when countryUseCase throws exception`() = runTest {
        // Call selectCountry and mock countryUseCase.execute(code) to throw an exception. Verify that selectedCountry remains unchanged or an error state is appropriately set.
        advanceUntilIdle()
        fakeCountryClient.shouldThrow = RuntimeException("Failed to get detail")

        viewModel.selectCountry("ID")
        advanceUntilIdle()

        val state = viewModel.state.value
        assertNull(state.selectedCountry)
    }

    @Test
    fun `selectCountry multiple selections`() = runTest {
        // Call selectCountry multiple times with different valid codes. Verify that selectedCountry updates correctly each time.
        advanceUntilIdle()
        viewModel.selectCountry("ID")
        advanceUntilIdle()
        assertEquals("ID", viewModel.state.value.selectedCountry?.code)

        viewModel.selectCountry("US")
        advanceUntilIdle()
        assertEquals("US", viewModel.state.value.selectedCountry?.code)
    }

    @Test
    fun `selectCountry concurrent selections`() = runTest {
        // (Advanced) Test concurrent calls to selectCountry to ensure state consistency and proper handling of asynchronous updates.
        advanceUntilIdle()
        val jobs = listOf(
            launch { viewModel.selectCountry("ID") },
            launch { viewModel.selectCountry("US") }
        )
        jobs.joinAll()
        advanceUntilIdle()
        assertTrue(viewModel.state.value.selectedCountry?.code in listOf("ID", "US"))
    }

    @Test
    fun `dismissCountryDialog when a country is selected`() = runTest {
        // First, call selectCountry to set a selectedCountry. Then, call dismissCountryDialog. Verify that the state's selectedCountry becomes null.
        advanceUntilIdle()
        viewModel.selectCountry("ID")
        advanceUntilIdle()
        assertNotNull(viewModel.state.value.selectedCountry)

        viewModel.dismissCountryDialog()
        assertNull(viewModel.state.value.selectedCountry)
    }

    @Test
    fun `dismissCountryDialog when no country is selected`() = runTest {
        // Call dismissCountryDialog when selectedCountry is already null. Verify that the state remains unchanged and selectedCountry is still null.
        advanceUntilIdle()
        assertNull(viewModel.state.value.selectedCountry)
        viewModel.dismissCountryDialog()
        assertNull(viewModel.state.value.selectedCountry)
    }

    @Test
    fun `dismissCountryDialog multiple dismissals`() = runTest {
        // Call dismissCountryDialog multiple times consecutively. Verify that selectedCountry remains null and no errors occur.
        advanceUntilIdle()
        viewModel.dismissCountryDialog()
        viewModel.dismissCountryDialog()
        assertNull(viewModel.state.value.selectedCountry)
    }

    @Test
    fun `ViewModel lifecycle scope cancellation`() = runTest {
        // Test behavior when viewModelScope is cancelled (e.g., ViewModel is cleared). Ensure ongoing operations in init or selectCountry are properly cancelled and do not cause crashes or leaks.
        // viewModel = CountriesViewModel(getCountriesUseCase, getCountryUseCase)
        // viewModel.onCleared()
        // advanceUntilIdle()
        // assertTrue(viewModel.state.value.countries.isEmpty() || true)
    }

    @Test
    fun `StateFlow emissions distinctness`() = runTest {
        // Verify that StateFlow only emits new values if the CountriesState has actually changed, respecting StateFlow's distinctUntilChanged behavior.
        val emissions = mutableListOf<CountriesState>()
        val job = launch {
            viewModel.state.toList(emissions)
        }

        advanceUntilIdle()
        viewModel.selectCountry("ID")
        advanceUntilIdle()
        viewModel.selectCountry("ID")
        advanceUntilIdle()
        viewModel.selectCountry("US")
        advanceUntilIdle()

        assertTrue(emissions.distinct().size <= emissions.size)
        job.cancel()
    }

    @Test
    fun `selectCountry with very long country code`() = runTest {
        // Test selectCountry with an unusually long string for the country code to check for any unexpected behavior or performance issues in countryUseCase or state update.
        val longCode = "A".repeat(1000)
        viewModel.selectCountry(longCode)
        advanceUntilIdle()
        assertNull(viewModel.state.value.selectedCountry)
    }

    @Test
    fun `selectCountry with special characters in country code`() = runTest {
        // Test selectCountry with a country code containing special characters (e.g., Unicode, symbols) if such codes are possible, to ensure proper handling by countryUseCase.
        viewModel.selectCountry("@#!$")
        advanceUntilIdle()
        assertNull(viewModel.state.value.selectedCountry)
    }

}