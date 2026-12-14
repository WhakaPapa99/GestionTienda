package com.example.gestiontienda.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.gestiontienda.model.ItemCarrito;

import java.util.ArrayList;
import java.util.List;

public class CarritoDao {

    private final FreshMarketDbHelper dbHelper;

    public CarritoDao(Context context) {
        this.dbHelper = new FreshMarketDbHelper(context);
    }

    public void agregarOIncrementar(int productoId, String nombre, double precio, int cantidad, String imagenUrl) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            int existente = 0;
            try (Cursor cursor = db.query(
                    FreshMarketDbHelper.TABLE_CARRITO,
                    new String[]{FreshMarketDbHelper.COL_CART_CANTIDAD},
                    FreshMarketDbHelper.COL_CART_PRODUCTO_ID + " = ?",
                    new String[]{String.valueOf(productoId)},
                    null, null, null)) {
                if (cursor.moveToFirst()) {
                    existente = cursor.getInt(0);
                }
            }

            ContentValues values = new ContentValues();
            values.put(FreshMarketDbHelper.COL_CART_NOMBRE, nombre);
            values.put(FreshMarketDbHelper.COL_CART_PRECIO, precio);
            values.put(FreshMarketDbHelper.COL_CART_IMAGEN_URL, imagenUrl == null ? "" : imagenUrl);

            if (existente > 0) {
                values.put(FreshMarketDbHelper.COL_CART_CANTIDAD, existente + cantidad);
                db.update(
                        FreshMarketDbHelper.TABLE_CARRITO,
                        values,
                        FreshMarketDbHelper.COL_CART_PRODUCTO_ID + " = ?",
                        new String[]{String.valueOf(productoId)}
                );
            } else {
                values.put(FreshMarketDbHelper.COL_CART_PRODUCTO_ID, productoId);
                values.put(FreshMarketDbHelper.COL_CART_CANTIDAD, cantidad);
                db.insert(FreshMarketDbHelper.TABLE_CARRITO, null, values);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public List<ItemCarrito> obtenerTodos() {
        List<ItemCarrito> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                FreshMarketDbHelper.TABLE_CARRITO,
                null,
                null,
                null,
                null,
                null,
                FreshMarketDbHelper.COL_CART_ID_LOCAL + " ASC")) {
            int idxIdLocal = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_CART_ID_LOCAL);
            int idxProdId = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_CART_PRODUCTO_ID);
            int idxNombre = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_CART_NOMBRE);
            int idxPrecio = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_CART_PRECIO);
            int idxCant = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_CART_CANTIDAD);
            int idxImg = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_CART_IMAGEN_URL);

            while (cursor.moveToNext()) {
                lista.add(new ItemCarrito(
                        cursor.getInt(idxIdLocal),
                        cursor.getInt(idxProdId),
                        cursor.getString(idxNombre),
                        cursor.getDouble(idxPrecio),
                        cursor.getInt(idxCant),
                        cursor.getString(idxImg)
                ));
            }
        }
        return lista;
    }

    public void actualizarCantidad(int productoId, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
            eliminarPorProductoId(productoId);
            return;
        }
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(FreshMarketDbHelper.COL_CART_CANTIDAD, nuevaCantidad);
        db.update(
                FreshMarketDbHelper.TABLE_CARRITO,
                values,
                FreshMarketDbHelper.COL_CART_PRODUCTO_ID + " = ?",
                new String[]{String.valueOf(productoId)}
        );
    }

    public void eliminarPorProductoId(int productoId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(
                FreshMarketDbHelper.TABLE_CARRITO,
                FreshMarketDbHelper.COL_CART_PRODUCTO_ID + " = ?",
                new String[]{String.valueOf(productoId)}
        );
    }

    public void vaciarCarrito() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(FreshMarketDbHelper.TABLE_CARRITO, null, null);
    }

    public int obtenerCantidadTotalItems() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(" + FreshMarketDbHelper.COL_CART_CANTIDAD + "), 0) FROM " + FreshMarketDbHelper.TABLE_CARRITO,
                null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }
}
