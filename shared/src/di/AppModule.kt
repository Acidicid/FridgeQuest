package org.example.project.di

import com.russhwolf.settings.Settings
import org.example.project.data.auth.AuthApiService
import org.example.project.data.auth.KtorAuthApiService
import org.example.project.data.auth.RemoteAuthRepository
import org.example.project.data.recipes.KtorRecipesApiService
import org.example.project.data.recipes.RecipesApiService
import org.example.project.data.recipes.RemoteRecipesRepository
import org.example.project.data.network.createHttpClient
import org.example.project.data.repository.LanguagePreferences
import org.example.project.data.repository.SettingsOnboardingRepository
import org.example.project.data.security.KSafeTokenStorage
import org.example.project.data.security.TokenStorage
import org.example.project.data.session.SessionEvents
import org.example.project.domain.repository.AuthRepository
import org.example.project.domain.repository.OnboardingRepository
import org.example.project.domain.repository.RecipesRepository
import org.example.project.domain.usecase.CompleteOnboardingUseCase
import org.example.project.domain.usecase.GetCurrentUserUseCase
import org.example.project.domain.usecase.GetRecipeDetailsUseCase
import org.example.project.domain.usecase.GetRecipesPageUseCase
import org.example.project.domain.usecase.ObserveSavedRecipeIdsUseCase
import org.example.project.domain.usecase.ObserveSavedRecipesUseCase
import org.example.project.domain.usecase.RemoveSavedRecipeUseCase
import org.example.project.domain.usecase.ToggleSavedRecipeUseCase
import org.example.project.domain.usecase.IsOnboardingCompletedUseCase
import org.example.project.domain.usecase.IsUserLoggedInUseCase
import org.example.project.domain.usecase.LoginUseCase
import org.example.project.domain.usecase.LogoutUseCase
import org.example.project.domain.usecase.ObserveSessionExpiredUseCase
import org.example.project.domain.usecase.ValidatePasswordUseCase
import org.example.project.domain.usecase.ValidateUsernameUseCase
import org.example.project.ui.auth.AuthViewModel
import org.example.project.ui.home.HomeViewModel
import org.example.project.ui.main.MainViewModel
import org.example.project.ui.onboarding.OnboardingViewModel
import org.example.project.ui.recipe.RecipeDetailViewModel
import org.example.project.ui.saved.SavedViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * "Рецепт" складання застосунку: Koin сам створить обʼєкти й передасть їм залежності
 * у конструктор. KSafe приходить з [platformModule], бо на кожній платформі він створюється по-різному.
 */
val dataModule = module {
    single<Settings> { Settings() }
    singleOf(::SettingsOnboardingRepository) bind OnboardingRepository::class
    singleOf(::LanguagePreferences)

    singleOf(::KSafeTokenStorage) bind TokenStorage::class
    singleOf(::SessionEvents)
    single { createHttpClient(tokenStorage = get(), sessionEvents = get()) }
    singleOf(::KtorAuthApiService) bind AuthApiService::class
    singleOf(::RemoteAuthRepository) bind AuthRepository::class

    // Lab 8: рецепти
    singleOf(::KtorRecipesApiService) bind RecipesApiService::class
    singleOf(::RemoteRecipesRepository) bind RecipesRepository::class
}

val domainModule = module {
    factoryOf(::IsOnboardingCompletedUseCase)
    factoryOf(::CompleteOnboardingUseCase)
    factoryOf(::ValidateUsernameUseCase)
    factoryOf(::ValidatePasswordUseCase)
    factoryOf(::LoginUseCase)
    factoryOf(::LogoutUseCase)
    factoryOf(::IsUserLoggedInUseCase)
    factoryOf(::GetCurrentUserUseCase)
    factoryOf(::ObserveSessionExpiredUseCase)
    factoryOf(::GetRecipesPageUseCase)
    factoryOf(::GetRecipeDetailsUseCase)
    // Lab 9: збережені рецепти (SavedRecipesRepository приходить з platformModule)
    factoryOf(::ObserveSavedRecipesUseCase)
    factoryOf(::ObserveSavedRecipeIdsUseCase)
    factoryOf(::ToggleSavedRecipeUseCase)
    factoryOf(::RemoveSavedRecipeUseCase)
}

val presentationModule = module {
    viewModelOf(::MainViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::AuthViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::SavedViewModel)
    // id рецепта приходить з екрана через parametersOf(recipeId)
    viewModel { params -> RecipeDetailViewModel(recipeId = params.get(), getRecipeDetails = get()) }
}

val appModules = listOf(platformModule, dataModule, domainModule, presentationModule)
