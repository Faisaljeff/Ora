package com.ora.health.ui.lock;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class AppLockManager_Factory implements Factory<AppLockManager> {
  @Override
  public AppLockManager get() {
    return newInstance();
  }

  public static AppLockManager_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static AppLockManager newInstance() {
    return new AppLockManager();
  }

  private static final class InstanceHolder {
    private static final AppLockManager_Factory INSTANCE = new AppLockManager_Factory();
  }
}
