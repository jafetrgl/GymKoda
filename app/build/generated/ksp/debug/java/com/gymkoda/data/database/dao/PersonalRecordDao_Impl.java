package com.gymkoda.data.database.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.gymkoda.data.database.entities.PersonalRecord;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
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
public final class PersonalRecordDao_Impl implements PersonalRecordDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<PersonalRecord> __insertionAdapterOfPersonalRecord;

  private final EntityDeletionOrUpdateAdapter<PersonalRecord> __deletionAdapterOfPersonalRecord;

  public PersonalRecordDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPersonalRecord = new EntityInsertionAdapter<PersonalRecord>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `personal_records` (`exerciseName`,`maxWeightKg`,`maxReps`,`lastUpdatedEpochDay`) VALUES (?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PersonalRecord entity) {
        statement.bindString(1, entity.getExerciseName());
        statement.bindDouble(2, entity.getMaxWeightKg());
        statement.bindLong(3, entity.getMaxReps());
        statement.bindLong(4, entity.getLastUpdatedEpochDay());
      }
    };
    this.__deletionAdapterOfPersonalRecord = new EntityDeletionOrUpdateAdapter<PersonalRecord>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `personal_records` WHERE `exerciseName` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PersonalRecord entity) {
        statement.bindString(1, entity.getExerciseName());
      }
    };
  }

  @Override
  public Object insertOrUpdate(final PersonalRecord record,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfPersonalRecord.insert(record);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final PersonalRecord record, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfPersonalRecord.handle(record);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<PersonalRecord>> getAllRecords() {
    final String _sql = "SELECT * FROM personal_records ORDER BY exerciseName ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"personal_records"}, new Callable<List<PersonalRecord>>() {
      @Override
      @NonNull
      public List<PersonalRecord> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfExerciseName = CursorUtil.getColumnIndexOrThrow(_cursor, "exerciseName");
          final int _cursorIndexOfMaxWeightKg = CursorUtil.getColumnIndexOrThrow(_cursor, "maxWeightKg");
          final int _cursorIndexOfMaxReps = CursorUtil.getColumnIndexOrThrow(_cursor, "maxReps");
          final int _cursorIndexOfLastUpdatedEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "lastUpdatedEpochDay");
          final List<PersonalRecord> _result = new ArrayList<PersonalRecord>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PersonalRecord _item;
            final String _tmpExerciseName;
            _tmpExerciseName = _cursor.getString(_cursorIndexOfExerciseName);
            final float _tmpMaxWeightKg;
            _tmpMaxWeightKg = _cursor.getFloat(_cursorIndexOfMaxWeightKg);
            final int _tmpMaxReps;
            _tmpMaxReps = _cursor.getInt(_cursorIndexOfMaxReps);
            final long _tmpLastUpdatedEpochDay;
            _tmpLastUpdatedEpochDay = _cursor.getLong(_cursorIndexOfLastUpdatedEpochDay);
            _item = new PersonalRecord(_tmpExerciseName,_tmpMaxWeightKg,_tmpMaxReps,_tmpLastUpdatedEpochDay);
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
  public Object getRecordForExercise(final String name,
      final Continuation<? super PersonalRecord> $completion) {
    final String _sql = "SELECT * FROM personal_records WHERE exerciseName = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, name);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<PersonalRecord>() {
      @Override
      @Nullable
      public PersonalRecord call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfExerciseName = CursorUtil.getColumnIndexOrThrow(_cursor, "exerciseName");
          final int _cursorIndexOfMaxWeightKg = CursorUtil.getColumnIndexOrThrow(_cursor, "maxWeightKg");
          final int _cursorIndexOfMaxReps = CursorUtil.getColumnIndexOrThrow(_cursor, "maxReps");
          final int _cursorIndexOfLastUpdatedEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "lastUpdatedEpochDay");
          final PersonalRecord _result;
          if (_cursor.moveToFirst()) {
            final String _tmpExerciseName;
            _tmpExerciseName = _cursor.getString(_cursorIndexOfExerciseName);
            final float _tmpMaxWeightKg;
            _tmpMaxWeightKg = _cursor.getFloat(_cursorIndexOfMaxWeightKg);
            final int _tmpMaxReps;
            _tmpMaxReps = _cursor.getInt(_cursorIndexOfMaxReps);
            final long _tmpLastUpdatedEpochDay;
            _tmpLastUpdatedEpochDay = _cursor.getLong(_cursorIndexOfLastUpdatedEpochDay);
            _result = new PersonalRecord(_tmpExerciseName,_tmpMaxWeightKg,_tmpMaxReps,_tmpLastUpdatedEpochDay);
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
