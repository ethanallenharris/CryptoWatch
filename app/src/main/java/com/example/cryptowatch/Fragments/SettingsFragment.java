package com.example.cryptowatch.Fragments;

import androidx.fragment.app.Fragment;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import com.example.cryptowatch.Activities.LoginActivity;
import com.example.cryptowatch.Activities.MainActivity;
import com.example.cryptowatch.DataBaseManager;
import com.example.cryptowatch.R;

public class SettingsFragment extends Fragment {

    public static final String SHARED_PREFS = "sharedPrefs";
    public static final String CURRENT_USER = "currentUser";

    private MainActivity mainActivity;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.settings_fragment, container, false);


        mainActivity = (MainActivity) getActivity();

        assert mainActivity != null;
        mainActivity.setCurrentFragment("settings_fragment");


        Button backButton = (Button) v.findViewById(R.id.logoutButton);
        backButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                mainActivity.logout();
            }
        });

        Button resetButton = (Button) v.findViewById(R.id.resetFriendsButton);
        resetButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                DataBaseManager dataBaseManager = new DataBaseManager(getActivity().getApplicationContext());
                dataBaseManager.refreshFriendsTable();
            }
        });

        return v;
    }

}
