package com.ora.health.domain.prediction;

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
public final class PredictionEngine_Factory implements Factory<PredictionEngine> {
  @Override
  public PredictionEngine get() {
    return newInstance();
  }

  public static PredictionEngine_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static PredictionEngine newInstance() {
    return new PredictionEngine();
  }

  private static final class InstanceHolder {
    private static final PredictionEngine_Factory INSTANCE = new PredictionEngine_Factory();
  }
}
