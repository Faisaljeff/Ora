package com.ora.health.ui.calendar;

import com.ora.health.data.repository.CycleRepository;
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
public final class CalendarViewModel_Factory implements Factory<CalendarViewModel> {
  private final Provider<CycleRepository> repositoryProvider;

  private final Provider<PredictionEngine> predictionEngineProvider;

  public CalendarViewModel_Factory(Provider<CycleRepository> repositoryProvider,
      Provider<PredictionEngine> predictionEngineProvider) {
    this.repositoryProvider = repositoryProvider;
    this.predictionEngineProvider = predictionEngineProvider;
  }

  @Override
  public CalendarViewModel get() {
    return newInstance(repositoryProvider.get(), predictionEngineProvider.get());
  }

  public static CalendarViewModel_Factory create(Provider<CycleRepository> repositoryProvider,
      Provider<PredictionEngine> predictionEngineProvider) {
    return new CalendarViewModel_Factory(repositoryProvider, predictionEngineProvider);
  }

  public static CalendarViewModel newInstance(CycleRepository repository,
      PredictionEngine predictionEngine) {
    return new CalendarViewModel(repository, predictionEngine);
  }
}
