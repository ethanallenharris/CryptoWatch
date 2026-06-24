package com.example.cryptowatch.Fragments;

import android.database.Cursor;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cryptowatch.Activities.MainActivity;
import com.example.cryptowatch.DataBaseManager;
import com.example.cryptowatch.RecyclerViews.Adapters.PeopleRecylerView.peopleAdapter;
import com.example.cryptowatch.R;
import com.example.cryptowatch.person;

import java.util.ArrayList;

public class FriendsFragment extends Fragment {

    private MainActivity mainActivity;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.friends_fragment, container, false);

        mainActivity = (MainActivity) getActivity();

        assert mainActivity != null;
        mainActivity.setCurrentFragment("friends_fragment");

        //changes fragment to the profile fragment on user icon click
        CardView profileButton = (CardView) v.findViewById(R.id.profileRoundCard);
        profileButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainerView, new ProfileFragment(mainActivity.getCurrentUser())).commit();
            }
        });

        DataBaseManager dataBaseManager = new DataBaseManager(getActivity().getApplicationContext());



        //two arrayLists to make the friend requests appear at the top



        final boolean[] searchMode = {false};
        final String[] searchContents = new String[1];


        EditText searchBar = v.findViewById(R.id.editTextTextPersonName);
        searchBar.setOnKeyListener(new View.OnKeyListener() {
            public boolean onKey(View view, int keyCode, KeyEvent keyevent) {
                if ((keyevent.getAction() == KeyEvent.ACTION_DOWN)) {
                    searchContents[0] = searchBar.getText().toString();
                    System.out.println(searchContents[0]);
                    searchMode[0] = true;
                    generateDataSet(searchContents[0], searchMode[0], v);
                    return true;
                }
                return false;
            }
        });


        generateDataSet(searchContents[0], searchMode[0], v);



        return v;
    }

    public void changeToUser(String username){
        getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainerView, new ProfileFragment(username)).commit();
    }

    public String getCurrentUser(){
        MainActivity mainActivity = (MainActivity) getActivity();
        return mainActivity.getCurrentUser();
    }

    private void generateDataSet(String searchContents, Boolean searchMode, View v){

        DataBaseManager dataBaseManager = new DataBaseManager(getActivity().getApplicationContext());
        Cursor cursor = dataBaseManager.getUserTable();
        //gets data from

        ArrayList<person> friendrequests = new ArrayList<>();

        ArrayList<person> friends = new ArrayList<>();

        //gets column ID's to extract the data from the cursor
        int username_field = cursor.getColumnIndex(DataBaseManager.COLUMN_USERNAME); //"username" field
        int forename_field = cursor.getColumnIndex(DataBaseManager.COLUMN_FORENAME); //"forename" field
        int lastname_field = cursor.getColumnIndex(DataBaseManager.COLUMN_LASTNAME); //"lastname" field
        int picture_field = cursor.getColumnIndex(DataBaseManager.COLUMN_PROFILE_PIC); //"profilePic" field

        if (searchMode){
            while (cursor.moveToNext()){
                if (cursor.getString(username_field).contains(searchContents)){
                    person curentPerson = new person(cursor.getString(username_field), cursor.getString(forename_field), cursor.getString(lastname_field), cursor.getString(picture_field), "friends");
                    friendrequests.add(curentPerson);
                }
            }
        } else {
            while (cursor.moveToNext()){
                //check if person is friends with the user or has a request to them
                //if person has request add a field that's boolean true = request and show buttons

                if (mainActivity.getCurrentUser().equals(cursor.getString(username_field))){
                    //stops the program from adding the current user to the recycler view
                } else if (dataBaseManager.checkIfFriends(mainActivity.getCurrentUser(), cursor.getString(username_field))){
                    person curentPerson = new person(cursor.getString(username_field), cursor.getString(forename_field), cursor.getString(lastname_field), cursor.getString(picture_field), "friends");
                    friendrequests.add(curentPerson);
                } else if (dataBaseManager.hasUserSentRequestTo(cursor.getString(username_field), mainActivity.getCurrentUser())){
                    person curentPerson = new person(cursor.getString(username_field), cursor.getString(forename_field), cursor.getString(lastname_field), cursor.getString(picture_field), "pending");
                    friendrequests.add(curentPerson);
                }
            }
        }


//        friendrequests.addAll(friends);



        RecyclerView recyclerView = (RecyclerView) v.findViewById(R.id.friendsFragment);
//        RecyclerView.setHasFixedSize(true);
        recyclerView.setHasFixedSize(true);
        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(getActivity());
        RecyclerView.Adapter adapter = new peopleAdapter(friendrequests, getActivity().getApplicationContext(),FriendsFragment.this, mainActivity.getCurrentUser());
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
    }

    public void refreshSelf(){
        mainActivity.refreshFriendsFragment();
    }





}
