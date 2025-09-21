package com.example.chamadosuporte;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "login.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE_NAME = "user";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_NAME + " (email TEXT, senha TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public void saveUser(String email, String senha){
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_NAME); // mantém só 1
        ContentValues cv = new ContentValues();
        cv.put("email", email);
        cv.put("senha", senha);
        db.insert(TABLE_NAME, null, cv);
    }

    public String[] getUser(){
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT email, senha FROM " + TABLE_NAME + " LIMIT 1", null);
        if(c.moveToFirst()){
            String email = c.getString(0);
            String senha = c.getString(1);
            c.close();
            return new String[]{email, senha};
        }
        return null;
    }
}
