package id.eve.mygraphql.domain

import id.eve.mygraphql.fake.FakeCountryClient
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import okio.IOException
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class GetCountryUseCaseTest {

    private lateinit var fakeCountryClient: FakeCountryClient
    private lateinit var getCountryUseCase: GetCountryUseCase

    @Before
    fun setUp() {
        fakeCountryClient = FakeCountryClient()
        getCountryUseCase = GetCountryUseCase(fakeCountryClient)
    }

    @Test
    fun `Successful country retrieval`() = runTest {
        val sampleCountry = DetailedCountry(
            code = "ID",
            name = "Indonesia",
            emoji = "🇮🇩",
            capital = "Jakarta",
            currency = "IDR",
            languages = listOf("Indonesia"),
            continent = "Asia"
        )

        val result = getCountryUseCase.execute("ID")

        assertEquals(sampleCountry, result)
    }

    @Test
    fun `Country not found`() = runTest {
        val result = getCountryUseCase.execute("XXX")

        assertEquals(null, result)
    }

    @Test
    fun `Empty country code`() = runTest {
        val result = getCountryUseCase.execute("")

        assertNull(result)
    }

    @Test
    fun `Country code with invalid characters`() = runTest {
        val result = getCountryUseCase.execute("InvalidCode")

        assertNull(result)
    }

    @Test
    fun `Country code with incorrect length`() = runTest {
        val resultLong = getCountryUseCase.execute("THISISWAYTOOLONG")

        assertNull(resultLong)
    }

    @Test
    fun `Country code with leading trailing spaces`() = runTest {
        val result = getCountryUseCase.execute(" US ")

        assertNull(result)
    }

    @Test
    fun `Case sensitivity of country code`() = runTest {
        val result = getCountryUseCase.execute("us")

        assertNull(result)
    }

    @Test
    fun `Network error during country retrieval`() = runTest {
        val ioException = IOException("Network error")
        fakeCountryClient.shouldThrow = ioException

        val result = assertFailsWith<IOException> {
            getCountryUseCase.execute("ID")
        }

        assertEquals(ioException.message, result.message)
    }

    @Test
    fun `Country client throws unexpected exception`() = runTest {
        val runtimeException = RuntimeException("Unexpected error")
        fakeCountryClient.shouldThrow = runtimeException

        val result = assertFailsWith<RuntimeException> {
            getCountryUseCase.execute("ID")
        }

        assertEquals(runtimeException.message, result.message)
    }

    @Test
    fun `Cancellation of coroutine during execution`() = runTest {
        val job = launch {
            getCountryUseCase.execute("ID")
        }

        job.cancelAndJoin()

        assertTrue(job.isCancelled)
    }

    @Test
    fun `Successful retrieval with specific known country code`() = runTest {
        val usCountry = DetailedCountry(
            code = "US",
            name = "United States",
            emoji = "🇺🇸",
            capital = "Washington, D.C.",
            currency = "USD",
            languages = listOf("English"),
            continent = "North America"
        )

        val result = getCountryUseCase.execute("US")

        assertEquals(usCountry, result)
    }

    @Test
    fun `Country client returns malformed data`() = runTest {
        val malformedCountry = DetailedCountry(
            code = "XX",
            name = "",
            emoji = "",
            capital = "",
            currency = "",
            languages = emptyList(),
            continent = ""
        )

        val result = getCountryUseCase.execute("XX")

        assertEquals(malformedCountry, result)
    }

}