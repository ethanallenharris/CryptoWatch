package com.example.cryptowatch.Activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cryptowatch.DataBaseManager;
import com.example.cryptowatch.R;
import com.example.cryptowatch.userModel;

public class EnterNameActivity extends AppCompatActivity {

    public static final String SHARED_PREFS = "sharedPrefs";
    public static final String CURRENT_USER = "currentUser";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.enter_name);

        this.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        String username = getIntent().getStringExtra("username");
        String password = getIntent().getStringExtra("password");




        Button submitBtn = findViewById(R.id.nameRegisterButton);
        submitBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                //retrieves data
                EditText forenameField = findViewById(R.id.usernameRegisterField);
                EditText lastnameField = findViewById(R.id.lastnameRegisterField);

                String forename = forenameField.getText().toString();
                String lastname = lastnameField.getText().toString();

                //performs validation checks
                if (forename.length() > 0 && lastname.length() > 0){
                    //valid

                    userModel user = new userModel(0, username, password, forename, lastname);
                    DataBaseManager dataBaseManager = new DataBaseManager(EnterNameActivity.this);
                    dataBaseManager.addUser(user);

                    //saves them as the currently logged in user
                    SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString(CURRENT_USER, username);
                    editor.apply();

                    //sends friend request from the "creator" to the user
                    dataBaseManager.sendFriendRequest("creator", username);

                    //changes activity to main
                    startActivity(new Intent(EnterNameActivity.this, MainActivity.class));

                } else if (forename.length() == 0 && lastname.length() == 0){
                    //both are empty
                    Toast.makeText(EnterNameActivity.this, "forename and lastname are empty", Toast.LENGTH_SHORT).show();
                } else if (forename.length() == 0){
                    //only forname field is empty
                    Toast.makeText(EnterNameActivity.this, "forename is empty", Toast.LENGTH_SHORT).show();
                } else {
                    //only lastname field is empty
                    Toast.makeText(EnterNameActivity.this, "lastname is empty", Toast.LENGTH_SHORT).show();
                }



            }
        });
    }

}
