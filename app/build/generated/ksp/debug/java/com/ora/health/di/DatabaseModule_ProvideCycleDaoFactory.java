package com.ora.health.di;

import com.ora.health.data.db.CycleDao;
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
public final class DatabaseModule_ProvideCycleDaoFactory implements Factory<CycleDao> {
  private final Provider<OraDatabase> dbProvider;

  public DatabaseModule_ProvideCycleDaoFactory(Provider<OraDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public CycleDao get() {
    return provideCycleDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideCycleDaoFactory create(Provider<OraDatabase> dbProvider) {
    return new DatabaseModule_ProvideCycleDaoFactory(dbProvider);
  }

  public static CycleDao provideCycleDao(OraDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideCycleDao(db));
  }
}
