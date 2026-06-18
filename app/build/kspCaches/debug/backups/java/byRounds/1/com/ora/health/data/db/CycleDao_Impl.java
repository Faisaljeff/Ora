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
import com.ora.health.data.model.CycleEntry;
import java.lang.Class;
import java.lang.Exception;
import java.lang.IllegalStateException;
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
public final class CycleDao_Impl implements CycleDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CycleEntry> __insertionAdapterOfCycleEntry;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<CycleEntry> __updateAdapterOfCycleEntry;

  private final SharedSQLiteStatement __preparedStmtOfSetEndDate;

  private final SharedSQLiteStatement __preparedStmtOfSetCorrectionReason;

  private final SharedSQLiteStatement __preparedStmtOfSetExcluded;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public CycleDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCycleEntry = new EntityInsertionAdapter<CycleEntry>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `cycle_entries` (`id`,`start_date`,`end_date`,`correction_reason`,`excluded_from_predictions`,`exclusion_reason`,`notes`,`created_at`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CycleEntry entity) {
        statement.bindLong(1, entity.getId());
        final String _tmp = __converters.fromLocalDate(entity.getStartDate());
        if (_tmp == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, _tmp);
        }
        final String _tmp_1 = __converters.fromLocalDate(entity.getEndDate());
        if (_tmp_1 == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, _tmp_1);
        }
        if (entity.getCorrectionReason() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getCorrectionReason());
        }
        final int _tmp_2 = entity.getExcludedFromPredictions() ? 1 : 0;
        statement.bindLong(5, _tmp_2);
        if (entity.getExclusionReason() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getExclusionReason());
        }
        if (entity.getNotes() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getNotes());
        }
        statement.bindLong(8, entity.getCreatedAt());
      }
    };
    this.__updateAdapterOfCycleEntry = new EntityDeletionOrUpdateAdapter<CycleEntry>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `cycle_entries` SET `id` = ?,`start_date` = ?,`end_date` = ?,`correction_reason` = ?,`excluded_from_predictions` = ?,`exclusion_reason` = ?,`notes` = ?,`created_at` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CycleEntry entity) {
        statement.bindLong(1, entity.getId());
        final String _tmp = __converters.fromLocalDate(entity.getStartDate());
        if (_tmp == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, _tmp);
        }
        final String _tmp_1 = __converters.fromLocalDate(entity.getEndDate());
        if (_tmp_1 == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, _tmp_1);
        }
        if (entity.getCorrectionReason() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getCorrectionReason());
        }
        final int _tmp_2 = entity.getExcludedFromPredictions() ? 1 : 0;
        statement.bindLong(5, _tmp_2);
        if (entity.getExclusionReason() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getExclusionReason());
        }
        if (entity.getNotes() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getNotes());
        }
        statement.bindLong(8, entity.getCreatedAt());
        statement.bindLong(9, entity.getId());
      }
    };
    this.__preparedStmtOfSetEndDate = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE cycle_entries SET end_date = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetCorrectionReason = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE cycle_entries SET correction_reason = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetExcluded = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE cycle_entries SET excluded_from_predictions = ?, exclusion_reason = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM cycle_entries WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM cycle_entries";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final CycleEntry entry, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfCycleEntry.insertAndReturnId(entry);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final CycleEntry entry, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfCycleEntry.handle(entry);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object setEndDate(final long id, final LocalDate endDate,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetEndDate.acquire();
        int _argIndex = 1;
        final String _tmp = __converters.fromLocalDate(endDate);
        if (_tmp == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, _tmp);
        }
        _argIndex = 2;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfSetEndDate.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object setCorrectionReason(final long id, final String reason,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetCorrectionReason.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, reason);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfSetCorrectionReason.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object setExcluded(final long id, final boolean excluded, final String reason,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetExcluded.acquire();
        int _argIndex = 1;
        final int _tmp = excluded ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        if (reason == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, reason);
        }
        _argIndex = 3;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfSetExcluded.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteById(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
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
          __preparedStmtOfDeleteById.release(_stmt);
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
  public Flow<List<CycleEntry>> observeAll() {
    final String _sql = "SELECT * FROM cycle_entries ORDER BY start_date DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"cycle_entries"}, new Callable<List<CycleEntry>>() {
      @Override
      @NonNull
      public List<CycleEntry> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "start_date");
          final int _cursorIndexOfEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "end_date");
          final int _cursorIndexOfCorrectionReason = CursorUtil.getColumnIndexOrThrow(_cursor, "correction_reason");
          final int _cursorIndexOfExcludedFromPredictions = CursorUtil.getColumnIndexOrThrow(_cursor, "excluded_from_predictions");
          final int _cursorIndexOfExclusionReason = CursorUtil.getColumnIndexOrThrow(_cursor, "exclusion_reason");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final List<CycleEntry> _result = new ArrayList<CycleEntry>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CycleEntry _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final LocalDate _tmpStartDate;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfStartDate)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfStartDate);
            }
            final LocalDate _tmp_1 = __converters.toLocalDate(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDate', but it was NULL.");
            } else {
              _tmpStartDate = _tmp_1;
            }
            final LocalDate _tmpEndDate;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfEndDate)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfEndDate);
            }
            _tmpEndDate = __converters.toLocalDate(_tmp_2);
            final String _tmpCorrectionReason;
            if (_cursor.isNull(_cursorIndexOfCorrectionReason)) {
              _tmpCorrectionReason = null;
            } else {
              _tmpCorrectionReason = _cursor.getString(_cursorIndexOfCorrectionReason);
            }
            final boolean _tmpExcludedFromPredictions;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfExcludedFromPredictions);
            _tmpExcludedFromPredictions = _tmp_3 != 0;
            final String _tmpExclusionReason;
            if (_cursor.isNull(_cursorIndexOfExclusionReason)) {
              _tmpExclusionReason = null;
            } else {
              _tmpExclusionReason = _cursor.getString(_cursorIndexOfExclusionReason);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new CycleEntry(_tmpId,_tmpStartDate,_tmpEndDate,_tmpCorrectionReason,_tmpExcludedFromPredictions,_tmpExclusionReason,_tmpNotes,_tmpCreatedAt);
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
  public Flow<List<CycleEntry>> observeRecent(final int limit) {
    final String _sql = "SELECT * FROM cycle_entries ORDER BY start_date DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"cycle_entries"}, new Callable<List<CycleEntry>>() {
      @Override
      @NonNull
      public List<CycleEntry> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "start_date");
          final int _cursorIndexOfEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "end_date");
          final int _cursorIndexOfCorrectionReason = CursorUtil.getColumnIndexOrThrow(_cursor, "correction_reason");
          final int _cursorIndexOfExcludedFromPredictions = CursorUtil.getColumnIndexOrThrow(_cursor, "excluded_from_predictions");
          final int _cursorIndexOfExclusionReason = CursorUtil.getColumnIndexOrThrow(_cursor, "exclusion_reason");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final List<CycleEntry> _result = new ArrayList<CycleEntry>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CycleEntry _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final LocalDate _tmpStartDate;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfStartDate)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfStartDate);
            }
            final LocalDate _tmp_1 = __converters.toLocalDate(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDate', but it was NULL.");
            } else {
              _tmpStartDate = _tmp_1;
            }
            final LocalDate _tmpEndDate;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfEndDate)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfEndDate);
            }
            _tmpEndDate = __converters.toLocalDate(_tmp_2);
            final String _tmpCorrectionReason;
            if (_cursor.isNull(_cursorIndexOfCorrectionReason)) {
              _tmpCorrectionReason = null;
            } else {
              _tmpCorrectionReason = _cursor.getString(_cursorIndexOfCorrectionReason);
            }
            final boolean _tmpExcludedFromPredictions;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfExcludedFromPredictions);
            _tmpExcludedFromPredictions = _tmp_3 != 0;
            final String _tmpExclusionReason;
            if (_cursor.isNull(_cursorIndexOfExclusionReason)) {
              _tmpExclusionReason = null;
            } else {
              _tmpExclusionReason = _cursor.getString(_cursorIndexOfExclusionReason);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new CycleEntry(_tmpId,_tmpStartDate,_tmpEndDate,_tmpCorrectionReason,_tmpExcludedFromPredictions,_tmpExclusionReason,_tmpNotes,_tmpCreatedAt);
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
  public Object getByStartDate(final LocalDate date,
      final Continuation<? super CycleEntry> $completion) {
    final String _sql = "SELECT * FROM cycle_entries WHERE start_date = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __converters.fromLocalDate(date);
    if (_tmp == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, _tmp);
    }
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CycleEntry>() {
      @Override
      @Nullable
      public CycleEntry call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "start_date");
          final int _cursorIndexOfEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "end_date");
          final int _cursorIndexOfCorrectionReason = CursorUtil.getColumnIndexOrThrow(_cursor, "correction_reason");
          final int _cursorIndexOfExcludedFromPredictions = CursorUtil.getColumnIndexOrThrow(_cursor, "excluded_from_predictions");
          final int _cursorIndexOfExclusionReason = CursorUtil.getColumnIndexOrThrow(_cursor, "exclusion_reason");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final CycleEntry _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final LocalDate _tmpStartDate;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfStartDate)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfStartDate);
            }
            final LocalDate _tmp_2 = __converters.toLocalDate(_tmp_1);
            if (_tmp_2 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDate', but it was NULL.");
            } else {
              _tmpStartDate = _tmp_2;
            }
            final LocalDate _tmpEndDate;
            final String _tmp_3;
            if (_cursor.isNull(_cursorIndexOfEndDate)) {
              _tmp_3 = null;
            } else {
              _tmp_3 = _cursor.getString(_cursorIndexOfEndDate);
            }
            _tmpEndDate = __converters.toLocalDate(_tmp_3);
            final String _tmpCorrectionReason;
            if (_cursor.isNull(_cursorIndexOfCorrectionReason)) {
              _tmpCorrectionReason = null;
            } else {
              _tmpCorrectionReason = _cursor.getString(_cursorIndexOfCorrectionReason);
            }
            final boolean _tmpExcludedFromPredictions;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfExcludedFromPredictions);
            _tmpExcludedFromPredictions = _tmp_4 != 0;
            final String _tmpExclusionReason;
            if (_cursor.isNull(_cursorIndexOfExclusionReason)) {
              _tmpExclusionReason = null;
            } else {
              _tmpExclusionReason = _cursor.getString(_cursorIndexOfExclusionReason);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new CycleEntry(_tmpId,_tmpStartDate,_tmpEndDate,_tmpCorrectionReason,_tmpExcludedFromPredictions,_tmpExclusionReason,_tmpNotes,_tmpCreatedAt);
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

  @Override
  public Object getOngoingPeriod(final Continuation<? super CycleEntry> $completion) {
    final String _sql = "SELECT * FROM cycle_entries WHERE end_date IS NULL ORDER BY start_date DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CycleEntry>() {
      @Override
      @Nullable
      public CycleEntry call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "start_date");
          final int _cursorIndexOfEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "end_date");
          final int _cursorIndexOfCorrectionReason = CursorUtil.getColumnIndexOrThrow(_cursor, "correction_reason");
          final int _cursorIndexOfExcludedFromPredictions = CursorUtil.getColumnIndexOrThrow(_cursor, "excluded_from_predictions");
          final int _cursorIndexOfExclusionReason = CursorUtil.getColumnIndexOrThrow(_cursor, "exclusion_reason");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final CycleEntry _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final LocalDate _tmpStartDate;
            final String _tmp;
            if (_cursor.isNull(_cursorIndexOfStartDate)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getString(_cursorIndexOfStartDate);
            }
            final LocalDate _tmp_1 = __converters.toLocalDate(_tmp);
            if (_tmp_1 == null) {
              throw new IllegalStateException("Expected NON-NULL 'java.time.LocalDate', but it was NULL.");
            } else {
              _tmpStartDate = _tmp_1;
            }
            final LocalDate _tmpEndDate;
            final String _tmp_2;
            if (_cursor.isNull(_cursorIndexOfEndDate)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getString(_cursorIndexOfEndDate);
            }
            _tmpEndDate = __converters.toLocalDate(_tmp_2);
            final String _tmpCorrectionReason;
            if (_cursor.isNull(_cursorIndexOfCorrectionReason)) {
              _tmpCorrectionReason = null;
            } else {
              _tmpCorrectionReason = _cursor.getString(_cursorIndexOfCorrectionReason);
            }
            final boolean _tmpExcludedFromPredictions;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfExcludedFromPredictions);
            _tmpExcludedFromPredictions = _tmp_3 != 0;
            final String _tmpExclusionReason;
            if (_cursor.isNull(_cursorIndexOfExclusionReason)) {
              _tmpExclusionReason = null;
            } else {
              _tmpExclusionReason = _cursor.getString(_cursorIndexOfExclusionReason);
            }
            final String _tmpNotes;
            if (_cursor.isNull(_cursorIndexOfNotes)) {
              _tmpNotes = null;
            } else {
              _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new CycleEntry(_tmpId,_tmpStartDate,_tmpEndDate,_tmpCorrectionReason,_tmpExcludedFromPredictions,_tmpExclusionReason,_tmpNotes,_tmpCreatedAt);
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
