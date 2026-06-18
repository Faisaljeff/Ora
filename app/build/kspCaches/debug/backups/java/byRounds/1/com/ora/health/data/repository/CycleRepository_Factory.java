package com.ora.health.data.repository;

import com.ora.health.data.db.CycleDao;
import com.ora.health.data.db.LogDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class CycleRepository_Factory implements Factory<CycleRepository> {
  private final Provider<CycleDao> cycleDaoProvider;

  private final Provider<LogDao> logDaoProvider;

  public CycleRepository_Factory(Provider<CycleDao> cycleDaoProvider,
      Provider<LogDao> logDaoProvider) {
    this.cycleDaoProvider = cycleDaoProvider;
    this.logDaoProvider = logDaoProvider;
  }

  @Override
  public CycleRepository get() {
    return newInstance(cycleDaoProvider.get(), logDaoProvider.get());
  }

  public static CycleRepository_Factory create(Provider<CycleDao> cycleDaoProvider,
      Provider<LogDao> logDaoProvider) {
    return new CycleRepository_Factory(cycleDaoProvider, logDaoProvider);
  }

  public static CycleRepository newInstance(CycleDao cycleDao, LogDao logDao) {
    return new CycleRepository(cycleDao, logDao);
  }
}
