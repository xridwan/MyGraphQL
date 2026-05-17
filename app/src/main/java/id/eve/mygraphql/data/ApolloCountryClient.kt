package id.eve.mygraphql.data

import com.apollographql.apollo3.ApolloClient
import id.eve.CountriesQuery
import id.eve.CountryQuery
import id.eve.mygraphql.domain.CountryClient
import id.eve.mygraphql.domain.DetailedCountry
import id.eve.mygraphql.domain.SimpleCountry

/**
 * Using terminal
 * ./gradlew downloadApolloSchema \
 * --endpoint="https://countries.trevorblades.com/" \
 * --schema="app/src/main/graphql/id/eve/schema.graphqls"
 */

class ApolloCountryClient(
    private val apolloClient: ApolloClient
) : CountryClient {

    override suspend fun getCountries(): List<SimpleCountry> {
        return apolloClient.query(CountriesQuery())
            .execute()
            .data
            ?.countries
            ?.map { it.toSimpleCountry() } ?: emptyList()
    }

    override suspend fun getCountry(code: String): DetailedCountry? {
        return apolloClient.query(CountryQuery(code))
            .execute()
            .data
            ?.country
            ?.toDetailedCountry()
    }
}