package com.example.tasks.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Gestion locale des tâches avec SQLite : Create, Read, Update et Delete. */
public class TaskDatabase extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "TaskDatabase.db";
    private static final int DATABASE_VERSION = 2;
    public static final String TABLE_NAME = "task_table";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_TASK = "task";
    public static final String COLUMN_DONE = "done";

    public TaskDatabase(Context context) { super(context, DATABASE_NAME, null, DATABASE_VERSION); }

    @Override public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_NAME + " (" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COLUMN_TASK + " TEXT NOT NULL, " + COLUMN_DONE + " INTEGER NOT NULL DEFAULT 0)";
        db.execSQL(sql);
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Migration v1 -> v2 : on ajoute la colonne "done" sans perdre les tâches existantes.
        if (oldVersion < 2) db.execSQL("ALTER TABLE " + TABLE_NAME + " ADD COLUMN " + COLUMN_DONE + " INTEGER NOT NULL DEFAULT 0");
    }

    public long addTask(String task) {
        ContentValues values = new ContentValues(); values.put(COLUMN_TASK, task);
        return getWritableDatabase().insert(TABLE_NAME, null, values);
    }

    public Cursor readAllTask() {
        return getReadableDatabase().query(TABLE_NAME, new String[]{COLUMN_ID, COLUMN_TASK, COLUMN_DONE}, null, null, null, null, COLUMN_DONE + " ASC, " + COLUMN_ID + " DESC");
    }

    public int updateData(String rowId, String taskName) {
        ContentValues values = new ContentValues(); values.put(COLUMN_TASK, taskName);
        return getWritableDatabase().update(TABLE_NAME, values, COLUMN_ID + "=?", new String[]{rowId});
    }

    public int deleteOneRow(String rowId) {
        return getWritableDatabase().delete(TABLE_NAME, COLUMN_ID + "=?", new String[]{rowId});
    }

    /** Coche ou décoche une tâche (done = 1 ou 0). */
    public int setDone(String rowId, boolean done) {
        ContentValues values = new ContentValues(); values.put(COLUMN_DONE, done ? 1 : 0);
        return getWritableDatabase().update(TABLE_NAME, values, COLUMN_ID + "=?", new String[]{rowId});
    }
}
