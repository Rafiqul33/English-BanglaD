package com.qarvino.englishtobangla;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.readystatesoftware.sqliteasset.SQLiteAssetHelper;

public class DatabaseHelper extends SQLiteAssetHelper {
    public DatabaseHelper(Context context) {
        super(context,"dictionary.db",null,1);
    }

    public Cursor getAllData(){
        SQLiteDatabase sqLiteDatabase = this.getReadableDatabase();
        Cursor cursor = sqLiteDatabase.rawQuery("select * from Dictionary ",null);
        return cursor;
    }
    public Cursor getSearchData(String word){
        SQLiteDatabase sqLiteDatabase = this.getReadableDatabase();
        Cursor cursor = sqLiteDatabase.rawQuery("select * from Dictionary where word like'%"+word+"%' ",null);
        return cursor;
    }
    public Cursor getSearchByData(String word){
        SQLiteDatabase sqLiteDatabase = this.getReadableDatabase();
        Cursor cursor = sqLiteDatabase.rawQuery("select * from Dictionary where word like'"+word+"'",null);
        return cursor;
    }

//    =-===========================================================================================
// Favorite টেবিল তৈরি (যদি না থাকে)
public void createFavoriteTableIfNotExists() {
    SQLiteDatabase db = this.getWritableDatabase();
    db.execSQL("CREATE TABLE IF NOT EXISTS favorites (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "word TEXT, " +
            "meaning TEXT, " +
            "partsOfSpeech TEXT, " +
            "example TEXT)");
    db.close();
}

    // Favorite এ যোগ করা
    public void addFavorite(String word, String meaning, String parts, String example) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("INSERT INTO favorites (word, meaning, partsOfSpeech, example) VALUES (?, ?, ?, ?)",
                new Object[]{word, meaning, parts, example});
        db.close();
    }

    // Favorite থেকে মুছে ফেলা
    public void removeFavorite(String word) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM favorites WHERE word = ?", new Object[]{word});
        db.close();
    }
    // Favorite চেক করা
    public boolean isFavorite(String word) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM favorites WHERE word = ?", new String[]{word});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // সব Favorite ডাটা
    public Cursor getAllFavorites() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM favorites",null);
    }









}
