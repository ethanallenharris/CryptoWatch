package com.example.cryptowatch.Fragments;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cryptowatch.Activities.MainActivity;
import com.example.cryptowatch.Coin_Item;
import com.example.cryptowatch.DataBaseManager;
import com.example.cryptowatch.R;
import com.example.cryptowatch.RecyclerViews.Adapters.CoinRecyclerView.coinAdapter;
import com.example.cryptowatch.RecyclerViews.Adapters.ProfileCoinRecyclerView.profileCoinAdapter;
import com.google.android.gms.common.util.ArrayUtils;

import java.util.ArrayList;

import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;

public class ProfileFragment extends Fragment {

    private MainActivity mainActivity;
    private String user;

    private RecyclerView recyclerView;
    private RecyclerView.Adapter adapter;
    private RecyclerView.LayoutManager layoutManager;
    ArrayList<Coin_Item> coinListConstructor = new ArrayList<>();

    public ProfileFragment(String username) {
        user = username;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.profile_fragment, container, false);

        mainActivity = (MainActivity) getActivity();

        assert mainActivity != null;
        mainActivity.setCurrentFragment("profile_fragment." + user);

        DataBaseManager dataBaseManager = new DataBaseManager(getActivity().getApplicationContext());


        Cursor cursor = dataBaseManager.getUserRecord(user);

        //gets column ID's to extract the data from the cursor
        int username_field = cursor.getColumnIndex(DataBaseManager.COLUMN_USERNAME); //"username" field
        int forename_field = cursor.getColumnIndex(DataBaseManager.COLUMN_FORENAME); //"forename" field
        int lastname_field = cursor.getColumnIndex(DataBaseManager.COLUMN_LASTNAME); //"lastname" field
        int picture_field = cursor.getColumnIndex(DataBaseManager.COLUMN_PROFILE_PIC); //"profilePic" field


        //if friends hide friend add button
        if (dataBaseManager.checkIfFriends(mainActivity.getCurrentUser(), user)){
            v.findViewById(R.id.friendButton).setVisibility(View.GONE);
            getUserFavCoins();
        }




        cursor.moveToNext();

        TextView firstname = v.findViewById(R.id.firstnameProfile);
        firstname.setText(cursor.getString(forename_field));

        TextView lastname = v.findViewById(R.id.lastnameProfile);
        lastname.setText(cursor.getString(lastname_field));

        TextView username = v.findViewById(R.id.usernameProfile);
        username.setText(cursor.getString(username_field));




        ImageView backButton = (ImageView) v.findViewById(R.id.profileBack);
        backButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainerView, new FriendsFragment()).commit();
            }
        });


        ImageView friendAddButton = (ImageView) v.findViewById(R.id.addFriend);
        friendAddButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                String response = dataBaseManager.sendFriendRequest(mainActivity.getCurrentUser(), user);
                Toast.makeText(getContext(), response, Toast.LENGTH_SHORT).show();
                getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainerView, new ProfileFragment(user)).commit();
            }
        });


        if (mainActivity.getCurrentUser().equals(user)) {
            v.findViewById(R.id.friendButton).setVisibility(View.GONE);
        }

        //create check if user has portfolio disabled in SQL database







        recyclerView = v.findViewById(R.id.profileCoinsRecyclerView);


        recyclerView.setHasFixedSize(true);
        layoutManager = new LinearLayoutManager(getActivity(), LinearLayoutManager.HORIZONTAL, false);
        adapter = new profileCoinAdapter(getActivity().getApplicationContext(), coinListConstructor, ProfileFragment.this);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);


        return v;
    }

    public void getUserFavCoins(){
        Thread thread = new Thread(() -> {
            JSONArray response = Unirest.get("https://coinranking1.p.rapidapi.com/coins?referenceCurrencyUuid=yhjMzLPhuIDl&timePeriod=24h&tiers=1&orderBy=marketCap&orderDirection=desc&limit=20&offset=0")
                    .header("x-rapidapi-host", "coinranking1.p.rapidapi.com")
                    .header("x-rapidapi-key", "ea6bf08877mshc1c4669002eaea5p1203a3jsn8fa70a908aa2")
                    .asJson().getBody().getObject().getJSONObject("data").getJSONArray("coins");

            DataBaseManager dataBaseManager = new DataBaseManager(getActivity().getApplicationContext());
            String[] coinUUIDs = dataBaseManager.getUsersFavCoinsFromUsername(user);
            //System.out.println(Arrays.toString(coinUUIDs));

            String[] sample = new String[0];

            for (int i = 0; i < response.length(); i++){
                if (ArrayUtils.contains(coinUUIDs, response.getJSONObject(i).getString("uuid"))){
                    Coin_Item currentCoin = new Coin_Item("","","", "", "", sample, "", "");
                    currentCoin.setImageResource(response.getJSONObject(i).getString("iconUrl"));
                    currentCoin.setCoinUUID(response.getJSONObject(i).getString("uuid"));
                    coinListConstructor.add(currentCoin);
                }
            }
        });
        thread.start();
        try {
            thread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

    }

    public void ChangeToCoin(String coinUUID){
        DataBaseManager dataBaseManager = new DataBaseManager(getActivity().getApplicationContext());
        dataBaseManager.outputAllFavCoinData();
        getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainerView, new ViewCoinFragment(coinUUID)).commit();
    }
}
