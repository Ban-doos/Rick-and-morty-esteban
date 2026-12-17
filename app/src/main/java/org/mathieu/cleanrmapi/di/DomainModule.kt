package org.mathieu.cleanrmapi.di

import org.koin.dsl.module
import org.mathieu.cleanrmapi.domain.usecases.GetLocationUseCase

val domainModule = module {

    factory { GetLocationUseCase(get()) }
}
