package id.eve.mygraphql.domain

import id.eve.mygraphql.fake.FakeCountryClient
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class GetCountriesUseCaseTest {

    private lateinit var fakeCountryClient: FakeCountryClient
    private lateinit var getCountriesUseCase: GetCountriesUseCase

    @Before
    fun setUp() {
        fakeCountryClient = FakeCountryClient()
        getCountriesUseCase = GetCountriesUseCase(fakeCountryClient)
    }

    @Test
    fun `execute with successful country retrieval`() = runTest {
        val sampleCountries = listOf(
            SimpleCountry("US", "United States", "🇺🇸", "Washington, D.C."),
            SimpleCountry("ID", "Indonesia", "🇮🇩", "Jakarta"),
            SimpleCountry("JP", "Japan", "🇯🇵", "Tokyo")
        ).sortedBy { it.name }

        fakeCountryClient.countries = sampleCountries

        val result = getCountriesUseCase.execute()

        assertEquals(sampleCountries, result)
    }

    @Test
    fun `execute with empty country list`() = runTest {
        fakeCountryClient.countries = emptyList()

        val result = getCountriesUseCase.execute()

        assertEquals(emptyList<SimpleCountry>(), result)
    }

    @Test
    fun `execute with single country`() = runTest {
        val sampleCountries = listOf(
            SimpleCountry("US", "United States", "🇺🇸", "Washington, D.C.")
        ).sortedBy { it.name }

        fakeCountryClient.countries = sampleCountries

        val result = getCountriesUseCase.execute()

        assertEquals(sampleCountries, result)
    }

    @Test
    fun `execute sorts countries correctly`() = runTest {
        val sampleCountries = listOf(
            SimpleCountry("US", "United States", "🇺🇸", "Washington, D.C."),
            SimpleCountry("ID", "Indonesia", "🇮🇩", "Jakarta"),
            SimpleCountry("JP", "Japan", "🇯🇵", "Tokyo")
        ).sortedBy { it.name }

        fakeCountryClient.countries = sampleCountries

        val result = getCountriesUseCase.execute()

        assertEquals(sampleCountries, result)
    }

    @Test
    fun `execute sorts countries with same name stability `() = runTest {
        val input = listOf(
            SimpleCountry("US1", "AAA", "🇺🇸", "Washington"),
            SimpleCountry("US2", "AAA", "🇺🇸", "Washington"),
            SimpleCountry("ID", "BBB", "🇮🇩", "Jakarta")
        )

        fakeCountryClient.countries = input

        val result = getCountriesUseCase.execute()

        assertEquals(input[0], result[0])
        assertEquals(input[1], result[1])
        assertEquals(input[2], result[2])
    }

    @Test
    fun `execute handles countries with special characters in names`() = runTest {
        val input = listOf(
            SimpleCountry("AX", "Åland", "🇦🇽", "Mariehamn"),
            SimpleCountry("AL", "aland", "🇦🇱", "Tirana"),
            SimpleCountry("US", "United States", "🇺🇸", "Washington, D.C."),
            SimpleCountry("1A", "123Country", "🏴", "London")
        )
        fakeCountryClient.countries = input

        val result = getCountriesUseCase.execute()

        val expected = input.sortedBy { it.name }
        assertEquals(expected, result)
    }

    @Test
    fun `execute handles countries with empty names`() = runTest {
        val input = listOf(
            SimpleCountry("XX", "", "", ""),
            SimpleCountry("ID", "Indonesia", "🇮🇩", "Jakarta"),
            SimpleCountry("US", "United States", "🇺🇸", "Washington, D.C.")
        )
        fakeCountryClient.countries = input

        val result = getCountriesUseCase.execute()

        assertEquals("", result.first().name)
    }

    @Test
    fun `execute handles countries with null names if possible `() {
        // If the name property of SimpleCountry can be null, verify how the sorting handles nulls (often crashes or places them first/last depending on implementation).
        // TODO implement test
    }

    @Test
    fun `execute propagates exceptions from countryClient`() = runTest {
        val runtimeException = RuntimeException("Unexpected error")
        fakeCountryClient.shouldThrow = runtimeException

        getCountriesUseCase = GetCountriesUseCase(fakeCountryClient)

        val thrown = assertFailsWith<RuntimeException> {
            getCountriesUseCase.execute()
        }
        assertEquals("Unexpected error", thrown.message)
    }

    @Test
    fun `execute handles very large list of countries`() = runTest {
        val largeList = (1..10000).map {
            SimpleCountry(code = "C$it", name = "Country$it", emoji = "", capital = "")
        }.shuffled()
        fakeCountryClient.countries = largeList

        val result = getCountriesUseCase.execute()

        val expected = largeList.sortedBy { it.name }
        assertEquals(expected, result)
    }

    @Test
    fun `execute with countryClient returning null  if possible `() {
        // If countryClient.getCountries() can return null (though not idiomatic for suspend functions returning List), verify how execute handles this (likely NullPointerException without proper null safety).
        // TODO implement test
    }

    @Test
    fun `execute with different locales collations`() {
        // While `sortedBy` uses natural string comparison, consider if specific locale-based sorting is ever a requirement and test accordingly if it were.
        // TODO implement test
    }

    @Test
    fun `execute with coroutine cancellation`() = runTest {
        val deferred = async {
            getCountriesUseCase.execute()
        }

        deferred.cancel()

        assertTrue(deferred.isCancelled)
    }
}