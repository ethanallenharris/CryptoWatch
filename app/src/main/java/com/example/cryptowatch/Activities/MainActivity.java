package com.example.cryptowatch.Activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Toast;

import com.example.cryptowatch.DataBaseManager;
import com.example.cryptowatch.Fragments.CoinsFragment;
import com.example.cryptowatch.Fragments.FavouriteFragment;
import com.example.cryptowatch.Fragments.FriendsFragment;
import com.example.cryptowatch.Fragments.SettingsFragment;
import com.example.cryptowatch.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.view.Window;
import android.view.WindowManager;

public class MainActivity extends AppCompatActivity{

    public static final String SHARED_PREFS = "sharedPrefs";
    public static final String CURRENT_USER = "currentUser";
    public static final String PREVIOUS_FRAGMENT = "previousFragment";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.activity_main);


//        requestWindowFeature(Window.FEATURE_NO_TITLE);//will hide the title
//        getSupportActionBar().hide(); //hide the title bar


        getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainerView, new CoinsFragment()).commit();

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnNavigationItemSelectedListener(item -> {
            switch (item.getItemId()) {
                case R.id.coins:
                    changeMainFragment(new CoinsFragment(), R.id.fragmentContainerView);
                    break;
                case R.id.favourite:
                    changeMainFragment(new FavouriteFragment(), R.id.fragmentContainerView);
                    break;
                case R.id.friends:
                    bottomNav.getMenu().getItem(2).setIcon(R.drawable.ic_person_icon);
                    changeMainFragment(new FriendsFragment(), R.id.fragmentContainerView);
                    break;
                case R.id.settings:
                    changeMainFragment(new SettingsFragment(), R.id.fragmentContainerView);
                    break;
            }
            return true;
        });

        CoinsFragment fragmentChange = new CoinsFragment();

        System.out.println("before check friend call");
        if (hasUserGotFriendRequest()){
            System.out.println("user has friends, changing icon");
            bottomNav.getMenu().getItem(2).setIcon(R.drawable.ic_person_request_foreground);
        }


    }

    public void FragmentMethod(){
        System.out.println("NOSANASNDASNDNIU");
        Toast.makeText(MainActivity.this, "Method called From Fragment", Toast.LENGTH_LONG).show();
    }

    private void changeMainFragment(Fragment fragment, int fragmentContainerID){
        FragmentManager supportFragmentManager = getSupportFragmentManager();

        supportFragmentManager.beginTransaction()
                .replace(fragmentContainerID, fragment)
                .commit();
    }

    public String getCurrentUser(){
        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
        //if no user is currently logged in, logout
        if (sharedPreferences.getString(CURRENT_USER, "").equals("")){
            logout();
            return null;
        }
        return sharedPreferences.getString(CURRENT_USER, "");
    }

    public void logout(){
        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(CURRENT_USER, "");
        editor.apply();
        startActivity(new Intent(MainActivity.this, LoginActivity.class));
    }

    public boolean hasUserGotFriendRequest(){
        DataBaseManager dataBaseManager = new DataBaseManager(MainActivity.this);
        Cursor cursor = dataBaseManager.getUsersRequests(getCurrentUser());
        dataBaseManager.outputAllFriendTable();
        if (cursor.moveToNext()){
            System.out.println("user: " + getCurrentUser() + " has a pending request");
            return true;
        }

        return false;
    }

    public void refreshFriendsFragment(){
        changeMainFragment(new FriendsFragment(), R.id.fragmentContainerView);
    }

    public void refreshFavouriteFragment(){
        changeMainFragment(new FavouriteFragment(), R.id.fragmentContainerView);
    }

    public void setCurrentFragment(String fragmentName){
        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(PREVIOUS_FRAGMENT, fragmentName);
        editor.apply();
    }

    public String getPreviousFragmentID(){
        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
        return sharedPreferences.getString(PREVIOUS_FRAGMENT, "");
    }

}