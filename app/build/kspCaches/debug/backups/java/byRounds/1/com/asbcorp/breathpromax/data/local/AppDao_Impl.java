package com.asbcorp.breathpromax.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.asbcorp.breathpromax.data.model.PatientEntity;
import com.asbcorp.breathpromax.data.model.SessionEntity;
import com.asbcorp.breathpromax.data.model.SessionPointEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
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
public final class AppDao_Impl implements AppDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<PatientEntity> __insertionAdapterOfPatientEntity;

  private final EntityInsertionAdapter<SessionEntity> __insertionAdapterOfSessionEntity;

  private final EntityInsertionAdapter<SessionPointEntity> __insertionAdapterOfSessionPointEntity;

  public AppDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPatientEntity = new EntityInsertionAdapter<PatientEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `patients` (`id`,`name`,`createdAt`) VALUES (nullif(?, 0),?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PatientEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindLong(3, entity.getCreatedAt());
      }
    };
    this.__insertionAdapterOfSessionEntity = new EntityInsertionAdapter<SessionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `sessions` (`id`,`patientId`,`startedAt`,`endedAt`,`durationMs`,`avgBpm`,`avgEnvelope`,`avgVariability`,`avgSignalQuality`,`aiScore`,`riskText`,`summary`,`deviceUrl`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SessionEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getPatientId());
        statement.bindLong(3, entity.getStartedAt());
        statement.bindLong(4, entity.getEndedAt());
        statement.bindLong(5, entity.getDurationMs());
        statement.bindDouble(6, entity.getAvgBpm());
        statement.bindDouble(7, entity.getAvgEnvelope());
        statement.bindDouble(8, entity.getAvgVariability());
        statement.bindDouble(9, entity.getAvgSignalQuality());
        statement.bindLong(10, entity.getAiScore());
        statement.bindString(11, entity.getRiskText());
        statement.bindString(12, entity.getSummary());
        statement.bindString(13, entity.getDeviceUrl());
      }
    };
    this.__insertionAdapterOfSessionPointEntity = new EntityInsertionAdapter<SessionPointEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `session_points` (`id`,`sessionId`,`timestamp`,`level`,`fast`,`slow`,`smoothed`,`envelope`,`threshold`,`bpm`,`variability`,`signalQuality`,`breathCycleMs`,`phase`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SessionPointEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getSessionId());
        statement.bindLong(3, entity.getTimestamp());
        statement.bindDouble(4, entity.getLevel());
        statement.bindDouble(5, entity.getFast());
        statement.bindDouble(6, entity.getSlow());
        statement.bindDouble(7, entity.getSmoothed());
        statement.bindDouble(8, entity.getEnvelope());
        statement.bindDouble(9, entity.getThreshold());
        statement.bindDouble(10, entity.getBpm());
        statement.bindDouble(11, entity.getVariability());
        statement.bindDouble(12, entity.getSignalQuality());
        statement.bindDouble(13, entity.getBreathCycleMs());
        statement.bindString(14, entity.getPhase());
      }
    };
  }

  @Override
  public Object insertPatient(final PatientEntity patient,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfPatientEntity.insertAndReturnId(patient);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertSession(final SessionEntity session,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfSessionEntity.insertAndReturnId(session);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertSessionPoints(final List<SessionPointEntity> points,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSessionPointEntity.insert(points);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<PatientEntity>> observePatients() {
    final String _sql = "SELECT * FROM patients ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"patients"}, new Callable<List<PatientEntity>>() {
      @Override
      @NonNull
      public List<PatientEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<PatientEntity> _result = new ArrayList<PatientEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PatientEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new PatientEntity(_tmpId,_tmpName,_tmpCreatedAt);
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
  public Object getPatientsOnce(final Continuation<? super List<PatientEntity>> $completion) {
    final String _sql = "SELECT * FROM patients ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<PatientEntity>>() {
      @Override
      @NonNull
      public List<PatientEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<PatientEntity> _result = new ArrayList<PatientEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PatientEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new PatientEntity(_tmpId,_tmpName,_tmpCreatedAt);
            _result.add(_item);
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
  public Flow<List<SessionEntity>> observeSessions(final Long patientId) {
    final String _sql = "\n"
            + "        SELECT s.* FROM sessions s\n"
            + "        WHERE (? IS NULL OR s.patientId = ?)\n"
            + "        ORDER BY s.startedAt DESC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    if (patientId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindLong(_argIndex, patientId);
    }
    _argIndex = 2;
    if (patientId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindLong(_argIndex, patientId);
    }
    return CoroutinesRoom.createFlow(__db, false, new String[] {"sessions"}, new Callable<List<SessionEntity>>() {
      @Override
      @NonNull
      public List<SessionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
          final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
          final int _cursorIndexOfEndedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAt");
          final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
          final int _cursorIndexOfAvgBpm = CursorUtil.getColumnIndexOrThrow(_cursor, "avgBpm");
          final int _cursorIndexOfAvgEnvelope = CursorUtil.getColumnIndexOrThrow(_cursor, "avgEnvelope");
          final int _cursorIndexOfAvgVariability = CursorUtil.getColumnIndexOrThrow(_cursor, "avgVariability");
          final int _cursorIndexOfAvgSignalQuality = CursorUtil.getColumnIndexOrThrow(_cursor, "avgSignalQuality");
          final int _cursorIndexOfAiScore = CursorUtil.getColumnIndexOrThrow(_cursor, "aiScore");
          final int _cursorIndexOfRiskText = CursorUtil.getColumnIndexOrThrow(_cursor, "riskText");
          final int _cursorIndexOfSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "summary");
          final int _cursorIndexOfDeviceUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceUrl");
          final List<SessionEntity> _result = new ArrayList<SessionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SessionEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpPatientId;
            _tmpPatientId = _cursor.getLong(_cursorIndexOfPatientId);
            final long _tmpStartedAt;
            _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
            final long _tmpEndedAt;
            _tmpEndedAt = _cursor.getLong(_cursorIndexOfEndedAt);
            final long _tmpDurationMs;
            _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
            final float _tmpAvgBpm;
            _tmpAvgBpm = _cursor.getFloat(_cursorIndexOfAvgBpm);
            final float _tmpAvgEnvelope;
            _tmpAvgEnvelope = _cursor.getFloat(_cursorIndexOfAvgEnvelope);
            final float _tmpAvgVariability;
            _tmpAvgVariability = _cursor.getFloat(_cursorIndexOfAvgVariability);
            final float _tmpAvgSignalQuality;
            _tmpAvgSignalQuality = _cursor.getFloat(_cursorIndexOfAvgSignalQuality);
            final int _tmpAiScore;
            _tmpAiScore = _cursor.getInt(_cursorIndexOfAiScore);
            final String _tmpRiskText;
            _tmpRiskText = _cursor.getString(_cursorIndexOfRiskText);
            final String _tmpSummary;
            _tmpSummary = _cursor.getString(_cursorIndexOfSummary);
            final String _tmpDeviceUrl;
            _tmpDeviceUrl = _cursor.getString(_cursorIndexOfDeviceUrl);
            _item = new SessionEntity(_tmpId,_tmpPatientId,_tmpStartedAt,_tmpEndedAt,_tmpDurationMs,_tmpAvgBpm,_tmpAvgEnvelope,_tmpAvgVariability,_tmpAvgSignalQuality,_tmpAiScore,_tmpRiskText,_tmpSummary,_tmpDeviceUrl);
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
  public Object getSessionPoints(final long sessionId,
      final Continuation<? super List<SessionPointEntity>> $completion) {
    final String _sql = "SELECT * FROM session_points WHERE sessionId = ? ORDER BY timestamp ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sessionId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SessionPointEntity>>() {
      @Override
      @NonNull
      public List<SessionPointEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "level");
          final int _cursorIndexOfFast = CursorUtil.getColumnIndexOrThrow(_cursor, "fast");
          final int _cursorIndexOfSlow = CursorUtil.getColumnIndexOrThrow(_cursor, "slow");
          final int _cursorIndexOfSmoothed = CursorUtil.getColumnIndexOrThrow(_cursor, "smoothed");
          final int _cursorIndexOfEnvelope = CursorUtil.getColumnIndexOrThrow(_cursor, "envelope");
          final int _cursorIndexOfThreshold = CursorUtil.getColumnIndexOrThrow(_cursor, "threshold");
          final int _cursorIndexOfBpm = CursorUtil.getColumnIndexOrThrow(_cursor, "bpm");
          final int _cursorIndexOfVariability = CursorUtil.getColumnIndexOrThrow(_cursor, "variability");
          final int _cursorIndexOfSignalQuality = CursorUtil.getColumnIndexOrThrow(_cursor, "signalQuality");
          final int _cursorIndexOfBreathCycleMs = CursorUtil.getColumnIndexOrThrow(_cursor, "breathCycleMs");
          final int _cursorIndexOfPhase = CursorUtil.getColumnIndexOrThrow(_cursor, "phase");
          final List<SessionPointEntity> _result = new ArrayList<SessionPointEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SessionPointEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpSessionId;
            _tmpSessionId = _cursor.getLong(_cursorIndexOfSessionId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final float _tmpLevel;
            _tmpLevel = _cursor.getFloat(_cursorIndexOfLevel);
            final float _tmpFast;
            _tmpFast = _cursor.getFloat(_cursorIndexOfFast);
            final float _tmpSlow;
            _tmpSlow = _cursor.getFloat(_cursorIndexOfSlow);
            final float _tmpSmoothed;
            _tmpSmoothed = _cursor.getFloat(_cursorIndexOfSmoothed);
            final float _tmpEnvelope;
            _tmpEnvelope = _cursor.getFloat(_cursorIndexOfEnvelope);
            final float _tmpThreshold;
            _tmpThreshold = _cursor.getFloat(_cursorIndexOfThreshold);
            final float _tmpBpm;
            _tmpBpm = _cursor.getFloat(_cursorIndexOfBpm);
            final float _tmpVariability;
            _tmpVariability = _cursor.getFloat(_cursorIndexOfVariability);
            final float _tmpSignalQuality;
            _tmpSignalQuality = _cursor.getFloat(_cursorIndexOfSignalQuality);
            final float _tmpBreathCycleMs;
            _tmpBreathCycleMs = _cursor.getFloat(_cursorIndexOfBreathCycleMs);
            final String _tmpPhase;
            _tmpPhase = _cursor.getString(_cursorIndexOfPhase);
            _item = new SessionPointEntity(_tmpId,_tmpSessionId,_tmpTimestamp,_tmpLevel,_tmpFast,_tmpSlow,_tmpSmoothed,_tmpEnvelope,_tmpThreshold,_tmpBpm,_tmpVariability,_tmpSignalQuality,_tmpBreathCycleMs,_tmpPhase);
            _result.add(_item);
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
  public Object getSession(final long sessionId,
      final Continuation<? super SessionEntity> $completion) {
    final String _sql = "SELECT * FROM sessions WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sessionId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SessionEntity>() {
      @Override
      @Nullable
      public SessionEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
          final int _cursorIndexOfStartedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAt");
          final int _cursorIndexOfEndedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAt");
          final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
          final int _cursorIndexOfAvgBpm = CursorUtil.getColumnIndexOrThrow(_cursor, "avgBpm");
          final int _cursorIndexOfAvgEnvelope = CursorUtil.getColumnIndexOrThrow(_cursor, "avgEnvelope");
          final int _cursorIndexOfAvgVariability = CursorUtil.getColumnIndexOrThrow(_cursor, "avgVariability");
          final int _cursorIndexOfAvgSignalQuality = CursorUtil.getColumnIndexOrThrow(_cursor, "avgSignalQuality");
          final int _cursorIndexOfAiScore = CursorUtil.getColumnIndexOrThrow(_cursor, "aiScore");
          final int _cursorIndexOfRiskText = CursorUtil.getColumnIndexOrThrow(_cursor, "riskText");
          final int _cursorIndexOfSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "summary");
          final int _cursorIndexOfDeviceUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "deviceUrl");
          final SessionEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpPatientId;
            _tmpPatientId = _cursor.getLong(_cursorIndexOfPatientId);
            final long _tmpStartedAt;
            _tmpStartedAt = _cursor.getLong(_cursorIndexOfStartedAt);
            final long _tmpEndedAt;
            _tmpEndedAt = _cursor.getLong(_cursorIndexOfEndedAt);
            final long _tmpDurationMs;
            _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
            final float _tmpAvgBpm;
            _tmpAvgBpm = _cursor.getFloat(_cursorIndexOfAvgBpm);
            final float _tmpAvgEnvelope;
            _tmpAvgEnvelope = _cursor.getFloat(_cursorIndexOfAvgEnvelope);
            final float _tmpAvgVariability;
            _tmpAvgVariability = _cursor.getFloat(_cursorIndexOfAvgVariability);
            final float _tmpAvgSignalQuality;
            _tmpAvgSignalQuality = _cursor.getFloat(_cursorIndexOfAvgSignalQuality);
            final int _tmpAiScore;
            _tmpAiScore = _cursor.getInt(_cursorIndexOfAiScore);
            final String _tmpRiskText;
            _tmpRiskText = _cursor.getString(_cursorIndexOfRiskText);
            final String _tmpSummary;
            _tmpSummary = _cursor.getString(_cursorIndexOfSummary);
            final String _tmpDeviceUrl;
            _tmpDeviceUrl = _cursor.getString(_cursorIndexOfDeviceUrl);
            _result = new SessionEntity(_tmpId,_tmpPatientId,_tmpStartedAt,_tmpEndedAt,_tmpDurationMs,_tmpAvgBpm,_tmpAvgEnvelope,_tmpAvgVariability,_tmpAvgSignalQuality,_tmpAiScore,_tmpRiskText,_tmpSummary,_tmpDeviceUrl);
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
