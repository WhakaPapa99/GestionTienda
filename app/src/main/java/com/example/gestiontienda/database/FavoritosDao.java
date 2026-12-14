package com.example.gestiontienda.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.gestiontienda.model.FavoritoItem;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FavoritosDao {

    private final FreshMarketDbHelper dbHelper;

    public FavoritosDao(Context context) {
        this.dbHelper = new FreshMarketDbHelper(context);
    }

    public void agregar(int productoId, String nombre, double precio, String categoria, String imagenUrl) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(FreshMarketDbHelper.COL_FAV_PRODUCTO_ID, productoId);
        values.put(FreshMarketDbHelper.COL_FAV_NOMBRE, nombre);
        values.put(FreshMarketDbHelper.COL_FAV_PRECIO, precio);
        values.put(FreshMarketDbHelper.COL_FAV_CATEGORIA, categoria == null ? "" : categoria);
        values.put(FreshMarketDbHelper.COL_FAV_IMAGEN_URL, imagenUrl == null ? "" : imagenUrl);
        db.insertWithOnConflict(FreshMarketDbHelper.TABLE_FAVORITOS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void eliminar(int productoId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(
                FreshMarketDbHelper.TABLE_FAVORITOS,
                FreshMarketDbHelper.COL_FAV_PRODUCTO_ID + " = ?",
                new String[]{String.valueOf(productoId)}
        );
    }

    public boolean esFavorito(int productoId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                FreshMarketDbHelper.TABLE_FAVORITOS,
                new String[]{FreshMarketDbHelper.COL_FAV_PRODUCTO_ID},
                FreshMarketDbHelper.COL_FAV_PRODUCTO_ID + " = ?",
                new String[]{String.valueOf(productoId)},
                null, null, null)) {
            return cursor.moveToFirst();
        }
    }

    public Set<Integer> obtenerIdsFavoritos() {
        Set<Integer> ids = new HashSet<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                FreshMarketDbHelper.TABLE_FAVORITOS,
                new String[]{FreshMarketDbHelper.COL_FAV_PRODUCTO_ID},
                null, null, null, null, null)) {
            while (cursor.moveToNext()) {
                ids.add(cursor.getInt(0));
            }
        }
        return ids;
    }

    public List<FavoritoItem> obtenerTodos() {
        List<FavoritoItem> lista = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                FreshMarketDbHelper.TABLE_FAVORITOS,
                null,
                null, null, null, null,
                FreshMarketDbHelper.COL_FAV_NOMBRE + " ASC")) {
            int idxId = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_FAV_PRODUCTO_ID);
            int idxNombre = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_FAV_NOMBRE);
            int idxPrecio = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_FAV_PRECIO);
            int idxCat = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_FAV_CATEGORIA);
            int idxImg = cursor.getColumnIndexOrThrow(FreshMarketDbHelper.COL_FAV_IMAGEN_URL);

            while (cursor.moveToNext()) {
                lista.add(new FavoritoItem(
                        cursor.getInt(idxId),
                        cursor.getString(idxNombre),
                        cursor.getDouble(idxPrecio),
                        cursor.getString(idxCat),
                        cursor.getString(idxImg)
                ));
            }
        }
        return lista;
    }
}
