package com.ora.health.data.sync;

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
public final class OraEncryptionManager_Factory implements Factory<OraEncryptionManager> {
  @Override
  public OraEncryptionManager get() {
    return newInstance();
  }

  public static OraEncryptionManager_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static OraEncryptionManager newInstance() {
    return new OraEncryptionManager();
  }

  private static final class InstanceHolder {
    private static final OraEncryptionManager_Factory INSTANCE = new OraEncryptionManager_Factory();
  }
}
