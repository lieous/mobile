package com.example.firstapp.di

import androidx.room.Room
import com.example.firstapp.data.local.AppDatabase
import com.example.firstapp.data.remote.SyncManager
import com.example.firstapp.data.remote.api.BackendApi
import com.example.firstapp.data.repository.*
import com.example.firstapp.domain.repository.*
import com.example.firstapp.ui.viewmodel.*
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.Koin
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val appModule = module {


    single {
        val authInterceptor = Interceptor { chain ->
            val koin: Koin = KoinPlatform.getKoin()
            val authRepository: AuthRepository = koin.get()

            val requestBuilder = chain.request().newBuilder()
            val token = runBlocking { authRepository.getToken() }
            if (!token.isNullOrEmpty()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }
            chain.proceed(requestBuilder.build())
        }

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8080/")
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BackendApi::class.java)
    }


    single {
        Room.databaseBuilder(androidContext(), AppDatabase::class.java, "health_tracker_db")
            .fallbackToDestructiveMigration()
            .build()
    }

    single { get<AppDatabase>().dayMetricsDao() }
    single { get<AppDatabase>().habitDao() }
    single { get<AppDatabase>().symptomDao() }
    single { get<AppDatabase>().goalDao() }
    single { get<AppDatabase>().moodDao() }


    single<AuthRepository> {
        AuthRepositoryImpl(
            context = androidContext(),
            api = get(),
            metricsDao = get(),
            goalDao = get(),
            habitDao = get(),
            symptomDao = get()
        )
    }
    single<ProfileRepository> { ProfileRepositoryImpl(androidContext()) }
    single<SettingsRepository> { SettingsRepositoryImpl(androidContext()) }
    single<GoalRepository> { GoalRepositoryImpl(get()) }
    single<MetricsRepository> { MetricsRepositoryImpl(get(), get()) }
    single<SymptomRepository> { SymptomRepositoryImpl(get()) }
    single<HabitRepository> { HabitRepositoryImpl(get()) }
    single<MoodRepository> { MoodRepositoryImpl(get()) }

    single {
        SyncManager(
            api = get(),
            authRepo = get(),
            profileRepo = get(),
            settingsRepo = get(),
            metricsDao = get(),
            goalDao = get(),
            habitDao = get(),
            symptomDao = get(),
            moodDao = get()
        )
    }


    viewModel { DashboardViewModel(get(), get(), get(), get()) }
    viewModel { DiaryViewModel(get(), get(), get()) }
    viewModel { GoalsViewModel(get()) }
    viewModel { ProfileViewModel(get(), get(), get(), get()) }
    viewModel { AuthViewModel(get(), get()) }
    viewModel { StatsViewModel(get(), get(), get(), get()) }
}