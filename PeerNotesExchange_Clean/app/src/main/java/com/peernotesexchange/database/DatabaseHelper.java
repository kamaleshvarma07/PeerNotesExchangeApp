package com.peernotesexchange.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.peernotesexchange.models.Note;
import com.peernotesexchange.models.User;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "PeerNotesExchange.db";
    private static final int DATABASE_VERSION = 1;

    // Users table
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "id";
    private static final String COL_USER_FULLNAME = "full_name";
    private static final String COL_USER_EMAIL = "email";
    private static final String COL_USER_PASSWORD = "password";
    private static final String COL_USER_JOIN_DATE = "join_date";

    // Notes table
    private static final String TABLE_NOTES = "notes";
    private static final String COL_NOTE_ID = "id";
    private static final String COL_NOTE_TITLE = "title";
    private static final String COL_NOTE_DESCRIPTION = "description";
    private static final String COL_NOTE_FILE_PATH = "file_path";
    private static final String COL_NOTE_FILE_TYPE = "file_type";
    private static final String COL_NOTE_UPLOAD_DATE = "upload_date";
    private static final String COL_NOTE_USER_ID = "user_id";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USER_FULLNAME + " TEXT NOT NULL, "
                + COL_USER_EMAIL + " TEXT UNIQUE NOT NULL, "
                + COL_USER_PASSWORD + " TEXT NOT NULL, "
                + COL_USER_JOIN_DATE + " TEXT NOT NULL"
                + ")";

        String CREATE_NOTES_TABLE = "CREATE TABLE " + TABLE_NOTES + " ("
                + COL_NOTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NOTE_TITLE + " TEXT NOT NULL, "
                + COL_NOTE_DESCRIPTION + " TEXT, "
                + COL_NOTE_FILE_PATH + " TEXT NOT NULL, "
                + COL_NOTE_FILE_TYPE + " TEXT NOT NULL, "
                + COL_NOTE_UPLOAD_DATE + " TEXT NOT NULL, "
                + COL_NOTE_USER_ID + " INTEGER NOT NULL, "
                + "FOREIGN KEY(" + COL_NOTE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + ")"
                + ")";

        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_NOTES_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ==================== USER OPERATIONS ====================

    public boolean registerUser(String fullName, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_FULLNAME, fullName);
        values.put(COL_USER_EMAIL, email);
        values.put(COL_USER_PASSWORD, password);
        values.put(COL_USER_JOIN_DATE, getCurrentDate());

        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }

    public User loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                null,
                COL_USER_EMAIL + "=? AND " + COL_USER_PASSWORD + "=?",
                new String[]{email, password},
                null, null, null);

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_FULLNAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PASSWORD)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_JOIN_DATE))
            );
            cursor.close();
        }
        db.close();
        return user;
    }

    public boolean isEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COL_USER_ID},
                COL_USER_EMAIL + "=?",
                new String[]{email},
                null, null, null);

        boolean exists = cursor != null && cursor.getCount() > 0;
        if (cursor != null) cursor.close();
        db.close();
        return exists;
    }

    public User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                null,
                COL_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, null);

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_FULLNAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PASSWORD)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_JOIN_DATE))
            );
            cursor.close();
        }
        db.close();
        return user;
    }

    // ==================== NOTES OPERATIONS ====================

    public boolean addNote(String title, String description, String filePath,
                           String fileType, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOTE_TITLE, title);
        values.put(COL_NOTE_DESCRIPTION, description);
        values.put(COL_NOTE_FILE_PATH, filePath);
        values.put(COL_NOTE_FILE_TYPE, fileType);
        values.put(COL_NOTE_UPLOAD_DATE, getCurrentDate());
        values.put(COL_NOTE_USER_ID, userId);

        long result = db.insert(TABLE_NOTES, null, values);
        db.close();
        return result != -1;
    }

    public List<Note> getAllNotes() {
        List<Note> notes = new ArrayList<>();
        String query = "SELECT n.*, u." + COL_USER_FULLNAME + " FROM " + TABLE_NOTES + " n "
                + "INNER JOIN " + TABLE_USERS + " u ON n." + COL_NOTE_USER_ID + " = u." + COL_USER_ID
                + " ORDER BY n." + COL_NOTE_ID + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Note note = new Note(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_NOTE_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE_DESCRIPTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE_FILE_PATH)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE_FILE_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE_UPLOAD_DATE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_NOTE_USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_FULLNAME))
                );
                notes.add(note);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return notes;
    }

    public List<Note> getNotesByUser(int userId) {
        List<Note> notes = new ArrayList<>();
        String query = "SELECT n.*, u." + COL_USER_FULLNAME + " FROM " + TABLE_NOTES + " n "
                + "INNER JOIN " + TABLE_USERS + " u ON n." + COL_NOTE_USER_ID + " = u." + COL_USER_ID
                + " WHERE n." + COL_NOTE_USER_ID + " = ?"
                + " ORDER BY n." + COL_NOTE_ID + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                Note note = new Note(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_NOTE_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE_DESCRIPTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE_FILE_PATH)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE_FILE_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE_UPLOAD_DATE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_NOTE_USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_FULLNAME))
                );
                notes.add(note);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return notes;
    }

    public boolean deleteNote(int noteId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_NOTES, COL_NOTE_ID + "=?",
                new String[]{String.valueOf(noteId)});
        db.close();
        return result > 0;
    }

    public int getNotesCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_NOTES, null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        db.close();
        return count;
    }

    public int getUserNotesCount(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_NOTES
                + " WHERE " + COL_NOTE_USER_ID + "=?", new String[]{String.valueOf(userId)});
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        db.close();
        return count;
    }

    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        return sdf.format(new Date());
    }
}
