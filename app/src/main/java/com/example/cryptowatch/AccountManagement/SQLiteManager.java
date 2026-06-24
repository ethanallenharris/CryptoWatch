package com.example.cryptowatch.AccountManagement;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class SQLiteManager extends SQLiteOpenHelper {

    private static SQLiteManager sqLiteManager;
    private static final int DATABASE_VERSION = 1;
    private static final String DATABASE_NAME = "cryptoWatchDB";
    private static final String COUNTER = "Counter";
    private static final String TABLE_NAME = "users";
    private static final String USER_ID = "id";
    private static final String USERNAME = "username";
    private static final String PASSWORD = "password";
    private static final String CURRENT_USER = "currentUser";


    public SQLiteManager(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static SQLiteManager instanceOfDatabase(Context context){
        if(sqLiteManager == null){
            sqLiteManager = new SQLiteManager(context);
        }
        return sqLiteManager;
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        StringBuilder sql;
        sql = new StringBuilder()
                .append("CREATE TABLE")
                .append(TABLE_NAME)
                .append("(")
                .append(COUNTER)
                .append(" INTEGER PRIMARY KEY AUTOINCREMENT, ")
                .append(USER_ID)
                .append(" INT, ")
                .append(USERNAME)
                .append(" TEXT, ")
                .append(PASSWORD)
                .append(" TEXT, ");
        sqLiteDatabase.execSQL(sql.toString());
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldVersion, int newVersion) {
        switch (oldVersion)
        {
            case 1:
        }
    }

    public void addUserToDatabase(){

    }

    public boolean checkUserCredentials(String username, String password){
        return true;
    }

}
