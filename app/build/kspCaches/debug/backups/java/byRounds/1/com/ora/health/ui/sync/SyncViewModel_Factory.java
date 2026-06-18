package com.ora.health.ui.sync;

import com.ora.health.data.repository.UserPreferencesRepository;
import com.ora.health.data.sync.AuthRepository;
import com.ora.health.data.sync.SyncRepository;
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
public final class SyncViewModel_Factory implements Factory<SyncViewModel> {
  private final Provider<AuthRepository> authRepositoryProvider;

  private final Provider<SyncRepository> syncRepositoryProvider;

  private final Provider<UserPreferencesRepository> prefsRepoProvider;

  public SyncViewModel_Factory(Provider<AuthRepository> authRepositoryProvider,
      Provider<SyncRepository> syncRepositoryProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider) {
    this.authRepositoryProvider = authRepositoryProvider;
    this.syncRepositoryProvider = syncRepositoryProvider;
    this.prefsRepoProvider = prefsRepoProvider;
  }

  @Override
  public SyncViewModel get() {
    return newInstance(authRepositoryProvider.get(), syncRepositoryProvider.get(), prefsRepoProvider.get());
  }

  public static SyncViewModel_Factory create(Provider<AuthRepository> authRepositoryProvider,
      Provider<SyncRepository> syncRepositoryProvider,
      Provider<UserPreferencesRepository> prefsRepoProvider) {
    return new SyncViewModel_Factory(authRepositoryProvider, syncRepositoryProvider, prefsRepoProvider);
  }

  public static SyncViewModel newInstance(AuthRepository authRepository,
      SyncRepository syncRepository, UserPreferencesRepository prefsRepo) {
    return new SyncViewModel(authRepository, syncRepository, prefsRepo);
  }
}
