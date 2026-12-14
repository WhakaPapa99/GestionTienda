package com.example.gestiontienda.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class FreshMarketDbHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "freshmarket_local.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_CARRITO = "carrito_local";
    public static final String COL_CART_ID_LOCAL = "id_local";
    public static final String COL_CART_PRODUCTO_ID = "producto_id";
    public static final String COL_CART_NOMBRE = "nombre";
    public static final String COL_CART_PRECIO = "precio";
    public static final String COL_CART_CANTIDAD = "cantidad";
    public static final String COL_CART_IMAGEN_URL = "imagen_url";

    public static final String TABLE_FAVORITOS = "favoritos_local";
    public static final String COL_FAV_PRODUCTO_ID = "producto_id";
    public static final String COL_FAV_NOMBRE = "nombre";
    public static final String COL_FAV_PRECIO = "precio";
    public static final String COL_FAV_CATEGORIA = "categoria";
    public static final String COL_FAV_IMAGEN_URL = "imagen_url";

    private static final String SQL_CREATE_CARRITO =
            "CREATE TABLE " + TABLE_CARRITO + " (" +
                    COL_CART_ID_LOCAL + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_CART_PRODUCTO_ID + " INTEGER UNIQUE NOT NULL, " +
                    COL_CART_NOMBRE + " TEXT NOT NULL, " +
                    COL_CART_PRECIO + " REAL NOT NULL, " +
                    COL_CART_CANTIDAD + " INTEGER NOT NULL, " +
                    COL_CART_IMAGEN_URL + " TEXT NOT NULL" +
                    ")";

    private static final String SQL_CREATE_FAVORITOS =
            "CREATE TABLE " + TABLE_FAVORITOS + " (" +
                    COL_FAV_PRODUCTO_ID + " INTEGER PRIMARY KEY, " +
                    COL_FAV_NOMBRE + " TEXT NOT NULL, " +
                    COL_FAV_PRECIO + " REAL NOT NULL, " +
                    COL_FAV_CATEGORIA + " TEXT NOT NULL, " +
                    COL_FAV_IMAGEN_URL + " TEXT NOT NULL" +
                    ")";

    public FreshMarketDbHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_CARRITO);
        db.execSQL(SQL_CREATE_FAVORITOS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CARRITO);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITOS);
        onCreate(db);
    }
}
