package com.victor.dawatrack.data;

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
import java.lang.Class;
import java.lang.Double;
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
public final class ShiftDao_Impl implements ShiftDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Shift> __insertionAdapterOfShift;

  private final EntityDeletionOrUpdateAdapter<Shift> __updateAdapterOfShift;

  public ShiftDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfShift = new EntityInsertionAdapter<Shift>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `shifts` (`id`,`sellerId`,`sellerName`,`openingFloat`,`openedAt`,`closedAt`,`declaredCash`,`expectedCash`,`variance`,`status`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Shift entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getSellerId());
        statement.bindString(3, entity.getSellerName());
        statement.bindDouble(4, entity.getOpeningFloat());
        statement.bindLong(5, entity.getOpenedAt());
        if (entity.getClosedAt() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getClosedAt());
        }
        if (entity.getDeclaredCash() == null) {
          statement.bindNull(7);
        } else {
          statement.bindDouble(7, entity.getDeclaredCash());
        }
        if (entity.getExpectedCash() == null) {
          statement.bindNull(8);
        } else {
          statement.bindDouble(8, entity.getExpectedCash());
        }
        if (entity.getVariance() == null) {
          statement.bindNull(9);
        } else {
          statement.bindDouble(9, entity.getVariance());
        }
        statement.bindString(10, entity.getStatus());
      }
    };
    this.__updateAdapterOfShift = new EntityDeletionOrUpdateAdapter<Shift>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `shifts` SET `id` = ?,`sellerId` = ?,`sellerName` = ?,`openingFloat` = ?,`openedAt` = ?,`closedAt` = ?,`declaredCash` = ?,`expectedCash` = ?,`variance` = ?,`status` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Shift entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getSellerId());
        statement.bindString(3, entity.getSellerName());
        statement.bindDouble(4, entity.getOpeningFloat());
        statement.bindLong(5, entity.getOpenedAt());
        if (entity.getClosedAt() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getClosedAt());
        }
        if (entity.getDeclaredCash() == null) {
          statement.bindNull(7);
        } else {
          statement.bindDouble(7, entity.getDeclaredCash());
        }
        if (entity.getExpectedCash() == null) {
          statement.bindNull(8);
        } else {
          statement.bindDouble(8, entity.getExpectedCash());
        }
        if (entity.getVariance() == null) {
          statement.bindNull(9);
        } else {
          statement.bindDouble(9, entity.getVariance());
        }
        statement.bindString(10, entity.getStatus());
        statement.bindLong(11, entity.getId());
      }
    };
  }

  @Override
  public Object insert(final Shift shift, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfShift.insertAndReturnId(shift);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final Shift shift, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfShift.handle(shift);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object openShiftFor(final long sellerId, final Continuation<? super Shift> $completion) {
    final String _sql = "SELECT * FROM shifts WHERE sellerId = ? AND status = 'OPEN' LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sellerId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Shift>() {
      @Override
      @Nullable
      public Shift call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSellerId = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerId");
          final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
          final int _cursorIndexOfOpeningFloat = CursorUtil.getColumnIndexOrThrow(_cursor, "openingFloat");
          final int _cursorIndexOfOpenedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "openedAt");
          final int _cursorIndexOfClosedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "closedAt");
          final int _cursorIndexOfDeclaredCash = CursorUtil.getColumnIndexOrThrow(_cursor, "declaredCash");
          final int _cursorIndexOfExpectedCash = CursorUtil.getColumnIndexOrThrow(_cursor, "expectedCash");
          final int _cursorIndexOfVariance = CursorUtil.getColumnIndexOrThrow(_cursor, "variance");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final Shift _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpSellerId;
            _tmpSellerId = _cursor.getLong(_cursorIndexOfSellerId);
            final String _tmpSellerName;
            _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
            final double _tmpOpeningFloat;
            _tmpOpeningFloat = _cursor.getDouble(_cursorIndexOfOpeningFloat);
            final long _tmpOpenedAt;
            _tmpOpenedAt = _cursor.getLong(_cursorIndexOfOpenedAt);
            final Long _tmpClosedAt;
            if (_cursor.isNull(_cursorIndexOfClosedAt)) {
              _tmpClosedAt = null;
            } else {
              _tmpClosedAt = _cursor.getLong(_cursorIndexOfClosedAt);
            }
            final Double _tmpDeclaredCash;
            if (_cursor.isNull(_cursorIndexOfDeclaredCash)) {
              _tmpDeclaredCash = null;
            } else {
              _tmpDeclaredCash = _cursor.getDouble(_cursorIndexOfDeclaredCash);
            }
            final Double _tmpExpectedCash;
            if (_cursor.isNull(_cursorIndexOfExpectedCash)) {
              _tmpExpectedCash = null;
            } else {
              _tmpExpectedCash = _cursor.getDouble(_cursorIndexOfExpectedCash);
            }
            final Double _tmpVariance;
            if (_cursor.isNull(_cursorIndexOfVariance)) {
              _tmpVariance = null;
            } else {
              _tmpVariance = _cursor.getDouble(_cursorIndexOfVariance);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            _result = new Shift(_tmpId,_tmpSellerId,_tmpSellerName,_tmpOpeningFloat,_tmpOpenedAt,_tmpClosedAt,_tmpDeclaredCash,_tmpExpectedCash,_tmpVariance,_tmpStatus);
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
  public Flow<Shift> openShiftFlow(final long sellerId) {
    final String _sql = "SELECT * FROM shifts WHERE sellerId = ? AND status = 'OPEN' LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sellerId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"shifts"}, new Callable<Shift>() {
      @Override
      @Nullable
      public Shift call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSellerId = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerId");
          final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
          final int _cursorIndexOfOpeningFloat = CursorUtil.getColumnIndexOrThrow(_cursor, "openingFloat");
          final int _cursorIndexOfOpenedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "openedAt");
          final int _cursorIndexOfClosedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "closedAt");
          final int _cursorIndexOfDeclaredCash = CursorUtil.getColumnIndexOrThrow(_cursor, "declaredCash");
          final int _cursorIndexOfExpectedCash = CursorUtil.getColumnIndexOrThrow(_cursor, "expectedCash");
          final int _cursorIndexOfVariance = CursorUtil.getColumnIndexOrThrow(_cursor, "variance");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final Shift _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpSellerId;
            _tmpSellerId = _cursor.getLong(_cursorIndexOfSellerId);
            final String _tmpSellerName;
            _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
            final double _tmpOpeningFloat;
            _tmpOpeningFloat = _cursor.getDouble(_cursorIndexOfOpeningFloat);
            final long _tmpOpenedAt;
            _tmpOpenedAt = _cursor.getLong(_cursorIndexOfOpenedAt);
            final Long _tmpClosedAt;
            if (_cursor.isNull(_cursorIndexOfClosedAt)) {
              _tmpClosedAt = null;
            } else {
              _tmpClosedAt = _cursor.getLong(_cursorIndexOfClosedAt);
            }
            final Double _tmpDeclaredCash;
            if (_cursor.isNull(_cursorIndexOfDeclaredCash)) {
              _tmpDeclaredCash = null;
            } else {
              _tmpDeclaredCash = _cursor.getDouble(_cursorIndexOfDeclaredCash);
            }
            final Double _tmpExpectedCash;
            if (_cursor.isNull(_cursorIndexOfExpectedCash)) {
              _tmpExpectedCash = null;
            } else {
              _tmpExpectedCash = _cursor.getDouble(_cursorIndexOfExpectedCash);
            }
            final Double _tmpVariance;
            if (_cursor.isNull(_cursorIndexOfVariance)) {
              _tmpVariance = null;
            } else {
              _tmpVariance = _cursor.getDouble(_cursorIndexOfVariance);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            _result = new Shift(_tmpId,_tmpSellerId,_tmpSellerName,_tmpOpeningFloat,_tmpOpenedAt,_tmpClosedAt,_tmpDeclaredCash,_tmpExpectedCash,_tmpVariance,_tmpStatus);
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
  public Flow<List<Shift>> all() {
    final String _sql = "SELECT * FROM shifts ORDER BY openedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"shifts"}, new Callable<List<Shift>>() {
      @Override
      @NonNull
      public List<Shift> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSellerId = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerId");
          final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
          final int _cursorIndexOfOpeningFloat = CursorUtil.getColumnIndexOrThrow(_cursor, "openingFloat");
          final int _cursorIndexOfOpenedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "openedAt");
          final int _cursorIndexOfClosedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "closedAt");
          final int _cursorIndexOfDeclaredCash = CursorUtil.getColumnIndexOrThrow(_cursor, "declaredCash");
          final int _cursorIndexOfExpectedCash = CursorUtil.getColumnIndexOrThrow(_cursor, "expectedCash");
          final int _cursorIndexOfVariance = CursorUtil.getColumnIndexOrThrow(_cursor, "variance");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final List<Shift> _result = new ArrayList<Shift>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Shift _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpSellerId;
            _tmpSellerId = _cursor.getLong(_cursorIndexOfSellerId);
            final String _tmpSellerName;
            _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
            final double _tmpOpeningFloat;
            _tmpOpeningFloat = _cursor.getDouble(_cursorIndexOfOpeningFloat);
            final long _tmpOpenedAt;
            _tmpOpenedAt = _cursor.getLong(_cursorIndexOfOpenedAt);
            final Long _tmpClosedAt;
            if (_cursor.isNull(_cursorIndexOfClosedAt)) {
              _tmpClosedAt = null;
            } else {
              _tmpClosedAt = _cursor.getLong(_cursorIndexOfClosedAt);
            }
            final Double _tmpDeclaredCash;
            if (_cursor.isNull(_cursorIndexOfDeclaredCash)) {
              _tmpDeclaredCash = null;
            } else {
              _tmpDeclaredCash = _cursor.getDouble(_cursorIndexOfDeclaredCash);
            }
            final Double _tmpExpectedCash;
            if (_cursor.isNull(_cursorIndexOfExpectedCash)) {
              _tmpExpectedCash = null;
            } else {
              _tmpExpectedCash = _cursor.getDouble(_cursorIndexOfExpectedCash);
            }
            final Double _tmpVariance;
            if (_cursor.isNull(_cursorIndexOfVariance)) {
              _tmpVariance = null;
            } else {
              _tmpVariance = _cursor.getDouble(_cursorIndexOfVariance);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            _item = new Shift(_tmpId,_tmpSellerId,_tmpSellerName,_tmpOpeningFloat,_tmpOpenedAt,_tmpClosedAt,_tmpDeclaredCash,_tmpExpectedCash,_tmpVariance,_tmpStatus);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
