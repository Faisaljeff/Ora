package com.ora.health.ui.insights;

import com.ora.health.data.repository.CycleRepository;
import com.ora.health.data.repository.UserPreferencesRepository;
import com.ora.health.domain.prediction.PredictionEngine;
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
public final class InsightsViewModel_Factory implements Factory<InsightsViewModel> {
  private final Provider<CycleRepository> repositoryProvider;

  private final Provider<UserPreferencesRepository> prefsRepoProvider;

  private final Provider<PredictionEngine> predictionEngineProvider;

  public InsightsViewModel_Factory(Provider<CycleRepository> repositoryProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider,
      Provider<PredictionEngine> predictionEngineProvider) {
    this.repositoryProvider = repositoryProvider;
    this.prefsRepoProvider = prefsRepoProvider;
    this.predictionEngineProvider = predictionEngineProvider;
  }

  @Override
  public InsightsViewModel get() {
    return newInstance(repositoryProvider.get(), prefsRepoProvider.get(), predictionEngineProvider.get());
  }

  public static InsightsViewModel_Factory create(Provider<CycleRepository> repositoryProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider,
      Provider<PredictionEngine> predictionEngineProvider) {
    return new InsightsViewModel_Factory(repositoryProvider, prefsRepoProvider, predictionEngineProvider);
  }

  public static InsightsViewModel newInstance(CycleRepository repository,
      UserPreferencesRepository prefsRepo, PredictionEngine predictionEngine) {
    return new InsightsViewModel(repository, prefsRepo, predictionEngine);
  }
}
