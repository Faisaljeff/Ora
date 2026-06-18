package com.ora.health.data.sync;

import com.ora.health.data.repository.CycleRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import io.github.jan.supabase.SupabaseClient;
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
public final class SyncRepository_Factory implements Factory<SyncRepository> {
  private final Provider<SupabaseClient> supabaseProvider;

  private final Provider<CycleRepository> cycleRepositoryProvider;

  private final Provider<OraEncryptionManager> encryptionManagerProvider;

  public SyncRepository_Factory(Provider<SupabaseClient> supabaseProvider,
      Provider<CycleRepository> cycleRepositoryProvider,
      Provider<OraEncryptionManager> encryptionManagerProvider) {
    this.supabaseProvider = supabaseProvider;
    this.cycleRepositoryProvider = cycleRepositoryProvider;
    this.encryptionManagerProvider = encryptionManagerProvider;
  }

  @Override
  public SyncRepository get() {
    return newInstance(supabaseProvider.get(), cycleRepositoryProvider.get(), encryptionManagerProvider.get());
  }

  public static SyncRepository_Factory create(Provider<SupabaseClient> supabaseProvider,
      Provider<CycleRepository> cycleRepositoryProvider,
      Provider<OraEncryptionManager> encryptionManagerProvider) {
    return new SyncRepository_Factory(supabaseProvider, cycleRepositoryProvider, encryptionManagerProvider);
  }

  public static SyncRepository newInstance(SupabaseClient supabase, CycleRepository cycleRepository,
      OraEncryptionManager encryptionManager) {
    return new SyncRepository(supabase, cycleRepository, encryptionManager);
  }
}
