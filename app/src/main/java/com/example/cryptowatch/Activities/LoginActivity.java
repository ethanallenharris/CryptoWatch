package com.example.cryptowatch.Activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cryptowatch.DataBaseManager;
import com.example.cryptowatch.R;
import com.example.cryptowatch.userModel;

public class LoginActivity extends AppCompatActivity {

    public static final String SHARED_PREFS = "sharedPrefs";
    public static final String CURRENT_USER = "currentUser";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        //checks if a user is currently logged in
        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
        String currentUser = sharedPreferences.getString(CURRENT_USER, "");

        //if user is detected go straight to main activity
        if (! currentUser.equals("")){
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
        }

        setContentView(R.layout.login);
        final AlertDialog.Builder builder = new AlertDialog.Builder(LoginActivity.this);
        final Context context = builder.getContext();
        final LayoutInflater inflater = LayoutInflater.from(context);
        final View view = inflater.inflate(R.layout.login, null, false);


        Button button = (Button) findViewById(R.id.loginButton);
        button.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                final EditText usernameField = (EditText) findViewById(R.id.usernameField);
                final EditText passwordField = (EditText) findViewById(R.id.passwordField);

                if (usernameField.getText().toString().length() > 0 && passwordField.getText().toString().length() > 0){
                    DataBaseManager dataBaseManager = new DataBaseManager(LoginActivity.this);
                    userModel user = new userModel(1, usernameField.getText().toString(), passwordField.getText().toString(), "", "");
                    if (dataBaseManager.loginCheck(user)){ //if user credentials valid begin login process
                        //makes it so the user will stay logged in via shared prefs
                        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString(CURRENT_USER, usernameField.getText().toString());
                        editor.apply();
                        //changes to main activity
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    } else {
                        Toast.makeText(LoginActivity.this, "Incorrect username or password", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "enter valid username or password", Toast.LENGTH_SHORT).show();
                }
            }
        });

        TextView registerText = (TextView) findViewById(R.id.loginRegister);
        registerText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });
    }



}
