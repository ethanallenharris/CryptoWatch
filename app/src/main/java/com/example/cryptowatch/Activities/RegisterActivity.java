package com.example.cryptowatch.Activities;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cryptowatch.DataBaseManager;
import com.example.cryptowatch.R;
import com.example.cryptowatch.userModel;

public class RegisterActivity extends AppCompatActivity {

    EnterNameActivity nameActivity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register);

        this.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        ImageView backButton = (ImageView) findViewById(R.id.registerBack);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            }
        });

        Button button = (Button) findViewById(R.id.nameRegisterButton);
        button.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                // Add validation
                final EditText usernameField = (EditText) findViewById(R.id.usernameRegisterField);
                final EditText passwordField = (EditText) findViewById(R.id.lastnameRegisterField);
                final EditText passwordField2 = (EditText) findViewById(R.id.passwordFieldRegister2);

                // validation checks
                if (usernameField.getText().toString().length() > 0 &&
                        passwordField.getText().toString().equals(passwordField2.getText().toString())){

                    userModel user = new userModel(1, usernameField.getText().toString(), passwordField.getText().toString(), "", "");

                    DataBaseManager dataBaseManager = new DataBaseManager(RegisterActivity.this);

                    boolean usernameTaken = dataBaseManager.userExists(user);

                    if (usernameTaken){
                        //if username taken
                        Toast.makeText(RegisterActivity.this, "Username is already taken", Toast.LENGTH_SHORT).show();
                    } else {
                        //if username available

                        //changes activity to the enter name activity + passes data
                        Intent intent = new Intent(RegisterActivity.this, EnterNameActivity.class);
                        intent.putExtra("username", usernameField.getText().toString());
                        intent.putExtra("password", passwordField.getText().toString());
                        startActivity(intent);
                    }

                } else {
                    Toast.makeText(RegisterActivity.this, "Please make sure credentials are correct", Toast.LENGTH_SHORT).show();
                }

//                startActivity(new Intent(LoginActivity.this, MainActivity.class));


            }
        });
    }


}
