package com.ora.health.ui.today;

import android.content.Context;
import com.ora.health.data.export.ExportManager;
import com.ora.health.data.repository.CycleRepository;
import com.ora.health.data.repository.UserPreferencesRepository;
import com.ora.health.domain.prediction.PredictionEngine;
import com.ora.health.notification.ReminderScheduler;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class TodayViewModel_Factory implements Factory<TodayViewModel> {
  private final Provider<CycleRepository> repositoryProvider;

  private final Provider<PredictionEngine> predictionEngineProvider;

  private final Provider<ReminderScheduler> reminderSchedulerProvider;

  private final Provider<UserPreferencesRepository> prefsRepoProvider;

  private final Provider<ExportManager> exportManagerProvider;

  private final Provider<Context> appContextProvider;

  public TodayViewModel_Factory(Provider<CycleRepository> repositoryProvider,
      Provider<PredictionEngine> predictionEngineProvider,
      Provider<ReminderScheduler> reminderSchedulerProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider,
      Provider<ExportManager> exportManagerProvider, Provider<Context> appContextProvider) {
    this.repositoryProvider = repositoryProvider;
    this.predictionEngineProvider = predictionEngineProvider;
    this.reminderSchedulerProvider = reminderSchedulerProvider;
    this.prefsRepoProvider = prefsRepoProvider;
    this.exportManagerProvider = exportManagerProvider;
    this.appContextProvider = appContextProvider;
  }

  @Override
  public TodayViewModel get() {
    return newInstance(repositoryProvider.get(), predictionEngineProvider.get(), reminderSchedulerProvider.get(), prefsRepoProvider.get(), exportManagerProvider.get(), appContextProvider.get());
  }

  public static TodayViewModel_Factory create(Provider<CycleRepository> repositoryProvider,
      Provider<PredictionEngine> predictionEngineProvider,
      Provider<ReminderScheduler> reminderSchedulerProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider,
      Provider<ExportManager> exportManagerProvider, Provider<Context> appContextProvider) {
    return new TodayViewModel_Factory(repositoryProvider, predictionEngineProvider, reminderSchedulerProvider, prefsRepoProvider, exportManagerProvider, appContextProvider);
  }

  public static TodayViewModel newInstance(CycleRepository repository,
      PredictionEngine predictionEngine, ReminderScheduler reminderScheduler,
      UserPreferencesRepository prefsRepo, ExportManager exportManager, Context appContext) {
    return new TodayViewModel(repository, predictionEngine, reminderScheduler, prefsRepo, exportManager, appContext);
  }
}
