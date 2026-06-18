package com.ora.health.ui.onboarding;

import com.ora.health.data.repository.CycleRepository;
import com.ora.health.data.repository.UserPreferencesRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class OnboardingViewModel_Factory implements Factory<OnboardingViewModel> {
  private final Provider<UserPreferencesRepository> prefsProvider;

  private final Provider<CycleRepository> cycleRepoProvider;

  public OnboardingViewModel_Factory(Provider<UserPreferencesRepository> prefsProvider,
      Provider<CycleRepository> cycleRepoProvider) {
    this.prefsProvider = prefsProvider;
    this.cycleRepoProvider = cycleRepoProvider;
  }

  @Override
  public OnboardingViewModel get() {
    return newInstance(prefsProvider.get(), cycleRepoProvider.get());
  }

  public static OnboardingViewModel_Factory create(
      Provider<UserPreferencesRepository> prefsProvider,
      Provider<CycleRepository> cycleRepoProvider) {
    return new OnboardingViewModel_Factory(prefsProvider, cycleRepoProvider);
  }

  public static OnboardingViewModel newInstance(UserPreferencesRepository prefs,
      CycleRepository cycleRepo) {
    return new OnboardingViewModel(prefs, cycleRepo);
  }
}
