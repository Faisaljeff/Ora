package com.ora.health.ui.log;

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
public final class LogViewModel_Factory implements Factory<LogViewModel> {
  private final Provider<CycleRepository> repositoryProvider;

  private final Provider<UserPreferencesRepository> prefsRepoProvider;

  public LogViewModel_Factory(Provider<CycleRepository> repositoryProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider) {
    this.repositoryProvider = repositoryProvider;
    this.prefsRepoProvider = prefsRepoProvider;
  }

  @Override
  public LogViewModel get() {
    return newInstance(repositoryProvider.get(), prefsRepoProvider.get());
  }

  public static LogViewModel_Factory create(Provider<CycleRepository> repositoryProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider) {
    return new LogViewModel_Factory(repositoryProvider, prefsRepoProvider);
  }

  public static LogViewModel newInstance(CycleRepository repository,
      UserPreferencesRepository prefsRepo) {
    return new LogViewModel(repository, prefsRepo);
  }
}
