package com.marcos.todoapp.config;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.marcos.todoapp.model.ToDoModel;

import java.util.ArrayList;
import java.util.List;

public class DataBaseHelper extends SQLiteOpenHelper {

    private SQLiteDatabase db;

    private static final String DATABASE_NAME = "TODO_DATABASE";
    private static final String TABLE_NAME = "TODO_TABLE";
    private static final String COL_1 = "ID";
    private static final String COL_2 = "TASK";
    private static final String COL_3 = "STATUS";

    public DataBaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS "+ TABLE_NAME + "(ID INTEGER PRIMARY KEY AUTOINCREMENT, TASK TEXT, STATUS INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public long insertTask(ToDoModel model) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_2, model.getTask());      // TEXT
        cv.put(COL_3, model.getStatus());  // 0/1
        return db.insertOrThrow(TABLE_NAME, null, cv);
    }


    public void updateTask(int id, String task){
        db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_2,task);
        db.update(TABLE_NAME, values, "ID=?", new String[]{String.valueOf(id)});
    }

    public void updateStatus(int id, int status){
        db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_3, status);
        db.update(TABLE_NAME,values,"ID=?", new String[]{String.valueOf(id)});
    }

    public void deleteTask(int id){
        db = this.getWritableDatabase();
        db.delete(TABLE_NAME, "ID=?", new String[]{String.valueOf(id)});
    }

    public List<ToDoModel> getAllTask() {
        List<ToDoModel> modelList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String[] projection = { COL_1, COL_2, COL_3 };

        try (Cursor cursor = db.query(
                TABLE_NAME,
                projection,
                null, null, null, null,
                COL_1 + " DESC"
        )) {
            int idIdx     = cursor.getColumnIndexOrThrow(COL_1);
            int taskIdx   = cursor.getColumnIndexOrThrow(COL_2);
            int statusIdx = cursor.getColumnIndexOrThrow(COL_3);

            while (cursor.moveToNext()) {
                ToDoModel task = new ToDoModel();
                task.setId(cursor.getInt(idIdx));
                task.setTask(cursor.getString(taskIdx));
                task.setStatus(cursor.getInt(statusIdx));
                modelList.add(task);
            }
        }
        return modelList;
    }


}
