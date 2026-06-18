package com.ora.health.di;

import com.ora.health.data.db.MedicationDao;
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
public final class DatabaseModule_ProvideMedicationDaoFactory implements Factory<MedicationDao> {
  private final Provider<OraDatabase> dbProvider;

  public DatabaseModule_ProvideMedicationDaoFactory(Provider<OraDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public MedicationDao get() {
    return provideMedicationDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideMedicationDaoFactory create(
      Provider<OraDatabase> dbProvider) {
    return new DatabaseModule_ProvideMedicationDaoFactory(dbProvider);
  }

  public static MedicationDao provideMedicationDao(OraDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideMedicationDao(db));
  }
}
