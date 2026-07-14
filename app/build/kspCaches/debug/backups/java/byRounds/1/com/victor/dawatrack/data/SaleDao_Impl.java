package com.victor.dawatrack.data;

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
import java.lang.Class;
import java.lang.Double;
import java.lang.Exception;
import java.lang.Integer;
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
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class SaleDao_Impl implements SaleDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Receipt> __insertionAdapterOfReceipt;

  private final EntityInsertionAdapter<SaleItem> __insertionAdapterOfSaleItem;

  public SaleDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfReceipt = new EntityInsertionAdapter<Receipt>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `receipts` (`id`,`receiptNo`,`sellerId`,`sellerName`,`method`,`paymentRef`,`total`,`totalCost`,`profit`,`shiftId`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Receipt entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getReceiptNo());
        statement.bindLong(3, entity.getSellerId());
        statement.bindString(4, entity.getSellerName());
        statement.bindString(5, entity.getMethod());
        statement.bindString(6, entity.getPaymentRef());
        statement.bindDouble(7, entity.getTotal());
        statement.bindDouble(8, entity.getTotalCost());
        statement.bindDouble(9, entity.getProfit());
        if (entity.getShiftId() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getShiftId());
        }
        statement.bindLong(11, entity.getCreatedAt());
      }
    };
    this.__insertionAdapterOfSaleItem = new EntityInsertionAdapter<SaleItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `sale_items` (`id`,`receiptId`,`productId`,`productName`,`qty`,`unitPrice`,`unitCost`,`lineTotal`,`lineProfit`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SaleItem entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getReceiptId());
        statement.bindLong(3, entity.getProductId());
        statement.bindString(4, entity.getProductName());
        statement.bindDouble(5, entity.getQty());
        statement.bindDouble(6, entity.getUnitPrice());
        statement.bindDouble(7, entity.getUnitCost());
        statement.bindDouble(8, entity.getLineTotal());
        statement.bindDouble(9, entity.getLineProfit());
      }
    };
  }

  @Override
  public Object insertReceipt(final Receipt receipt, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfReceipt.insertAndReturnId(receipt);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertItem(final SaleItem item, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfSaleItem.insertAndReturnId(item);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Receipt>> allReceipts() {
    final String _sql = "SELECT * FROM receipts ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"receipts"}, new Callable<List<Receipt>>() {
      @Override
      @NonNull
      public List<Receipt> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfReceiptNo = CursorUtil.getColumnIndexOrThrow(_cursor, "receiptNo");
          final int _cursorIndexOfSellerId = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerId");
          final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
          final int _cursorIndexOfMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "method");
          final int _cursorIndexOfPaymentRef = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentRef");
          final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
          final int _cursorIndexOfTotalCost = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCost");
          final int _cursorIndexOfProfit = CursorUtil.getColumnIndexOrThrow(_cursor, "profit");
          final int _cursorIndexOfShiftId = CursorUtil.getColumnIndexOrThrow(_cursor, "shiftId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Receipt> _result = new ArrayList<Receipt>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Receipt _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpReceiptNo;
            _tmpReceiptNo = _cursor.getString(_cursorIndexOfReceiptNo);
            final long _tmpSellerId;
            _tmpSellerId = _cursor.getLong(_cursorIndexOfSellerId);
            final String _tmpSellerName;
            _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
            final String _tmpMethod;
            _tmpMethod = _cursor.getString(_cursorIndexOfMethod);
            final String _tmpPaymentRef;
            _tmpPaymentRef = _cursor.getString(_cursorIndexOfPaymentRef);
            final double _tmpTotal;
            _tmpTotal = _cursor.getDouble(_cursorIndexOfTotal);
            final double _tmpTotalCost;
            _tmpTotalCost = _cursor.getDouble(_cursorIndexOfTotalCost);
            final double _tmpProfit;
            _tmpProfit = _cursor.getDouble(_cursorIndexOfProfit);
            final Long _tmpShiftId;
            if (_cursor.isNull(_cursorIndexOfShiftId)) {
              _tmpShiftId = null;
            } else {
              _tmpShiftId = _cursor.getLong(_cursorIndexOfShiftId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new Receipt(_tmpId,_tmpReceiptNo,_tmpSellerId,_tmpSellerName,_tmpMethod,_tmpPaymentRef,_tmpTotal,_tmpTotalCost,_tmpProfit,_tmpShiftId,_tmpCreatedAt);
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
  public Flow<List<Receipt>> receiptsBySeller(final long sellerId) {
    final String _sql = "SELECT * FROM receipts WHERE sellerId = ? ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, sellerId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"receipts"}, new Callable<List<Receipt>>() {
      @Override
      @NonNull
      public List<Receipt> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfReceiptNo = CursorUtil.getColumnIndexOrThrow(_cursor, "receiptNo");
          final int _cursorIndexOfSellerId = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerId");
          final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
          final int _cursorIndexOfMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "method");
          final int _cursorIndexOfPaymentRef = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentRef");
          final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
          final int _cursorIndexOfTotalCost = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCost");
          final int _cursorIndexOfProfit = CursorUtil.getColumnIndexOrThrow(_cursor, "profit");
          final int _cursorIndexOfShiftId = CursorUtil.getColumnIndexOrThrow(_cursor, "shiftId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Receipt> _result = new ArrayList<Receipt>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Receipt _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpReceiptNo;
            _tmpReceiptNo = _cursor.getString(_cursorIndexOfReceiptNo);
            final long _tmpSellerId;
            _tmpSellerId = _cursor.getLong(_cursorIndexOfSellerId);
            final String _tmpSellerName;
            _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
            final String _tmpMethod;
            _tmpMethod = _cursor.getString(_cursorIndexOfMethod);
            final String _tmpPaymentRef;
            _tmpPaymentRef = _cursor.getString(_cursorIndexOfPaymentRef);
            final double _tmpTotal;
            _tmpTotal = _cursor.getDouble(_cursorIndexOfTotal);
            final double _tmpTotalCost;
            _tmpTotalCost = _cursor.getDouble(_cursorIndexOfTotalCost);
            final double _tmpProfit;
            _tmpProfit = _cursor.getDouble(_cursorIndexOfProfit);
            final Long _tmpShiftId;
            if (_cursor.isNull(_cursorIndexOfShiftId)) {
              _tmpShiftId = null;
            } else {
              _tmpShiftId = _cursor.getLong(_cursorIndexOfShiftId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new Receipt(_tmpId,_tmpReceiptNo,_tmpSellerId,_tmpSellerName,_tmpMethod,_tmpPaymentRef,_tmpTotal,_tmpTotalCost,_tmpProfit,_tmpShiftId,_tmpCreatedAt);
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
  public Object receiptById(final long id, final Continuation<? super Receipt> $completion) {
    final String _sql = "SELECT * FROM receipts WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Receipt>() {
      @Override
      @Nullable
      public Receipt call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfReceiptNo = CursorUtil.getColumnIndexOrThrow(_cursor, "receiptNo");
          final int _cursorIndexOfSellerId = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerId");
          final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
          final int _cursorIndexOfMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "method");
          final int _cursorIndexOfPaymentRef = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentRef");
          final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
          final int _cursorIndexOfTotalCost = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCost");
          final int _cursorIndexOfProfit = CursorUtil.getColumnIndexOrThrow(_cursor, "profit");
          final int _cursorIndexOfShiftId = CursorUtil.getColumnIndexOrThrow(_cursor, "shiftId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final Receipt _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpReceiptNo;
            _tmpReceiptNo = _cursor.getString(_cursorIndexOfReceiptNo);
            final long _tmpSellerId;
            _tmpSellerId = _cursor.getLong(_cursorIndexOfSellerId);
            final String _tmpSellerName;
            _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
            final String _tmpMethod;
            _tmpMethod = _cursor.getString(_cursorIndexOfMethod);
            final String _tmpPaymentRef;
            _tmpPaymentRef = _cursor.getString(_cursorIndexOfPaymentRef);
            final double _tmpTotal;
            _tmpTotal = _cursor.getDouble(_cursorIndexOfTotal);
            final double _tmpTotalCost;
            _tmpTotalCost = _cursor.getDouble(_cursorIndexOfTotalCost);
            final double _tmpProfit;
            _tmpProfit = _cursor.getDouble(_cursorIndexOfProfit);
            final Long _tmpShiftId;
            if (_cursor.isNull(_cursorIndexOfShiftId)) {
              _tmpShiftId = null;
            } else {
              _tmpShiftId = _cursor.getLong(_cursorIndexOfShiftId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new Receipt(_tmpId,_tmpReceiptNo,_tmpSellerId,_tmpSellerName,_tmpMethod,_tmpPaymentRef,_tmpTotal,_tmpTotalCost,_tmpProfit,_tmpShiftId,_tmpCreatedAt);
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
  public Object itemsFor(final long receiptId,
      final Continuation<? super List<SaleItem>> $completion) {
    final String _sql = "SELECT * FROM sale_items WHERE receiptId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, receiptId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SaleItem>>() {
      @Override
      @NonNull
      public List<SaleItem> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfReceiptId = CursorUtil.getColumnIndexOrThrow(_cursor, "receiptId");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfProductName = CursorUtil.getColumnIndexOrThrow(_cursor, "productName");
          final int _cursorIndexOfQty = CursorUtil.getColumnIndexOrThrow(_cursor, "qty");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfUnitCost = CursorUtil.getColumnIndexOrThrow(_cursor, "unitCost");
          final int _cursorIndexOfLineTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "lineTotal");
          final int _cursorIndexOfLineProfit = CursorUtil.getColumnIndexOrThrow(_cursor, "lineProfit");
          final List<SaleItem> _result = new ArrayList<SaleItem>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SaleItem _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpReceiptId;
            _tmpReceiptId = _cursor.getLong(_cursorIndexOfReceiptId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final String _tmpProductName;
            _tmpProductName = _cursor.getString(_cursorIndexOfProductName);
            final double _tmpQty;
            _tmpQty = _cursor.getDouble(_cursorIndexOfQty);
            final double _tmpUnitPrice;
            _tmpUnitPrice = _cursor.getDouble(_cursorIndexOfUnitPrice);
            final double _tmpUnitCost;
            _tmpUnitCost = _cursor.getDouble(_cursorIndexOfUnitCost);
            final double _tmpLineTotal;
            _tmpLineTotal = _cursor.getDouble(_cursorIndexOfLineTotal);
            final double _tmpLineProfit;
            _tmpLineProfit = _cursor.getDouble(_cursorIndexOfLineProfit);
            _item = new SaleItem(_tmpId,_tmpReceiptId,_tmpProductId,_tmpProductName,_tmpQty,_tmpUnitPrice,_tmpUnitCost,_tmpLineTotal,_tmpLineProfit);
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
  public Object countForDay(final long dayStart, final long dayEnd,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM receipts WHERE createdAt >= ? AND createdAt < ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, dayStart);
    _argIndex = 2;
    _statement.bindLong(_argIndex, dayEnd);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
  public Object cashTotalForShift(final long shiftId,
      final Continuation<? super Double> $completion) {
    final String _sql = "SELECT IFNULL(SUM(total),0) FROM receipts WHERE shiftId = ? AND method = 'CASH'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, shiftId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Double>() {
      @Override
      @NonNull
      public Double call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Double _result;
          if (_cursor.moveToFirst()) {
            final double _tmp;
            _tmp = _cursor.getDouble(0);
            _result = _tmp;
          } else {
            _result = 0.0;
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
  public Object receiptsSince(final long from,
      final Continuation<? super List<Receipt>> $completion) {
    final String _sql = "SELECT * FROM receipts WHERE createdAt >= ? ORDER BY createdAt";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, from);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Receipt>>() {
      @Override
      @NonNull
      public List<Receipt> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfReceiptNo = CursorUtil.getColumnIndexOrThrow(_cursor, "receiptNo");
          final int _cursorIndexOfSellerId = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerId");
          final int _cursorIndexOfSellerName = CursorUtil.getColumnIndexOrThrow(_cursor, "sellerName");
          final int _cursorIndexOfMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "method");
          final int _cursorIndexOfPaymentRef = CursorUtil.getColumnIndexOrThrow(_cursor, "paymentRef");
          final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
          final int _cursorIndexOfTotalCost = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCost");
          final int _cursorIndexOfProfit = CursorUtil.getColumnIndexOrThrow(_cursor, "profit");
          final int _cursorIndexOfShiftId = CursorUtil.getColumnIndexOrThrow(_cursor, "shiftId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Receipt> _result = new ArrayList<Receipt>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Receipt _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpReceiptNo;
            _tmpReceiptNo = _cursor.getString(_cursorIndexOfReceiptNo);
            final long _tmpSellerId;
            _tmpSellerId = _cursor.getLong(_cursorIndexOfSellerId);
            final String _tmpSellerName;
            _tmpSellerName = _cursor.getString(_cursorIndexOfSellerName);
            final String _tmpMethod;
            _tmpMethod = _cursor.getString(_cursorIndexOfMethod);
            final String _tmpPaymentRef;
            _tmpPaymentRef = _cursor.getString(_cursorIndexOfPaymentRef);
            final double _tmpTotal;
            _tmpTotal = _cursor.getDouble(_cursorIndexOfTotal);
            final double _tmpTotalCost;
            _tmpTotalCost = _cursor.getDouble(_cursorIndexOfTotalCost);
            final double _tmpProfit;
            _tmpProfit = _cursor.getDouble(_cursorIndexOfProfit);
            final Long _tmpShiftId;
            if (_cursor.isNull(_cursorIndexOfShiftId)) {
              _tmpShiftId = null;
            } else {
              _tmpShiftId = _cursor.getLong(_cursorIndexOfShiftId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new Receipt(_tmpId,_tmpReceiptNo,_tmpSellerId,_tmpSellerName,_tmpMethod,_tmpPaymentRef,_tmpTotal,_tmpTotalCost,_tmpProfit,_tmpShiftId,_tmpCreatedAt);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
