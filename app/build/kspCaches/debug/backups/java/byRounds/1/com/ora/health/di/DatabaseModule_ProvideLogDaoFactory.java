package com.ora.health.di;

import com.ora.health.data.db.LogDao;
import com.ora.health.data.db.OraDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_ProvideLogDaoFactory implements Factory<LogDao> {
  private final Provider<OraDatabase> dbProvider;

  public DatabaseModule_ProvideLogDaoFactory(Provider<OraDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public LogDao get() {
    return provideLogDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideLogDaoFactory create(Provider<OraDatabase> dbProvider) {
    return new DatabaseModule_ProvideLogDaoFactory(dbProvider);
  }

  public static LogDao provideLogDao(OraDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideLogDao(db));
  }
}
