package com.ora.health.di;

import android.content.Context;
import com.ora.health.data.db.OraDatabase;
import com.ora.health.data.security.DatabaseKeyManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
public final class DatabaseModule_ProvideDatabaseFactory implements Factory<OraDatabase> {
  private final Provider<Context> contextProvider;

  private final Provider<DatabaseKeyManager> keyManagerProvider;

  public DatabaseModule_ProvideDatabaseFactory(Provider<Context> contextProvider,
      Provider<DatabaseKeyManager> keyManagerProvider) {
    this.contextProvider = contextProvider;
    this.keyManagerProvider = keyManagerProvider;
  }

  @Override
  public OraDatabase get() {
    return provideDatabase(contextProvider.get(), keyManagerProvider.get());
  }

  public static DatabaseModule_ProvideDatabaseFactory create(Provider<Context> contextProvider,
      Provider<DatabaseKeyManager> keyManagerProvider) {
    return new DatabaseModule_ProvideDatabaseFactory(contextProvider, keyManagerProvider);
  }

  public static OraDatabase provideDatabase(Context context, DatabaseKeyManager keyManager) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideDatabase(context, keyManager));
  }
}
