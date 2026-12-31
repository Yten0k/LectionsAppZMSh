package com.yten0chek.lectionsappzmsh.feature.schedule.di

import com.yten0chek.lectionsappzmsh.feature.schedule.data.local.ScheduleLocalDataSource
import com.yten0chek.lectionsappzmsh.feature.schedule.data.local.ScheduleLocalDataSourceImpl
import com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.ScheduleRemoteDataSource
import com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.ScheduleRemoteDataSourceImpl
import com.yten0chek.lectionsappzmsh.feature.schedule.data.remote.parser.ScheduleHtmlParser
import com.yten0chek.lectionsappzmsh.feature.schedule.data.repository.ScheduleRepositoryImpl
import com.yten0chek.lectionsappzmsh.feature.schedule.domain.repository.ScheduleRepository
import com.yten0chek.lectionsappzmsh.feature.schedule.presentation.ScheduleViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val scheduleModule = module {

    single {
        ScheduleHtmlParser()
    }

    single<ScheduleRemoteDataSource> {
        ScheduleRemoteDataSourceImpl(
            client = get(),
            parser = get()
        )
    }

    single<ScheduleLocalDataSource> {
        ScheduleLocalDataSourceImpl(
            context = androidContext()
        )
    }

    single<ScheduleRepository> {
        ScheduleRepositoryImpl(
            remote = get(),
            local = get()
        )
    }

    viewModel {
        ScheduleViewModel(
            repository = get()
        )
    }

}