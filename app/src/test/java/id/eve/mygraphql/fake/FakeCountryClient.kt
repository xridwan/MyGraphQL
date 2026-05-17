package id.eve.mygraphql.fake

import id.eve.mygraphql.domain.CountryClient
import id.eve.mygraphql.domain.DetailedCountry
import id.eve.mygraphql.domain.SimpleCountry

class FakeCountryClient : CountryClient {

    var countries = listOf<SimpleCountry>()

    var countryList = listOf<DetailedCountry>(
        DetailedCountry(
            code = "ID",
            name = "Indonesia",
            emoji = "🇮🇩",
            capital = "Jakarta",
            currency = "IDR",
            languages = listOf("Indonesia"),
            continent = "Asia"
        ),
        DetailedCountry(
            code = "US",
            name = "United States",
            emoji = "🇺🇸",
            capital = "Washington, D.C.",
            currency = "USD",
            languages = listOf("English"),
            continent = "North America"
        ),
        DetailedCountry(
            code = "XX",
            name = "",
            emoji = "",
            capital = "",
            currency = "",
            languages = emptyList(),
            continent = ""
        )
    )

    var shouldThrow: Throwable? = null

    override suspend fun getCountries(): List<SimpleCountry> {
        shouldThrow?.let { throw it }
        return countries
    }

    override suspend fun getCountry(code: String): DetailedCountry? {
        shouldThrow?.let { throw it }
        val country = countryList.find { it.code == code }
        return country
    }
}