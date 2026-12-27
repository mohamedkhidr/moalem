package com.moalim.app.di

import com.moalim.app.Platform
import com.moalim.app.data.network.createHttpClient
import com.moalim.app.data.repository.GroupsRepository
import com.moalim.app.data.repository.InMemoryGroupsRepository
import com.moalim.app.data.repository.InMemoryScheduleRepository
import com.moalim.app.data.repository.ScheduleRepository
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.data.repository.ThemeRepository
import com.moalim.app.domain.schedule.DateProvider
import com.moalim.app.domain.schedule.SystemDateProvider
import com.moalim.app.getPlatform
import com.moalim.app.ui.attendance.AttendanceViewModel
import com.moalim.app.ui.auth.AuthViewModel
import com.moalim.app.ui.classdetail.ClassDetailViewModel
import com.moalim.app.ui.groups.GroupDetailsViewModel
import com.moalim.app.ui.groups.GroupFormViewModel
import com.moalim.app.ui.groups.GroupsViewModel
import com.moalim.app.ui.onboarding.OnboardingViewModel
import com.moalim.app.ui.schedule.ScheduleViewModel
import com.moalim.app.ui.theme.ThemeViewModel
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.bind
import org.koin.dsl.module

expect val platformModule: Module

val sharedModule: Module = module {
    single<Platform> { getPlatform() }
    single { createHttpClient() }
    single<DateProvider> { SystemDateProvider }
    singleOf(::ThemeRepository)
    singleOf(::SessionRepository)
    singleOf(::InMemoryScheduleRepository) bind ScheduleRepository::class
    singleOf(::InMemoryGroupsRepository) bind GroupsRepository::class
    viewModelOf(::ThemeViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::AuthViewModel)
    viewModelOf(::ScheduleViewModel)
    viewModelOf(::GroupsViewModel)
    viewModel { (classId: String) -> ClassDetailViewModel(classId, get(), get()) }
    viewModel { (classId: String) -> AttendanceViewModel(classId, get()) }
    viewModel { (groupId: String) -> GroupDetailsViewModel(groupId, get(), get()) }
    viewModel { (groupId: String?) -> GroupFormViewModel(groupId, get()) }
}

fun initKoin(appDeclaration: KoinAppDeclaration = {}) {
    if (GlobalContext.getOrNull() != null) return
    startKoin {
        appDeclaration()
        modules(sharedModule, platformModule)
    }
}
