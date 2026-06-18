package com.ora.health.data.db;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class OraDatabase_Impl extends OraDatabase {
  private volatile CycleDao _cycleDao;

  private volatile LogDao _logDao;

  private volatile MedicationDao _medicationDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(4) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `cycle_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `start_date` TEXT NOT NULL, `end_date` TEXT, `correction_reason` TEXT, `excluded_from_predictions` INTEGER NOT NULL, `exclusion_reason` TEXT, `notes` TEXT, `created_at` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `daily_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` TEXT NOT NULL, `flow` TEXT NOT NULL, `symptoms` TEXT NOT NULL, `symptom_severities` TEXT NOT NULL, `moods` TEXT NOT NULL, `energy_level` INTEGER, `bbt` REAL, `weight_kg` REAL, `sleep_hours` REAL, `cervical_mucus` TEXT, `lh_test` TEXT NOT NULL, `intimacy_logged` INTEGER NOT NULL, `pain_level` INTEGER, `product_count` INTEGER, `passed_clots` INTEGER NOT NULL, `clot_size` TEXT NOT NULL, `flooding` INTEGER NOT NULL, `iron_taken` INTEGER NOT NULL, `ferritin` REAL, `pain_locations` TEXT NOT NULL, `pain_triggers` TEXT NOT NULL, `treatments` TEXT NOT NULL, `hot_flash_count` INTEGER, `night_sweats` INTEGER NOT NULL, `rest_day` INTEGER NOT NULL, `notes` TEXT, `updated_at` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `medications` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `type` TEXT NOT NULL, `time_of_day` TEXT NOT NULL, `reminder_enabled` INTEGER NOT NULL, `created_at` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'c9c21a5880aa1e34174317b598299dc6')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `cycle_entries`");
        db.execSQL("DROP TABLE IF EXISTS `daily_logs`");
        db.execSQL("DROP TABLE IF EXISTS `medications`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsCycleEntries = new HashMap<String, TableInfo.Column>(8);
        _columnsCycleEntries.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCycleEntries.put("start_date", new TableInfo.Column("start_date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCycleEntries.put("end_date", new TableInfo.Column("end_date", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCycleEntries.put("correction_reason", new TableInfo.Column("correction_reason", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCycleEntries.put("excluded_from_predictions", new TableInfo.Column("excluded_from_predictions", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCycleEntries.put("exclusion_reason", new TableInfo.Column("exclusion_reason", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCycleEntries.put("notes", new TableInfo.Column("notes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCycleEntries.put("created_at", new TableInfo.Column("created_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCycleEntries = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCycleEntries = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCycleEntries = new TableInfo("cycle_entries", _columnsCycleEntries, _foreignKeysCycleEntries, _indicesCycleEntries);
        final TableInfo _existingCycleEntries = TableInfo.read(db, "cycle_entries");
        if (!_infoCycleEntries.equals(_existingCycleEntries)) {
          return new RoomOpenHelper.ValidationResult(false, "cycle_entries(com.ora.health.data.model.CycleEntry).\n"
                  + " Expected:\n" + _infoCycleEntries + "\n"
                  + " Found:\n" + _existingCycleEntries);
        }
        final HashMap<String, TableInfo.Column> _columnsDailyLogs = new HashMap<String, TableInfo.Column>(28);
        _columnsDailyLogs.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("date", new TableInfo.Column("date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("flow", new TableInfo.Column("flow", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("symptoms", new TableInfo.Column("symptoms", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("symptom_severities", new TableInfo.Column("symptom_severities", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("moods", new TableInfo.Column("moods", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("energy_level", new TableInfo.Column("energy_level", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("bbt", new TableInfo.Column("bbt", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("weight_kg", new TableInfo.Column("weight_kg", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("sleep_hours", new TableInfo.Column("sleep_hours", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("cervical_mucus", new TableInfo.Column("cervical_mucus", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("lh_test", new TableInfo.Column("lh_test", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("intimacy_logged", new TableInfo.Column("intimacy_logged", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("pain_level", new TableInfo.Column("pain_level", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("product_count", new TableInfo.Column("product_count", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("passed_clots", new TableInfo.Column("passed_clots", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("clot_size", new TableInfo.Column("clot_size", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("flooding", new TableInfo.Column("flooding", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("iron_taken", new TableInfo.Column("iron_taken", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("ferritin", new TableInfo.Column("ferritin", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("pain_locations", new TableInfo.Column("pain_locations", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("pain_triggers", new TableInfo.Column("pain_triggers", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("treatments", new TableInfo.Column("treatments", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("hot_flash_count", new TableInfo.Column("hot_flash_count", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("night_sweats", new TableInfo.Column("night_sweats", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("rest_day", new TableInfo.Column("rest_day", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("notes", new TableInfo.Column("notes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDailyLogs.put("updated_at", new TableInfo.Column("updated_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDailyLogs = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesDailyLogs = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoDailyLogs = new TableInfo("daily_logs", _columnsDailyLogs, _foreignKeysDailyLogs, _indicesDailyLogs);
        final TableInfo _existingDailyLogs = TableInfo.read(db, "daily_logs");
        if (!_infoDailyLogs.equals(_existingDailyLogs)) {
          return new RoomOpenHelper.ValidationResult(false, "daily_logs(com.ora.health.data.model.DailyLog).\n"
                  + " Expected:\n" + _infoDailyLogs + "\n"
                  + " Found:\n" + _existingDailyLogs);
        }
        final HashMap<String, TableInfo.Column> _columnsMedications = new HashMap<String, TableInfo.Column>(6);
        _columnsMedications.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("time_of_day", new TableInfo.Column("time_of_day", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("reminder_enabled", new TableInfo.Column("reminder_enabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("created_at", new TableInfo.Column("created_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMedications = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMedications = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoMedications = new TableInfo("medications", _columnsMedications, _foreignKeysMedications, _indicesMedications);
        final TableInfo _existingMedications = TableInfo.read(db, "medications");
        if (!_infoMedications.equals(_existingMedications)) {
          return new RoomOpenHelper.ValidationResult(false, "medications(com.ora.health.data.model.Medication).\n"
                  + " Expected:\n" + _infoMedications + "\n"
                  + " Found:\n" + _existingMedications);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "c9c21a5880aa1e34174317b598299dc6", "c2748ce085b0d03b1443c53175ceb50b");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "cycle_entries","daily_logs","medications");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `cycle_entries`");
      _db.execSQL("DELETE FROM `daily_logs`");
      _db.execSQL("DELETE FROM `medications`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(CycleDao.class, CycleDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(LogDao.class, LogDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(MedicationDao.class, MedicationDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public CycleDao cycleDao() {
    if (_cycleDao != null) {
      return _cycleDao;
    } else {
      synchronized(this) {
        if(_cycleDao == null) {
          _cycleDao = new CycleDao_Impl(this);
        }
        return _cycleDao;
      }
    }
  }

  @Override
  public LogDao logDao() {
    if (_logDao != null) {
      return _logDao;
    } else {
      synchronized(this) {
        if(_logDao == null) {
          _logDao = new LogDao_Impl(this);
        }
        return _logDao;
      }
    }
  }

  @Override
  public MedicationDao medicationDao() {
    if (_medicationDao != null) {
      return _medicationDao;
    } else {
      synchronized(this) {
        if(_medicationDao == null) {
          _medicationDao = new MedicationDao_Impl(this);
        }
        return _medicationDao;
      }
    }
  }
}
