package com.ora.health.data.db;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.ora.health.data.model.CervicalMucus;
import com.ora.health.data.model.DailyLog;
import com.ora.health.data.model.FlowIntensity;
import com.ora.health.data.model.LhTestResult;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Float;
import java.lang.IllegalStateException;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class LogDao_Impl implements LogDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<DailyLog> __insertionAdapterOfDailyLog;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<DailyLog> __updateAdapterOfDailyLog;

  private final SharedSQLiteStatement __preparedStmtOfDeleteForDate;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public LogDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDailyLog = new EntityInsertionAdapter<DailyLog>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `daily_logs` (`id`,`date`,`flow`,`symptoms`,`symptom_severities`,`moods`,`energy_level`,`bbt`,`weight_kg`,`sleep_hours`,`cervical_mucus`,`lh_test`,`intimacy_logged`,`pain_level`,`product_count`,`passed_clots`,`clot_size`,`flooding`,`iron_taken`,`ferritin`,`pain_locations`,`pain_triggers`,`treatments`,`hot_flash_count`,`night_sweats`,`rest_day`,`notes`,`updated_at`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DailyLog entity) {
        statement.bindLong(1, entity.getId());
        final String _tmp = __converters.fromLocalDate(entity.getDate());
        if (_tmp == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, _tmp);
        }
        final String _tmp_1 = __converters.fromFlow(entity.getFlow());
        statement.bindString(3, _tmp_1);
        statement.bindString(4, entity.getSymptoms());
        statement.bindString(5, entity.getSymptomSeverities());
        statement.bindString(6, entity.getMoods());
        if (entity.getEnergyLevel() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getEnergyLevel());
        }
        if (entity.getBbt() == null) {
          statement.bindNull(8);
        } else {
          statement.bindDouble(8, entity.getBbt());
        }
        if (entity.getWeightKg() == null) {
          statement.bindNull(9);
        } else {
          statement.bindDouble(9, entity.getWeightKg());
        }
        if (entity.getSleepHours() == null) {
          statement.bindNull(10);
        } else {
          statement.bindDouble(10, entity.getSleepHours());
        }
        final String _tmp_2 = __converters.fromCervicalMucus(entity.getCervicalMucus());
        if (_tmp_2 == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, _tmp_2);
        }
        final String _tmp_3 = __converters.fromLhTest(entity.getLhTest());
        statement.bindString(12, _tmp_3);
        final int _tmp_4 = entity.getIntimacyLogged() ? 1 : 0;
        statement.bindLong(13, _tmp_4);
        if (entity.getPainLevel() == null) {
          statement.bindNull(14);
        } else {
          statement.bindLong(14, entity.getPainLevel());
        }
        if (entity.getProductCount() == null) {
          statement.bindNull(15);
        } else {
          statement.bindLong(15, entity.getProductCount());
        }
        final int _tmp_5 = entity.getPassedClots() ? 1 : 0;
        statement.bindLong(16, _tmp_5);
        statement.bindString(17, entity.getClotSize());
        final int _tmp_6 = entity.getFlooding() ? 1 : 0;
        statement.bindLong(18, _tmp_6);
        final int _tmp_7 = entity.getIronTaken() ? 1 : 0;
        statement.bindLong(19, _tmp_7);
        if (entity.getFerritin() == null) {
          statement.bindNull(20);
        } else {
          statement.bindDouble(20, entity.getFerritin());
        }
        statement.bindString(21, entity.getPainLocations());
        statement.bindString(22, entity.getPainTriggers());
        statement.bindString(23, entity.getTreatments());
        if (entity.getHotFlashCount() == null) {
          statement.bindNull(24);
        } else {
          statement.bindLong(24, entity.getHotFlashCount());
        }
        final int _tmp_8 = entity.getNightSweats() ? 1 : 0;
        statement.bindLong(25, _tmp_8);
        final int _tmp_9 = entity.getRestDay() ? 1 : 0;
        statement.bindLong(26, _tmp_9);
        if (entity.getNotes() == null) {
          statement.bindNull(27);
        } else {
          statement.bindString(27, entity.getNotes());
        }
        statement.bindLong(28, entity.getUpdatedAt());
      }
    };
    this.__updateAdapterOfDailyLog = new EntityDeletionOrUpdateAdapter<DailyLog>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `daily_logs` SET `id` = ?,`date` = ?,`flow` = ?,`symptoms` = ?,`symptom_severities` = ?,`moods` = ?,`energy_level` = ?,`bbt` = ?,`weight_kg` = ?,`sleep_hours` = ?,`cervical_mucus` = ?,`lh_test` = ?,`intimacy_logged` = ?,`pain_level` = ?,`product_count` = ?,`passed_clots` = ?,`clot_size` = ?,`flooding` = ?,`iron_taken` = ?,`ferritin` = ?,`pain_locations` = ?,`pain_triggers` = ?,`treatments` = ?,`hot_flash_count` = ?,`night_sweats` = ?,`rest_day` = ?,`notes` = ?,`updated_at` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DailyLog entity) {
        statement.bindLong(1, entity.getId());
        final String _tmp = __converters.fromLocalDate(entity.getDate());
        if (_tmp == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, _tmp);
        }
        final String _tmp_1 = __converters.fromFlow(entity.getFlow());
        statement.bindString(3, _tmp_1);
        statement.bindString(4, entity.getSymptoms());
        statement.bindString(5, entity.getSymptomSeverities());
        statement.bindString(6, entity.getMoods());
        if (entity.getEnergyLevel() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getEnergyLevel());
        }
        if (entity.getBbt() == null) {
          statement.bindNull(8);
        } else {
          statement.bindDouble(8, entity.getBbt());
        }
        if (entity.getWeightKg() == null) {
          statement.bindNull(9);
        } else {
          statement.bindDouble(9, entity.getWeightKg());
        }
        if (entity.getSleepHours() == null) {
          statement.bindNull(10);
        } else {
          statement.bindDouble(10, entity.getSleepHours());
        }
        final String _tmp_2 = __converters.fromCervicalMucus(entity.getCervicalMucus());
        if (_tmp_2 == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, _tmp_2);
        }
        final String _tmp_3 = __converters.fromLhTest(entity.getLhTest());
        statement.bindString(12, _tmp_3);
        final int _tmp_4 = entity.getIntimacyLogged() ? 1 : 0;
        statement.bindLong(13, _tmp_4);
        if (entity.getPainLevel() == null) {
          statement.bindNull(14);
        } else {
          statement.bindLong(14, entity.getPainLevel());
        }
        if (entity.getProductCount() == null) {
          statement.bindNull(15);
        } else {
          statement.bindLong(15, entity.getProductCount());
        }
        final int _tmp_5 = entity.getPassedClots() ? 1 : 0;
        statement.bindLong(16, _tmp_5);
        statement.bindString(17, entity.getClotSize());
        final int _tmp_6 = entity.getFlooding() ? 1 : 0;
        statement.bindLong(18, _tmp_6);
        final int _tmp_7 = entity.getIronTaken() ? 1 : 0;
        statement.bindLong(19, _tmp_7);
        if (entity.getFerritin() == null) {
          statement.bindNull(20);
        } else {
          statement.bindDouble(20, entity.getFerritin());
        }
        statement.bindString(21, entity.getPainLocations());
        statement.bindString(22, entity.getPainTriggers());
        statement.bindString(23, entity.getTreatments());
        if (entity.getHotFlashCount() == null) {
          statement.bindNull(24);
        } else {
          statement.bindLong(24, entity.getHotFlashCount());
        }
        final int _tmp_8 = entity.getNightSweats() ? 1 : 0;
        statement.bindLong(25, _tmp_8);
        final int _tmp_9 = entity.getRestDay() ? 1 : 0;
        statement.bindLong(26, _tmp_9);
        if (entity.getNotes() == null) {
          statement.bindNull(27);
        } else {
          statement.bindString(27, entity.getNotes());
        }
        statement.bindLong(28, entity.getUpdatedAt());
        statement.bindLong(29, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteForDate = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM daily_logs WHERE date = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM daily_logs";
        return _query;
      }
    };
  }

  @Override
  public Object upsert(final DailyLog log, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfDailyLog.insertAndReturnId(log);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final DailyLog log, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfDailyLog.handle(log);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteForDate(final LocalDate date, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteForDate.acquire();
        int _argIndex = 1;
        final String _tmp = __converters.fromLocalDate(date);
        if (_tmp == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, _tmp);
        }
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteForDate.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<DailyLog> observeForDate(final LocalDate date) {
    final String _sql = "SELECT * FROM daily_logs WHERE date = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __converters.fromLocalDate(date);
    if (_tmp == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, _tmp);
    }
    return CoroutinesRoom.createFlow(__db, false, new String[] {"daily_logs"}, new Callable<DailyLog>() {
      @Override
      @Nullable
      public DailyLog call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfFlow = CursorUtil.getColumnIndexOrThrow(_cursor, "flow");
          final int _cursorIndexOfSymptoms = CursorUtil.getColumnIndexOrThrow(_cursor, "symptoms");
          final int _cursorIndexOfSymptomSeverities = CursorUtil.getColumnIndexOrThrow(_cursor, "symptom_severities");
          final int _cursorIndexOfMoods = CursorUtil.getColumnIndexOrThrow(_cursor, "moods");
          final int _cursorIndexOfEnergyLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "energy_level");
          final int _cursorIndexOfBbt = CursorUtil.getColumnIndexOrThrow(_cursor, "bbt");
          final int _cursorIndexOfWeightKg = CursorUtil.getColumnIndexOrThrow(_cursor, "weight_kg");
          final int _cursorIndexOfSleepHours = CursorUtil.getColumnIndexOrThrow(_cursor, "sleep_hours");
          final int _cursorIndexOfCervicalMucus = CursorUtil.getColumnIndexOrThrow(_cursor, "cervical_mucus");
          final int _cursorIndexOfLhTest = CursorUtil.getColumnIndexOrThrow(_cursor, "lh_test");
          final int _cursorIndexOfIntimacyLogged = CursorUtil.getColumnIndexOrThrow(_cursor, "intimacy_logged");
          final int _cursorIndexOfPainLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "pain_level");
          final int _cursorIndexOfProductCount = CursorUtil.getColumnIndexOrThrow(_cursor, "product_count");
          final int _cursorIndexOfPassedClots = CursorUtil.getColumnIndexOrThrow(_cursor, "passed_clots");
          final int _cursorIndexOfClotSize = CursorUtil.getColumnIndexOrThrow(_cursor, "clot_size");
          final int _cursorIndexOfFlooding = CursorUtil.getColumnIndexOrThrow(_cursor, "flooding");
          final int _cursorIndexOfIronTaken = CursorUtil.getColumnIndexOrThrow(_cursor, "iron_taken");
          final int _cursorIndexOfFerritin = CursorUtil.getColumnIndexOrThrow(_cursor, "ferritin");
          final int _cursorIndexOfPainLocations = CursorUtil.getColumnIndexOrThrow(_cursor, "pain_locations");
          final int _cursorIndexOfPainTriggers = CursorUtil.getColumnIndexOrThrow(_cursor, "pain_triggers");
          final int _cursorIndexOfTreatments = CursorUtil.getColumnIndexOrThrow(_cursor, "treatments");
          final int _cursorIndexOfHotFlashCount = CursorUtil.getColumnIndexOrThrow(_cursor, "hot_flash_count");
          final int _cursorIndexOfNightSweats = CursorUtil.getColumnIndexOrThrow(_cursor, "night_sweats");
          final int _cursorIndexOfRestDay = CursorUtil.getColumnIndexOrThrow(_cursor, "rest_day");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final DailyLog _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final LocalDate _tmpDate;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfDate)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfDate);
            }
            final LocalDate _tmp_2 = __converters.toLocalDate(_tmp_1);
            if (_tmp_2 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDate', but it was NULL.");
            } else {
              _tmpDate = _tmp_2;
            }
            final FlowIntensity _tmpFlow;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfFlow);
            _tmpFlow = __converters.toFlow(_tmp_3);
            final String _tmpSymptoms;
            _tmpSymptoms = _cursor.getString(_cursorIndexOfSymptoms);
            final String _tmpSymptomSeverities;
            _tmpSymptomSeverities = _cursor.getString(_cursorIndexOfSymptomSeverities);
            final String _tmpMoods;
            _tmpMoods = _cursor.getString(_cursorIndexOfMoods);
            final Integer _tmpEnergyLevel;
            if (_cursor.isNull(_cursorIndexOfEnergyLevel)) {
              _tmpEnergyLevel = null;
            } else {
              _tmpEnergyLevel = _cursor.getInt(_cursorIndexOfEnergyLevel);
            }
            final Float _tmpBbt;
            if (_cursor.isNull(_cursorIndexOfBbt)) {
              _tmpBbt = null;
            } else {
              _tmpBbt = _cursor.getFloat(_cursorIndexOfBbt);
            }
            final Float _tmpWeightKg;
            if (_cursor.isNull(_cursorIndexOfWeightKg)) {
              _tmpWeightKg = null;
            } else {
              _tmpWeightKg = _cursor.getFloat(_cursorIndexOfWeightKg);
            }
            final Float _tmpSleepHours;
            if (_cursor.isNull(_cursorIndexOfSleepHours)) {
              _tmpSleepHours = null;
            } else {
              _tmpSleepHours = _cursor.getFloat(_cursorIndexOfSleepHours);
            }
            final CervicalMucus _tmpCervicalMucus;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfCervicalMucus)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfCervicalMucus);
            }
            _tmpCervicalMucus = __converters.toCervicalMucus(_tmp_4);
            final LhTestResult _tmpLhTest;
            final String _tmp_5;
            _tmp_5 = _cursor.getString(_cursorIndexOfLhTest);
            _tmpLhTest = __converters.toLhTest(_tmp_5);
            final boolean _tmpIntimacyLogged;
            final int _tmp_6;
            _tmp_6 = _cursor.getInt(_cursorIndexOfIntimacyLogged);
            _tmpIntimacyLogged = _tmp_6 != 0;
            final Integer _tmpPainLevel;
            if (_cursor.isNull(_cursorIndexOfPainLevel)) {
              _tmpPainLevel = null;
            } else {
              _tmpPainLevel = _cursor.getInt(_cursorIndexOfPainLevel);
            }
            final Integer _tmpProductCount;
            if (_cursor.isNull(_cursorIndexOfProductCount)) {
              _tmpProductCount = null;
            } else {
              _tmpProductCount = _cursor.getInt(_cursorIndexOfProductCount);
            }
            final boolean _tmpPassedClots;
            final int _tmp_7;
            _tmp_7 = _cursor.getInt(_cursorIndexOfPassedClots);
            _tmpPassedClots = _tmp_7 != 0;
            final String _tmpClotSize;
            _tmpClotSize = _cursor.getString(_cursorIndexOfClotSize);
            final boolean _tmpFlooding;
            final int _tmp_8;
            _tmp_8 = _cursor.getInt(_cursorIndexOfFlooding);
            _tmpFlooding = _tmp_8 != 0;
            final boolean _tmpIronTaken;
            final int _tmp_9;
            _tmp_9 = _cursor.getInt(_cursorIndexOfIronTaken);
            _tmpIronTaken = _tmp_9 != 0;
            final Float _tmpFerritin;
            if (_cursor.isNull(_cursorIndexOfFerritin)) {
              _tmpFerritin = null;
            } else {
              _tmpFerritin = _cursor.getFloat(_cursorIndexOfFerritin);
            }
            final String _tmpPainLocations;
            _tmpPainLocations = _cursor.getString(_cursorIndexOfPainLocations);
            final String _tmpPainTriggers;
            _tmpPainTriggers = _cursor.getString(_cursorIndexOfPainTriggers);
            final String _tmpTreatments;
            _tmpTreatments = _cursor.getString(_cursorIndexOfTreatments);
            final Integer _tmpHotFlashCount;
            if (_cursor.isNull(_cursorIndexOfHotFlashCount)) {
              _tmpHotFlashCount = null;
            } else {
              _tmpHotFlashCount = _cursor.getInt(_cursorIndexOfHotFlashCount);
            }
            final boolean _tmpNightSweats;
            final int _tmp_10;
            _tmp_10 = _cursor.getInt(_cursorIndexOfNightSweats);
            _tmpNightSweats = _tmp_10 != 0;
            final boolean _tmpRestDay;
            final int _tmp_11;
            _tmp_11 = _cursor.getInt(_cursorIndexOfRestDay);
            _tmpRestDay = _tmp_11 != 0;
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new DailyLog(_tmpId,_tmpDate,_tmpFlow,_tmpSymptoms,_tmpSymptomSeverities,_tmpMoods,_tmpEnergyLevel,_tmpBbt,_tmpWeightKg,_tmpSleepHours,_tmpCervicalMucus,_tmpLhTest,_tmpIntimacyLogged,_tmpPainLevel,_tmpProductCount,_tmpPassedClots,_tmpClotSize,_tmpFlooding,_tmpIronTaken,_tmpFerritin,_tmpPainLocations,_tmpPainTriggers,_tmpTreatments,_tmpHotFlashCount,_tmpNightSweats,_tmpRestDay,_tmpNotes,_tmpUpdatedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<DailyLog>> observeRecent(final int limit) {
    final String _sql = "SELECT * FROM daily_logs ORDER BY date DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"daily_logs"}, new Callable<List<DailyLog>>() {
      @Override
      @NonNull
      public List<DailyLog> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfFlow = CursorUtil.getColumnIndexOrThrow(_cursor, "flow");
          final int _cursorIndexOfSymptoms = CursorUtil.getColumnIndexOrThrow(_cursor, "symptoms");
          final int _cursorIndexOfSymptomSeverities = CursorUtil.getColumnIndexOrThrow(_cursor, "symptom_severities");
          final int _cursorIndexOfMoods = CursorUtil.getColumnIndexOrThrow(_cursor, "moods");
          final int _cursorIndexOfEnergyLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "energy_level");
          final int _cursorIndexOfBbt = CursorUtil.getColumnIndexOrThrow(_cursor, "bbt");
          final int _cursorIndexOfWeightKg = CursorUtil.getColumnIndexOrThrow(_cursor, "weight_kg");
          final int _cursorIndexOfSleepHours = CursorUtil.getColumnIndexOrThrow(_cursor, "sleep_hours");
          final int _cursorIndexOfCervicalMucus = CursorUtil.getColumnIndexOrThrow(_cursor, "cervical_mucus");
          final int _cursorIndexOfLhTest = CursorUtil.getColumnIndexOrThrow(_cursor, "lh_test");
          final int _cursorIndexOfIntimacyLogged = CursorUtil.getColumnIndexOrThrow(_cursor, "intimacy_logged");
          final int _cursorIndexOfPainLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "pain_level");
          final int _cursorIndexOfProductCount = CursorUtil.getColumnIndexOrThrow(_cursor, "product_count");
          final int _cursorIndexOfPassedClots = CursorUtil.getColumnIndexOrThrow(_cursor, "passed_clots");
          final int _cursorIndexOfClotSize = CursorUtil.getColumnIndexOrThrow(_cursor, "clot_size");
          final int _cursorIndexOfFlooding = CursorUtil.getColumnIndexOrThrow(_cursor, "flooding");
          final int _cursorIndexOfIronTaken = CursorUtil.getColumnIndexOrThrow(_cursor, "iron_taken");
          final int _cursorIndexOfFerritin = CursorUtil.getColumnIndexOrThrow(_cursor, "ferritin");
          final int _cursorIndexOfPainLocations = CursorUtil.getColumnIndexOrThrow(_cursor, "pain_locations");
          final int _cursorIndexOfPainTriggers = CursorUtil.getColumnIndexOrThrow(_cursor, "pain_triggers");
          final int _cursorIndexOfTreatments = CursorUtil.getColumnIndexOrThrow(_cursor, "treatments");
          final int _cursorIndexOfHotFlashCount = CursorUtil.getColumnIndexOrThrow(_cursor, "hot_flash_count");
          final int _cursorIndexOfNightSweats = CursorUtil.getColumnIndexOrThrow(_cursor, "night_sweats");
          final int _cursorIndexOfRestDay = CursorUtil.getColumnIndexOrThrow(_cursor, "rest_day");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final List<DailyLog> _result = new ArrayList<DailyLog>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DailyLog _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final LocalDate _tmpDate;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfDate)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfDate);
            }
            final LocalDate _tmp_1 = __converters.toLocalDate(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDate', but it was NULL.");
            } else {
              _tmpDate = _tmp_1;
            }
            final FlowIntensity _tmpFlow;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfFlow);
            _tmpFlow = __converters.toFlow(_tmp_2);
            final String _tmpSymptoms;
            _tmpSymptoms = _cursor.getString(_cursorIndexOfSymptoms);
            final String _tmpSymptomSeverities;
            _tmpSymptomSeverities = _cursor.getString(_cursorIndexOfSymptomSeverities);
            final String _tmpMoods;
            _tmpMoods = _cursor.getString(_cursorIndexOfMoods);
            final Integer _tmpEnergyLevel;
            if (_cursor.isNull(_cursorIndexOfEnergyLevel)) {
              _tmpEnergyLevel = null;
            } else {
              _tmpEnergyLevel = _cursor.getInt(_cursorIndexOfEnergyLevel);
            }
            final Float _tmpBbt;
            if (_cursor.isNull(_cursorIndexOfBbt)) {
              _tmpBbt = null;
            } else {
              _tmpBbt = _cursor.getFloat(_cursorIndexOfBbt);
            }
            final Float _tmpWeightKg;
            if (_cursor.isNull(_cursorIndexOfWeightKg)) {
              _tmpWeightKg = null;
            } else {
              _tmpWeightKg = _cursor.getFloat(_cursorIndexOfWeightKg);
            }
            final Float _tmpSleepHours;
            if (_cursor.isNull(_cursorIndexOfSleepHours)) {
              _tmpSleepHours = null;
            } else {
              _tmpSleepHours = _cursor.getFloat(_cursorIndexOfSleepHours);
            }
            final CervicalMucus _tmpCervicalMucus;
            final String _tmp_3;
            if (_cursor.isNull(_cursorIndexOfCervicalMucus)) {
              _tmp_3 = null;
            } else {
              _tmp_3 = _cursor.getString(_cursorIndexOfCervicalMucus);
            }
            _tmpCervicalMucus = __converters.toCervicalMucus(_tmp_3);
            final LhTestResult _tmpLhTest;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfLhTest);
            _tmpLhTest = __converters.toLhTest(_tmp_4);
            final boolean _tmpIntimacyLogged;
            final int _tmp_5;
            _tmp_5 = _cursor.getInt(_cursorIndexOfIntimacyLogged);
            _tmpIntimacyLogged = _tmp_5 != 0;
            final Integer _tmpPainLevel;
            if (_cursor.isNull(_cursorIndexOfPainLevel)) {
              _tmpPainLevel = null;
            } else {
              _tmpPainLevel = _cursor.getInt(_cursorIndexOfPainLevel);
            }
            final Integer _tmpProductCount;
            if (_cursor.isNull(_cursorIndexOfProductCount)) {
              _tmpProductCount = null;
            } else {
              _tmpProductCount = _cursor.getInt(_cursorIndexOfProductCount);
            }
            final boolean _tmpPassedClots;
            final int _tmp_6;
            _tmp_6 = _cursor.getInt(_cursorIndexOfPassedClots);
            _tmpPassedClots = _tmp_6 != 0;
            final String _tmpClotSize;
            _tmpClotSize = _cursor.getString(_cursorIndexOfClotSize);
            final boolean _tmpFlooding;
            final int _tmp_7;
            _tmp_7 = _cursor.getInt(_cursorIndexOfFlooding);
            _tmpFlooding = _tmp_7 != 0;
            final boolean _tmpIronTaken;
            final int _tmp_8;
            _tmp_8 = _cursor.getInt(_cursorIndexOfIronTaken);
            _tmpIronTaken = _tmp_8 != 0;
            final Float _tmpFerritin;
            if (_cursor.isNull(_cursorIndexOfFerritin)) {
              _tmpFerritin = null;
            } else {
              _tmpFerritin = _cursor.getFloat(_cursorIndexOfFerritin);
            }
            final String _tmpPainLocations;
            _tmpPainLocations = _cursor.getString(_cursorIndexOfPainLocations);
            final String _tmpPainTriggers;
            _tmpPainTriggers = _cursor.getString(_cursorIndexOfPainTriggers);
            final String _tmpTreatments;
            _tmpTreatments = _cursor.getString(_cursorIndexOfTreatments);
            final Integer _tmpHotFlashCount;
            if (_cursor.isNull(_cursorIndexOfHotFlashCount)) {
              _tmpHotFlashCount = null;
            } else {
              _tmpHotFlashCount = _cursor.getInt(_cursorIndexOfHotFlashCount);
            }
            final boolean _tmpNightSweats;
            final int _tmp_9;
            _tmp_9 = _cursor.getInt(_cursorIndexOfNightSweats);
            _tmpNightSweats = _tmp_9 != 0;
            final boolean _tmpRestDay;
            final int _tmp_10;
            _tmp_10 = _cursor.getInt(_cursorIndexOfRestDay);
            _tmpRestDay = _tmp_10 != 0;
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new DailyLog(_tmpId,_tmpDate,_tmpFlow,_tmpSymptoms,_tmpSymptomSeverities,_tmpMoods,_tmpEnergyLevel,_tmpBbt,_tmpWeightKg,_tmpSleepHours,_tmpCervicalMucus,_tmpLhTest,_tmpIntimacyLogged,_tmpPainLevel,_tmpProductCount,_tmpPassedClots,_tmpClotSize,_tmpFlooding,_tmpIronTaken,_tmpFerritin,_tmpPainLocations,_tmpPainTriggers,_tmpTreatments,_tmpHotFlashCount,_tmpNightSweats,_tmpRestDay,_tmpNotes,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<DailyLog>> observeRange(final LocalDate from, final LocalDate to) {
    final String _sql = "SELECT * FROM daily_logs WHERE date BETWEEN ? AND ? ORDER BY date ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    final String _tmp = __converters.fromLocalDate(from);
    if (_tmp == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, _tmp);
    }
    _argIndex = 2;
    final String _tmp_1 = __converters.fromLocalDate(to);
    if (_tmp_1 == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, _tmp_1);
    }
    return CoroutinesRoom.createFlow(__db, false, new String[] {"daily_logs"}, new Callable<List<DailyLog>>() {
      @Override
      @NonNull
      public List<DailyLog> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfFlow = CursorUtil.getColumnIndexOrThrow(_cursor, "flow");
          final int _cursorIndexOfSymptoms = CursorUtil.getColumnIndexOrThrow(_cursor, "symptoms");
          final int _cursorIndexOfSymptomSeverities = CursorUtil.getColumnIndexOrThrow(_cursor, "symptom_severities");
          final int _cursorIndexOfMoods = CursorUtil.getColumnIndexOrThrow(_cursor, "moods");
          final int _cursorIndexOfEnergyLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "energy_level");
          final int _cursorIndexOfBbt = CursorUtil.getColumnIndexOrThrow(_cursor, "bbt");
          final int _cursorIndexOfWeightKg = CursorUtil.getColumnIndexOrThrow(_cursor, "weight_kg");
          final int _cursorIndexOfSleepHours = CursorUtil.getColumnIndexOrThrow(_cursor, "sleep_hours");
          final int _cursorIndexOfCervicalMucus = CursorUtil.getColumnIndexOrThrow(_cursor, "cervical_mucus");
          final int _cursorIndexOfLhTest = CursorUtil.getColumnIndexOrThrow(_cursor, "lh_test");
          final int _cursorIndexOfIntimacyLogged = CursorUtil.getColumnIndexOrThrow(_cursor, "intimacy_logged");
          final int _cursorIndexOfPainLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "pain_level");
          final int _cursorIndexOfProductCount = CursorUtil.getColumnIndexOrThrow(_cursor, "product_count");
          final int _cursorIndexOfPassedClots = CursorUtil.getColumnIndexOrThrow(_cursor, "passed_clots");
          final int _cursorIndexOfClotSize = CursorUtil.getColumnIndexOrThrow(_cursor, "clot_size");
          final int _cursorIndexOfFlooding = CursorUtil.getColumnIndexOrThrow(_cursor, "flooding");
          final int _cursorIndexOfIronTaken = CursorUtil.getColumnIndexOrThrow(_cursor, "iron_taken");
          final int _cursorIndexOfFerritin = CursorUtil.getColumnIndexOrThrow(_cursor, "ferritin");
          final int _cursorIndexOfPainLocations = CursorUtil.getColumnIndexOrThrow(_cursor, "pain_locations");
          final int _cursorIndexOfPainTriggers = CursorUtil.getColumnIndexOrThrow(_cursor, "pain_triggers");
          final int _cursorIndexOfTreatments = CursorUtil.getColumnIndexOrThrow(_cursor, "treatments");
          final int _cursorIndexOfHotFlashCount = CursorUtil.getColumnIndexOrThrow(_cursor, "hot_flash_count");
          final int _cursorIndexOfNightSweats = CursorUtil.getColumnIndexOrThrow(_cursor, "night_sweats");
          final int _cursorIndexOfRestDay = CursorUtil.getColumnIndexOrThrow(_cursor, "rest_day");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final List<DailyLog> _result = new ArrayList<DailyLog>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DailyLog _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final LocalDate _tmpDate;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfDate)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfDate);
            }
            final LocalDate _tmp_3 = __converters.toLocalDate(_tmp_2);
            if (_tmp_3 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDate', but it was NULL.");
            } else {
              _tmpDate = _tmp_3;
            }
            final FlowIntensity _tmpFlow;
            final String _tmp_4;
            _tmp_4 = _cursor.getString(_cursorIndexOfFlow);
            _tmpFlow = __converters.toFlow(_tmp_4);
            final String _tmpSymptoms;
            _tmpSymptoms = _cursor.getString(_cursorIndexOfSymptoms);
            final String _tmpSymptomSeverities;
            _tmpSymptomSeverities = _cursor.getString(_cursorIndexOfSymptomSeverities);
            final String _tmpMoods;
            _tmpMoods = _cursor.getString(_cursorIndexOfMoods);
            final Integer _tmpEnergyLevel;
            if (_cursor.isNull(_cursorIndexOfEnergyLevel)) {
              _tmpEnergyLevel = null;
            } else {
              _tmpEnergyLevel = _cursor.getInt(_cursorIndexOfEnergyLevel);
            }
            final Float _tmpBbt;
            if (_cursor.isNull(_cursorIndexOfBbt)) {
              _tmpBbt = null;
            } else {
              _tmpBbt = _cursor.getFloat(_cursorIndexOfBbt);
            }
            final Float _tmpWeightKg;
            if (_cursor.isNull(_cursorIndexOfWeightKg)) {
              _tmpWeightKg = null;
            } else {
              _tmpWeightKg = _cursor.getFloat(_cursorIndexOfWeightKg);
            }
            final Float _tmpSleepHours;
            if (_cursor.isNull(_cursorIndexOfSleepHours)) {
              _tmpSleepHours = null;
            } else {
              _tmpSleepHours = _cursor.getFloat(_cursorIndexOfSleepHours);
            }
            final CervicalMucus _tmpCervicalMucus;
            final String _tmp_5;
            if (_cursor.isNull(_cursorIndexOfCervicalMucus)) {
              _tmp_5 = null;
            } else {
              _tmp_5 = _cursor.getString(_cursorIndexOfCervicalMucus);
            }
            _tmpCervicalMucus = __converters.toCervicalMucus(_tmp_5);
            final LhTestResult _tmpLhTest;
            final String _tmp_6;
            _tmp_6 = _cursor.getString(_cursorIndexOfLhTest);
            _tmpLhTest = __converters.toLhTest(_tmp_6);
            final boolean _tmpIntimacyLogged;
            final int _tmp_7;
            _tmp_7 = _cursor.getInt(_cursorIndexOfIntimacyLogged);
            _tmpIntimacyLogged = _tmp_7 != 0;
            final Integer _tmpPainLevel;
            if (_cursor.isNull(_cursorIndexOfPainLevel)) {
              _tmpPainLevel = null;
            } else {
              _tmpPainLevel = _cursor.getInt(_cursorIndexOfPainLevel);
            }
            final Integer _tmpProductCount;
            if (_cursor.isNull(_cursorIndexOfProductCount)) {
              _tmpProductCount = null;
            } else {
              _tmpProductCount = _cursor.getInt(_cursorIndexOfProductCount);
            }
            final boolean _tmpPassedClots;
            final int _tmp_8;
            _tmp_8 = _cursor.getInt(_cursorIndexOfPassedClots);
            _tmpPassedClots = _tmp_8 != 0;
            final String _tmpClotSize;
            _tmpClotSize = _cursor.getString(_cursorIndexOfClotSize);
            final boolean _tmpFlooding;
            final int _tmp_9;
            _tmp_9 = _cursor.getInt(_cursorIndexOfFlooding);
            _tmpFlooding = _tmp_9 != 0;
            final boolean _tmpIronTaken;
            final int _tmp_10;
            _tmp_10 = _cursor.getInt(_cursorIndexOfIronTaken);
            _tmpIronTaken = _tmp_10 != 0;
            final Float _tmpFerritin;
            if (_cursor.isNull(_cursorIndexOfFerritin)) {
              _tmpFerritin = null;
            } else {
              _tmpFerritin = _cursor.getFloat(_cursorIndexOfFerritin);
            }
            final String _tmpPainLocations;
            _tmpPainLocations = _cursor.getString(_cursorIndexOfPainLocations);
            final String _tmpPainTriggers;
            _tmpPainTriggers = _cursor.getString(_cursorIndexOfPainTriggers);
            final String _tmpTreatments;
            _tmpTreatments = _cursor.getString(_cursorIndexOfTreatments);
            final Integer _tmpHotFlashCount;
            if (_cursor.isNull(_cursorIndexOfHotFlashCount)) {
              _tmpHotFlashCount = null;
            } else {
              _tmpHotFlashCount = _cursor.getInt(_cursorIndexOfHotFlashCount);
            }
            final boolean _tmpNightSweats;
            final int _tmp_11;
            _tmp_11 = _cursor.getInt(_cursorIndexOfNightSweats);
            _tmpNightSweats = _tmp_11 != 0;
            final boolean _tmpRestDay;
            final int _tmp_12;
            _tmp_12 = _cursor.getInt(_cursorIndexOfRestDay);
            _tmpRestDay = _tmp_12 != 0;
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new DailyLog(_tmpId,_tmpDate,_tmpFlow,_tmpSymptoms,_tmpSymptomSeverities,_tmpMoods,_tmpEnergyLevel,_tmpBbt,_tmpWeightKg,_tmpSleepHours,_tmpCervicalMucus,_tmpLhTest,_tmpIntimacyLogged,_tmpPainLevel,_tmpProductCount,_tmpPassedClots,_tmpClotSize,_tmpFlooding,_tmpIronTaken,_tmpFerritin,_tmpPainLocations,_tmpPainTriggers,_tmpTreatments,_tmpHotFlashCount,_tmpNightSweats,_tmpRestDay,_tmpNotes,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getForDate(final LocalDate date, final Continuation<? super DailyLog> $completion) {
    final String _sql = "SELECT * FROM daily_logs WHERE date = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __converters.fromLocalDate(date);
    if (_tmp == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, _tmp);
    }
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<DailyLog>() {
      @Override
      @Nullable
      public DailyLog call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDate = CursorUtil.getColumnIndexOrThrow(_cursor, "date");
          final int _cursorIndexOfFlow = CursorUtil.getColumnIndexOrThrow(_cursor, "flow");
          final int _cursorIndexOfSymptoms = CursorUtil.getColumnIndexOrThrow(_cursor, "symptoms");
          final int _cursorIndexOfSymptomSeverities = CursorUtil.getColumnIndexOrThrow(_cursor, "symptom_severities");
          final int _cursorIndexOfMoods = CursorUtil.getColumnIndexOrThrow(_cursor, "moods");
          final int _cursorIndexOfEnergyLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "energy_level");
          final int _cursorIndexOfBbt = CursorUtil.getColumnIndexOrThrow(_cursor, "bbt");
          final int _cursorIndexOfWeightKg = CursorUtil.getColumnIndexOrThrow(_cursor, "weight_kg");
          final int _cursorIndexOfSleepHours = CursorUtil.getColumnIndexOrThrow(_cursor, "sleep_hours");
          final int _cursorIndexOfCervicalMucus = CursorUtil.getColumnIndexOrThrow(_cursor, "cervical_mucus");
          final int _cursorIndexOfLhTest = CursorUtil.getColumnIndexOrThrow(_cursor, "lh_test");
          final int _cursorIndexOfIntimacyLogged = CursorUtil.getColumnIndexOrThrow(_cursor, "intimacy_logged");
          final int _cursorIndexOfPainLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "pain_level");
          final int _cursorIndexOfProductCount = CursorUtil.getColumnIndexOrThrow(_cursor, "product_count");
          final int _cursorIndexOfPassedClots = CursorUtil.getColumnIndexOrThrow(_cursor, "passed_clots");
          final int _cursorIndexOfClotSize = CursorUtil.getColumnIndexOrThrow(_cursor, "clot_size");
          final int _cursorIndexOfFlooding = CursorUtil.getColumnIndexOrThrow(_cursor, "flooding");
          final int _cursorIndexOfIronTaken = CursorUtil.getColumnIndexOrThrow(_cursor, "iron_taken");
          final int _cursorIndexOfFerritin = CursorUtil.getColumnIndexOrThrow(_cursor, "ferritin");
          final int _cursorIndexOfPainLocations = CursorUtil.getColumnIndexOrThrow(_cursor, "pain_locations");
          final int _cursorIndexOfPainTriggers = CursorUtil.getColumnIndexOrThrow(_cursor, "pain_triggers");
          final int _cursorIndexOfTreatments = CursorUtil.getColumnIndexOrThrow(_cursor, "treatments");
          final int _cursorIndexOfHotFlashCount = CursorUtil.getColumnIndexOrThrow(_cursor, "hot_flash_count");
          final int _cursorIndexOfNightSweats = CursorUtil.getColumnIndexOrThrow(_cursor, "night_sweats");
          final int _cursorIndexOfRestDay = CursorUtil.getColumnIndexOrThrow(_cursor, "rest_day");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final DailyLog _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final LocalDate _tmpDate;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfDate)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfDate);
            }
            final LocalDate _tmp_2 = __converters.toLocalDate(_tmp_1);
            if (_tmp_2 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDate', but it was NULL.");
            } else {
              _tmpDate = _tmp_2;
            }
            final FlowIntensity _tmpFlow;
            final String _tmp_3;
            _tmp_3 = _cursor.getString(_cursorIndexOfFlow);
            _tmpFlow = __converters.toFlow(_tmp_3);
            final String _tmpSymptoms;
            _tmpSymptoms = _cursor.getString(_cursorIndexOfSymptoms);
            final String _tmpSymptomSeverities;
            _tmpSymptomSeverities = _cursor.getString(_cursorIndexOfSymptomSeverities);
            final String _tmpMoods;
            _tmpMoods = _cursor.getString(_cursorIndexOfMoods);
            final Integer _tmpEnergyLevel;
            if (_cursor.isNull(_cursorIndexOfEnergyLevel)) {
              _tmpEnergyLevel = null;
            } else {
              _tmpEnergyLevel = _cursor.getInt(_cursorIndexOfEnergyLevel);
            }
            final Float _tmpBbt;
            if (_cursor.isNull(_cursorIndexOfBbt)) {
              _tmpBbt = null;
            } else {
              _tmpBbt = _cursor.getFloat(_cursorIndexOfBbt);
            }
            final Float _tmpWeightKg;
            if (_cursor.isNull(_cursorIndexOfWeightKg)) {
              _tmpWeightKg = null;
            } else {
              _tmpWeightKg = _cursor.getFloat(_cursorIndexOfWeightKg);
            }
            final Float _tmpSleepHours;
            if (_cursor.isNull(_cursorIndexOfSleepHours)) {
              _tmpSleepHours = null;
            } else {
              _tmpSleepHours = _cursor.getFloat(_cursorIndexOfSleepHours);
            }
            final CervicalMucus _tmpCervicalMucus;
            final String _tmp_4;
            if (_cursor.isNull(_cursorIndexOfCervicalMucus)) {
              _tmp_4 = null;
            } else {
              _tmp_4 = _cursor.getString(_cursorIndexOfCervicalMucus);
            }
            _tmpCervicalMucus = __converters.toCervicalMucus(_tmp_4);
            final LhTestResult _tmpLhTest;
            final String _tmp_5;
            _tmp_5 = _cursor.getString(_cursorIndexOfLhTest);
            _tmpLhTest = __converters.toLhTest(_tmp_5);
            final boolean _tmpIntimacyLogged;
            final int _tmp_6;
            _tmp_6 = _cursor.getInt(_cursorIndexOfIntimacyLogged);
            _tmpIntimacyLogged = _tmp_6 != 0;
            final Integer _tmpPainLevel;
            if (_cursor.isNull(_cursorIndexOfPainLevel)) {
              _tmpPainLevel = null;
            } else {
              _tmpPainLevel = _cursor.getInt(_cursorIndexOfPainLevel);
            }
            final Integer _tmpProductCount;
            if (_cursor.isNull(_cursorIndexOfProductCount)) {
              _tmpProductCount = null;
            } else {
              _tmpProductCount = _cursor.getInt(_cursorIndexOfProductCount);
            }
            final boolean _tmpPassedClots;
            final int _tmp_7;
            _tmp_7 = _cursor.getInt(_cursorIndexOfPassedClots);
            _tmpPassedClots = _tmp_7 != 0;
            final String _tmpClotSize;
            _tmpClotSize = _cursor.getString(_cursorIndexOfClotSize);
            final boolean _tmpFlooding;
            final int _tmp_8;
            _tmp_8 = _cursor.getInt(_cursorIndexOfFlooding);
            _tmpFlooding = _tmp_8 != 0;
            final boolean _tmpIronTaken;
            final int _tmp_9;
            _tmp_9 = _cursor.getInt(_cursorIndexOfIronTaken);
            _tmpIronTaken = _tmp_9 != 0;
            final Float _tmpFerritin;
            if (_cursor.isNull(_cursorIndexOfFerritin)) {
              _tmpFerritin = null;
            } else {
              _tmpFerritin = _cursor.getFloat(_cursorIndexOfFerritin);
            }
            final String _tmpPainLocations;
            _tmpPainLocations = _cursor.getString(_cursorIndexOfPainLocations);
            final String _tmpPainTriggers;
            _tmpPainTriggers = _cursor.getString(_cursorIndexOfPainTriggers);
            final String _tmpTreatments;
            _tmpTreatments = _cursor.getString(_cursorIndexOfTreatments);
            final Integer _tmpHotFlashCount;
            if (_cursor.isNull(_cursorIndexOfHotFlashCount)) {
              _tmpHotFlashCount = null;
            } else {
              _tmpHotFlashCount = _cursor.getInt(_cursorIndexOfHotFlashCount);
            }
            final boolean _tmpNightSweats;
            final int _tmp_10;
            _tmp_10 = _cursor.getInt(_cursorIndexOfNightSweats);
            _tmpNightSweats = _tmp_10 != 0;
            final boolean _tmpRestDay;
            final int _tmp_11;
            _tmp_11 = _cursor.getInt(_cursorIndexOfRestDay);
            _tmpRestDay = _tmp_11 != 0;
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new DailyLog(_tmpId,_tmpDate,_tmpFlow,_tmpSymptoms,_tmpSymptomSeverities,_tmpMoods,_tmpEnergyLevel,_tmpBbt,_tmpWeightKg,_tmpSleepHours,_tmpCervicalMucus,_tmpLhTest,_tmpIntimacyLogged,_tmpPainLevel,_tmpProductCount,_tmpPassedClots,_tmpClotSize,_tmpFlooding,_tmpIronTaken,_tmpFerritin,_tmpPainLocations,_tmpPainTriggers,_tmpTreatments,_tmpHotFlashCount,_tmpNightSweats,_tmpRestDay,_tmpNotes,_tmpUpdatedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
