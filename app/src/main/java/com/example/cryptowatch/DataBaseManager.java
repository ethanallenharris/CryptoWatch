package com.example.cryptowatch;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DataBaseManager extends SQLiteOpenHelper {

    public static final String USER_TABLE = "users";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_FORENAME = "forename";
    public static final String COLUMN_LASTNAME = "lastname";
    public static final String COLUMN_USERID = "id";
    public static final String COLUMN_PROFILE_PIC = "picture";

    public static final String USER_COINS_TABLE = "userFavCoins";
    public static final String COLUMN_FAVID = "favCoinID";
    public static final String COLUMN_USERNAME_FK = "username";
    public static final String COLUMN_COINUUID = "coinUUID";

    public static final String USER_FRIENDS_TABLE = "userFriends";
    public static final String USER_FRIENDID = "friendID";
    public static final String COLUMN_USERNAME_FRIEND1 = "sender";
    public static final String COLUMN_USERNAME_FRIEND2 = "reciever";
    public static final String COLUMN_FRIENDSHIP_STATUS = "status";

    public DataBaseManager(@Nullable Context context) {
        super(context, "cryptoWatch.db", null, 1);
    }


    @Override
    public void onCreate(SQLiteDatabase db) {
        System.out.println("CREATING USER TABLE");
        String createTableStatement = "CREATE TABLE " + USER_TABLE + " (" + COLUMN_USERID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COLUMN_USERNAME + " TEXT, " + COLUMN_FORENAME + " TEXT, " + COLUMN_LASTNAME + " TEXT, " + COLUMN_PASSWORD + " TEXT, " + COLUMN_PROFILE_PIC + " TEXT)";
        db.execSQL(createTableStatement);
        System.out.println("'" + USER_TABLE + "' TABLE CREATED");

        createTableStatement = "CREATE TABLE " + USER_COINS_TABLE + " (" + COLUMN_FAVID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COLUMN_USERNAME_FK + " TEXT, " + COLUMN_COINUUID + " TEXT)";
        db.execSQL(createTableStatement);
        System.out.println("'" + USER_COINS_TABLE + "' TABLE CREATED");

        createTableStatement = "CREATE TABLE " + USER_FRIENDS_TABLE + " (" + COLUMN_USERNAME_FRIEND1 + " TEXT, " + COLUMN_USERNAME_FRIEND2 + " TEXT, " + COLUMN_FRIENDSHIP_STATUS + " TEXT)";
        db.execSQL(createTableStatement);
        System.out.println("'" + USER_FRIENDS_TABLE + "' TABLE CREATED");


        addUserDatabaseManager(new userModel(0, "creator", "password", "Jeff", "Balms"), db);
        addUserDatabaseManager(new userModel(0, "Dalmser", "password", "Isaac", "Patrice"), db);
        addUserDatabaseManager(new userModel(0, "mimeNe", "password", "Micheal", "Nile"), db);
        addUserDatabaseManager(new userModel(0, "Louis", "password", "Lewis", "Mane"), db);
        favouriteCoinDatabaseManager("creator", "Qwsogvtv82FCd", db);
        favouriteCoinDatabaseManager("creator", "razxDUgYGNAdQ", db);
        favouriteCoinDatabaseManager("creator", "x4WXHge-vvFY", db);
        favouriteCoinDatabaseManager("creator", "a91GCGd_u96cF", db);
        favouriteCoinDatabaseManager("creator", "aKzUVe4Hh_CON", db);
        favouriteCoinDatabaseManager("creator", "25W7FG7om", db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldVersion, int newVersion) {

    }

    public void favouriteCoinDatabaseManager(String username, String coinUUID, SQLiteDatabase db){
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_USERNAME_FK, username);
        cv.put(COLUMN_COINUUID, coinUUID);

        long insert = db.insert(USER_COINS_TABLE, null, cv);
    }

    public boolean addUser(userModel userModel){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put(COLUMN_USERNAME, userModel.getUsername());
        cv.put(COLUMN_PASSWORD, userModel.getPassword());
        cv.put(COLUMN_FORENAME, userModel.getForename());
        cv.put(COLUMN_LASTNAME, userModel.getLastname());

        long insert = db.insert(USER_TABLE, null, cv);
        if (insert == -1){
            return false;
        } else {
            return true;
        }
    }

    public void addUserDatabaseManager(userModel userModel, SQLiteDatabase db){
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_USERNAME, userModel.getUsername());
        cv.put(COLUMN_PASSWORD, userModel.getPassword());
        cv.put(COLUMN_FORENAME, userModel.getForename());
        cv.put(COLUMN_LASTNAME, userModel.getLastname());
        db.insert(USER_TABLE, null, cv);
    }

    public boolean userExists(userModel userModel){
        SQLiteDatabase db = this.getWritableDatabase();

        String query = "SELECT " + COLUMN_USERNAME + " FROM " + USER_TABLE + " WHERE " + COLUMN_USERNAME + " = '" + userModel.getUsername() + "'";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.getCount() >= 1){
            return true;
        } else {
            return false;
        }

    }

    public boolean loginCheck(userModel userModel){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT " + COLUMN_USERNAME + " FROM " + USER_TABLE + " WHERE " + COLUMN_USERNAME + " = '" + userModel.getUsername() + "' AND " + COLUMN_PASSWORD + " = '" + userModel.getPassword() + "'";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.getCount() >= 1){
            //if username and password match user record in database
            return true;
        } else {
            return false;
        }
    }

    public String favouriteCoin(String username, String coinUUID){
        SQLiteDatabase db = this.getWritableDatabase();

        String query = "SELECT " + COLUMN_COINUUID + " FROM " + USER_COINS_TABLE + " WHERE " + COLUMN_COINUUID + " = '" + coinUUID + "' AND " + COLUMN_USERNAME_FK + " = '" + username + "'";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.getCount() == 0){
            ContentValues cv = new ContentValues();
            cv.put(COLUMN_USERNAME_FK, username);
            cv.put(COLUMN_COINUUID, coinUUID);

            long insert = db.insert(USER_COINS_TABLE, null, cv);

            if (insert == -1){ //-1 = failed
                return "SQL insert error";
            } else {
                return "success";
            }
        } else {
            return "already favourited";
        }



    }

    public boolean removeFavouriteCoin(String username, String coinUUID){
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(USER_COINS_TABLE, COLUMN_COINUUID + "=? AND " + COLUMN_USERNAME_FK + "=?", new String[]{coinUUID, username});
            return true;
        } catch(Exception e) {
            return false;
        }


    }

    public void outputAllFavCoinData(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM " + USER_COINS_TABLE;
        Cursor cursor = db.rawQuery(query, null);

        int usernameIndex = cursor.getColumnIndex(COLUMN_USERNAME_FK);
        int coinUUID_Index = cursor.getColumnIndex(COLUMN_COINUUID);

        while (cursor.moveToNext()){
            System.out.println(cursor.getString(usernameIndex) + " : " + cursor.getString(coinUUID_Index));
        }
    }

    public String[] getUsersFavCoinsFromUsername(String username){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT " + COLUMN_COINUUID + " FROM " + USER_COINS_TABLE + " WHERE " + COLUMN_USERNAME_FK + " = '" + username + "'";
        Cursor cursor = db.rawQuery(query, null);
        int coinUUID_Index = cursor.getColumnIndex(COLUMN_COINUUID);

        String[] coinUUID_List = new String[cursor.getCount()];
        int i = 0;
        while (cursor.moveToNext()){
            coinUUID_List[i] = cursor.getString(coinUUID_Index);
            i++;
        }
        return coinUUID_List;
    }

    public boolean isCoinFavedByUser(String coinUUID, String username){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT " + COLUMN_COINUUID + " FROM " + USER_COINS_TABLE + " WHERE " + COLUMN_COINUUID + " = '" + coinUUID + "' AND " + COLUMN_USERNAME_FK + " = '" + username + "'";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.getCount() >= 1){
            //if coin is favourited by user
            return true;
        } else {
            return false;
        }
    }

    public void insertForename(String forename) {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "INSERT " + COLUMN_FORENAME + " INTO " + USER_TABLE + " WHERE " + COLUMN_USERNAME + " = '" + forename + "'";
        db.rawQuery(query, null);
    }

    public void insertLastname(String lastname) {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "INSERT " + COLUMN_LASTNAME + " INTO " + USER_TABLE + " WHERE " + COLUMN_USERNAME + " = '" + lastname + "'";
        db.rawQuery(query, null);
    }

    public Cursor getUserRecord(String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM " + USER_TABLE + " WHERE " + COLUMN_USERNAME + " = '" + username + "'";
        return db.rawQuery(query, null);
    }

    public int getUserCount(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM " + USER_TABLE;
        Cursor cursor = db.rawQuery(query, null);
        return cursor.getCount();
    }

    public Cursor getUserTable(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM " + USER_TABLE;
        return db.rawQuery(query, null);
    }

    public String sendFriendRequest(String sender, String recipient){

        outputAllFriendTable();

        if(checkIfFriends(recipient, sender)){
            return "already friends";
        }


        SQLiteDatabase db = this.getWritableDatabase();

        boolean check = false;
        String query;
        Cursor cursor = null;


        //if user has already sent a request
        try {
            query = "SELECT " + COLUMN_USERNAME_FRIEND1 + " FROM " + USER_FRIENDS_TABLE + " WHERE " + COLUMN_USERNAME_FRIEND1 + " = '" + sender + "' AND " + COLUMN_USERNAME_FRIEND2 + " = '" + recipient + "' AND " + COLUMN_FRIENDSHIP_STATUS + " = 'pending'";

            cursor = db.rawQuery(query, null);
            if (cursor.getCount() == 1){
                return "request already pending";
            }
        } catch (Exception e) {

        }

        //if user already has a request - become friends with user
        try {
            query = "SELECT " + COLUMN_USERNAME_FRIEND1 + " FROM " + USER_FRIENDS_TABLE + " WHERE " + COLUMN_USERNAME_FRIEND1 + " = '" + recipient + "' AND " + COLUMN_USERNAME_FRIEND2 + " = '" + sender + "' AND " + COLUMN_FRIENDSHIP_STATUS + " = 'pending'";
            cursor = db.rawQuery(query, null);
            if (cursor.getCount() == 1){
                makeFriends(sender, recipient);
                return recipient + " is now a friend";
            }
        } catch (Exception e) {

        }



//        try {
//            query = "INSERT " + USER_FRIENDS_TABLE + " VALUES (" + sender + ", " + recipient + ", pending)";
//            db.rawQuery(query, null);
//            return "friend request sent";
//        } catch (Exception e) {
//            return "error";
//        }


//      Some reason this isn't working so I have to do Insert manually
        //add create record to send friend request
        ContentValues cv = new ContentValues();

        cv.put(COLUMN_USERNAME_FRIEND1, sender);
        cv.put(COLUMN_USERNAME_FRIEND2, recipient);
        cv.put(COLUMN_FRIENDSHIP_STATUS, "pending");

        long insert = db.insert(USER_FRIENDS_TABLE, null, cv);
        return "friend request sent";
    }

    public void makeFriends(String user1, String user2){
        SQLiteDatabase db = this.getWritableDatabase();

        System.out.println(user1 + " is now friends with " + user2);

        ContentValues cv = new ContentValues();
        cv.put(COLUMN_FRIENDSHIP_STATUS, "friends");

        try {
            String query = "UPDATE " + USER_FRIENDS_TABLE + " SET " + COLUMN_FRIENDSHIP_STATUS + " = 'friends' WHERE " + COLUMN_USERNAME_FRIEND1 + " = '" + user1 + "' AND " + COLUMN_USERNAME_FRIEND2 + " = '" + user2 + "'";
//            db.execSQL(query, null);
            db.update(USER_FRIENDS_TABLE, cv, COLUMN_USERNAME_FRIEND1 + " =? AND " + COLUMN_USERNAME_FRIEND2 + " =?", new String[]{user2, user1});
        } catch (Exception e) {
            System.out.println("first makeFiends SQL experienced error: " + e);
        }

        try {
            String query = "UPDATE " + USER_FRIENDS_TABLE + " SET " + COLUMN_FRIENDSHIP_STATUS + " = 'friends' WHERE " + COLUMN_USERNAME_FRIEND1 + " = '" + user2 + "' AND " + COLUMN_USERNAME_FRIEND2 + " = '" + user1 + "'";
            System.out.print(query);
//            db.execSQL(query, null);
            db.update(USER_FRIENDS_TABLE, cv, COLUMN_USERNAME_FRIEND1 + " =? AND " + COLUMN_USERNAME_FRIEND2 + " =?", new String[]{user1, user2});
        } catch (Exception e) {
            System.out.println("second makeFiends SQL experienced error: " + e);
        }

    }

    public boolean checkIfFriends(String user1, String user2){
        SQLiteDatabase db = this.getWritableDatabase();
        boolean check = false;

        try {
            String query = "SELECT " + COLUMN_USERNAME_FRIEND1 + " FROM " + USER_FRIENDS_TABLE + " WHERE " + COLUMN_USERNAME_FRIEND1 + " = '" + user1 + "' AND " + COLUMN_USERNAME_FRIEND2 + " = '" + user2 + "' AND " + COLUMN_FRIENDSHIP_STATUS + " = 'friends'";
            Cursor cursor = db.rawQuery(query, null);

            if (cursor.getCount() == 1){
                check = true;
            }

        } catch (Exception e) {
            //will throw error if no record found
        }

        try {
            String query = "SELECT " + COLUMN_USERNAME_FRIEND1 + " FROM " + USER_FRIENDS_TABLE + " WHERE " + COLUMN_USERNAME_FRIEND1 + " = '" + user2 + "' AND " + COLUMN_USERNAME_FRIEND2 + " = '" + user1 + "' AND " + COLUMN_FRIENDSHIP_STATUS + " = 'friends'";
            Cursor cursor = db.rawQuery(query, null);

            if (cursor.getCount() == 1){
                check = true;
            }

        } catch (Exception e) {
            //will throw error if no record found
        }

        return check;
    }


    public void outputAllFriendTable() {
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT * FROM " + USER_FRIENDS_TABLE;
        Cursor cursor = db.rawQuery(query, null);

        int user1 = cursor.getColumnIndex(COLUMN_USERNAME_FRIEND1);
        int user2 = cursor.getColumnIndex(COLUMN_USERNAME_FRIEND2);
        int status = cursor.getColumnIndex(COLUMN_FRIENDSHIP_STATUS);

        while (cursor.moveToNext()){
            System.out.println(cursor.getString(user1) + " | " + cursor.getString(user2) + " | " + cursor.getString(status));
        }
    }

    public void refreshFriendsTable(){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "DROP TABLE " + USER_FRIENDS_TABLE;
        db.execSQL(query, null);
        query = "CREATE TABLE " + USER_FRIENDS_TABLE + " (" + USER_FRIENDID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COLUMN_USERNAME_FRIEND1 + " TEXT, " + COLUMN_USERNAME_FRIEND2 + "TEXT, " + COLUMN_FRIENDSHIP_STATUS + " TEXT)";
        db.execSQL(query);
        System.out.println("friends table refreshsed");
    }

    public Cursor getUsersRequests(String username){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT " + COLUMN_USERNAME_FRIEND1 + " FROM " + USER_FRIENDS_TABLE + " WHERE " + COLUMN_USERNAME_FRIEND2 + " = '" + username + "' AND " + COLUMN_FRIENDSHIP_STATUS + " = 'pending'";
        return db.rawQuery(query, null);
    }

    public boolean hasUserSentRequestTo(String sender, String reciever){
        SQLiteDatabase db = this.getWritableDatabase();
        String query = "SELECT " + COLUMN_USERNAME_FRIEND1 + " FROM " + USER_FRIENDS_TABLE + " WHERE " + COLUMN_USERNAME_FRIEND1 + " = '" + sender + "' AND " + COLUMN_USERNAME_FRIEND2 + " = '" + reciever + "' AND " + COLUMN_FRIENDSHIP_STATUS + " = 'pending'";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.getCount() == 1){
            return true;
        } else {
            return false;
        }
    }

    public void removeFrienship(String user1, String user2){
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(USER_FRIENDS_TABLE, COLUMN_USERNAME_FRIEND1 + "=? AND " + COLUMN_USERNAME_FRIEND2 + "=?", new String[]{user1, user2});
        db.delete(USER_FRIENDS_TABLE, COLUMN_USERNAME_FRIEND1 + "=? AND " + COLUMN_USERNAME_FRIEND2 + "=?", new String[]{user2, user1});
        outputAllFriendTable();
    }


}
