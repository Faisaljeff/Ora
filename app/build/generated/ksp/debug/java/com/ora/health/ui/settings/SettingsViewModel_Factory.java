package com.ora.health.ui.settings;

import com.ora.health.data.export.ExportManager;
import com.ora.health.data.export.ImportManager;
import com.ora.health.data.repository.CycleRepository;
import com.ora.health.data.repository.MedicationRepository;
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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<UserPreferencesRepository> prefsRepoProvider;

  private final Provider<CycleRepository> cycleRepoProvider;

  private final Provider<MedicationRepository> medicationRepoProvider;

  private final Provider<ExportManager> exportManagerProvider;

  private final Provider<ImportManager> importManagerProvider;

  private final Provider<ReminderScheduler> reminderSchedulerProvider;

  private final Provider<PredictionEngine> predictionEngineProvider;

  public SettingsViewModel_Factory(Provider<UserPreferencesRepository> prefsRepoProvider,
      Provider<CycleRepository> cycleRepoProvider,
      Provider<MedicationRepository> medicationRepoProvider,
      Provider<ExportManager> exportManagerProvider, Provider<ImportManager> importManagerProvider,
      Provider<ReminderScheduler> reminderSchedulerProvider,
      Provider<PredictionEngine> predictionEngineProvider) {
    this.prefsRepoProvider = prefsRepoProvider;
    this.cycleRepoProvider = cycleRepoProvider;
    this.medicationRepoProvider = medicationRepoProvider;
    this.exportManagerProvider = exportManagerProvider;
    this.importManagerProvider = importManagerProvider;
    this.reminderSchedulerProvider = reminderSchedulerProvider;
    this.predictionEngineProvider = predictionEngineProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(prefsRepoProvider.get(), cycleRepoProvider.get(), medicationRepoProvider.get(), exportManagerProvider.get(), importManagerProvider.get(), reminderSchedulerProvider.get(), predictionEngineProvider.get());
  }

  public static SettingsViewModel_Factory create(
      Provider<UserPreferencesRepository> prefsRepoProvider,
      Provider<CycleRepository> cycleRepoProvider,
      Provider<MedicationRepository> medicationRepoProvider,
      Provider<ExportManager> exportManagerProvider, Provider<ImportManager> importManagerProvider,
      Provider<ReminderScheduler> reminderSchedulerProvider,
      Provider<PredictionEngine> predictionEngineProvider) {
    return new SettingsViewModel_Factory(prefsRepoProvider, cycleRepoProvider, medicationRepoProvider, exportManagerProvider, importManagerProvider, reminderSchedulerProvider, predictionEngineProvider);
  }

  public static SettingsViewModel newInstance(UserPreferencesRepository prefsRepo,
      CycleRepository cycleRepo, MedicationRepository medicationRepo, ExportManager exportManager,
      ImportManager importManager, ReminderScheduler reminderScheduler,
      PredictionEngine predictionEngine) {
    return new SettingsViewModel(prefsRepo, cycleRepo, medicationRepo, exportManager, importManager, reminderScheduler, predictionEngine);
  }
}
