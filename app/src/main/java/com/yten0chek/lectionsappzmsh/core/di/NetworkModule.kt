package com.yten0chek.lectionsappzmsh.core.di

import com.yten0chek.lectionsappzmsh.core.network.HttpClientFactory
import org.koin.dsl.module

val networkModule = module {

    single {
        HttpClientFactory.create()
    }
}