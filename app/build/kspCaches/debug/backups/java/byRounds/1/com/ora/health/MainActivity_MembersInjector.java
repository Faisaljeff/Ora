package com.ora.health;

import com.ora.health.data.repository.UserPreferencesRepository;
import com.ora.health.ui.lock.AppLockManager;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class MainActivity_MembersInjector implements MembersInjector<MainActivity> {
  private final Provider<UserPreferencesRepository> userPreferencesRepositoryProvider;

  private final Provider<AppLockManager> appLockManagerProvider;

  public MainActivity_MembersInjector(
      Provider<UserPreferencesRepository> userPreferencesRepositoryProvider,
      Provider<AppLockManager> appLockManagerProvider) {
    this.userPreferencesRepositoryProvider = userPreferencesRepositoryProvider;
    this.appLockManagerProvider = appLockManagerProvider;
  }

  public static MembersInjector<MainActivity> create(
      Provider<UserPreferencesRepository> userPreferencesRepositoryProvider,
      Provider<AppLockManager> appLockManagerProvider) {
    return new MainActivity_MembersInjector(userPreferencesRepositoryProvider, appLockManagerProvider);
  }

  @Override
  public void injectMembers(MainActivity instance) {
    injectUserPreferencesRepository(instance, userPreferencesRepositoryProvider.get());
    injectAppLockManager(instance, appLockManagerProvider.get());
  }

  @InjectedFieldSignature("com.ora.health.MainActivity.userPreferencesRepository")
  public static void injectUserPreferencesRepository(MainActivity instance,
      UserPreferencesRepository userPreferencesRepository) {
    instance.userPreferencesRepository = userPreferencesRepository;
  }

  @InjectedFieldSignature("com.ora.health.MainActivity.appLockManager")
  public static void injectAppLockManager(MainActivity instance, AppLockManager appLockManager) {
    instance.appLockManager = appLockManager;
  }
}
