package id.eve.mygraphql.di

import com.apollographql.apollo3.ApolloClient
import id.eve.mygraphql.data.ApolloCountryClient
import id.eve.mygraphql.domain.CountryClient
import id.eve.mygraphql.domain.GetCountriesUseCase
import id.eve.mygraphql.domain.GetCountryUseCase
import id.eve.mygraphql.presentation.CountriesViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    single {
        ApolloClient.Builder()
            .serverUrl("https://countries.trevorblades.com/graphql")
            .build()
    }

    single<CountryClient> {
        ApolloCountryClient(get())
    }

    single {
        GetCountriesUseCase(get())
    }

    single {
        GetCountryUseCase(get())
    }

    viewModel {
        CountriesViewModel(get(), get())
    }
}