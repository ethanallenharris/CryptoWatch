package com.example.cryptowatch.Fragments;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.cryptowatch.Coin_Item;
import com.example.cryptowatch.RecyclerViews.Adapters.CoinRecyclerView.coinAdapter;
import com.example.cryptowatch.DataBaseManager;
import com.example.cryptowatch.R;

import com.example.cryptowatch.Activities.MainActivity;

import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;

import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;

public class CoinsFragment extends Fragment {

    protected RecyclerView pRecyclerView;
    protected RecyclerView.LayoutManager pLayoutManager;

    private RecyclerView recyclerView;
    private RecyclerView.Adapter adapter;
    private RecyclerView.LayoutManager layoutManager;
    ArrayList<Coin_Item> coinListConstructor = new ArrayList<>();
    private MainActivity mainActivity;
    private Context context;

    private String currentUser;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.coins_fragment, container, false);
        //do post fragment creation logic here.
        System.out.println("OK");
        mainActivity = (MainActivity) getActivity();
        assert mainActivity != null;
        mainActivity.setCurrentFragment("coins_fragment");


        generateCoinDataSet();


        recyclerView = v.findViewById(R.id.CoinRecyclerView);
        recyclerView.setHasFixedSize(true);
        layoutManager = new LinearLayoutManager(getActivity());
        adapter = new coinAdapter(getActivity().getApplicationContext(), coinListConstructor, CoinsFragment.this);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
        new ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(recyclerView);
        return v;

    }


    public void generateCoinDataSet(){
        System.out.println("running api");
        Thread thread = new Thread(() -> {
            JSONArray response = Unirest.get("https://coinranking1.p.rapidapi.com/coins?referenceCurrencyUuid=yhjMzLPhuIDl&timePeriod=24h&tiers=1&orderBy=marketCap&orderDirection=desc&limit=20&offset=0")
                    .header("x-rapidapi-host", "coinranking1.p.rapidapi.com")
                    .header("x-rapidapi-key", "ea6bf08877mshc1c4669002eaea5p1203a3jsn8fa70a908aa2")
                    .asJson().getBody().getObject().getJSONObject("data").getJSONArray("coins");
            String[] sample = new String[0];

            for (int i = 0; i < response.length(); i++){
                Coin_Item currentCoin = new Coin_Item("","","", "", "", sample, "", "");
                currentCoin.setCoinName(response.getJSONObject(i).getString("name"));
                currentCoin.setCoinAccronym(response.getJSONObject(i).getString("symbol"));
                currentCoin.setImageResource(response.getJSONObject(i).getString("iconUrl"));
                currentCoin.setCoinChange(response.getJSONObject(i).getString("change"));
                currentCoin.setCoinUUID(response.getJSONObject(i).getString("uuid"));
                coinListConstructor.add(currentCoin);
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


    //the swipe - favourite functionality for the coin page
    //swipe left to favourite coin
    //swipe right to un-favourite coin
    ItemTouchHelper.SimpleCallback itemTouchHelperCallback =
            new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT | ItemTouchHelper.LEFT) {
                @Override
                public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                    return false;
                }

                @Override
                public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                    adapter.notifyDataSetChanged(); //refreshes list because itemTouchHelperCallback will remove item visually
                    DataBaseManager dataBaseManager = new DataBaseManager(getActivity().getApplicationContext());
                    if (direction == 4){ //left
                        String response = dataBaseManager.favouriteCoin(mainActivity.getCurrentUser(), coinListConstructor.get(viewHolder.getLayoutPosition()).getCoinUUID());
                        if (response.equals("success")){
                            Toast.makeText(getContext(), coinListConstructor.get(viewHolder.getLayoutPosition()).getCoinName() + " added to favourites", Toast.LENGTH_SHORT).show();
                            dataBaseManager.outputAllFavCoinData();
                            viewHolder.itemView.findViewById(R.id.coinStar).setVisibility(View.VISIBLE);
                        } else if (response.equals("already favourited")){
                            Toast.makeText(getContext(), "already favourited", Toast.LENGTH_SHORT).show();
                            viewHolder.itemView.findViewById(R.id.coinStar).setVisibility(View.VISIBLE);
                        } else {
                            Toast.makeText(getContext(), "ERROR", Toast.LENGTH_SHORT).show();
                        }

                    } else { //right

                        if (dataBaseManager.removeFavouriteCoin(mainActivity.getCurrentUser(), coinListConstructor.get(viewHolder.getLayoutPosition()).getCoinUUID())){
                            Toast.makeText(getContext(), coinListConstructor.get(viewHolder.getLayoutPosition()).getCoinName() + " removed from favourites", Toast.LENGTH_SHORT).show();
                            viewHolder.itemView.findViewById(R.id.coinStar).setVisibility(View.GONE);
                        } else {
                            Toast.makeText(getContext(), "ERROR", Toast.LENGTH_SHORT).show();
                        }

                    }
                }
            };



    public boolean checkIfCoinIsUserFav(String coinUUID){
        DataBaseManager dataBaseManager = new DataBaseManager(getActivity().getApplicationContext());
        return dataBaseManager.isCoinFavedByUser(coinUUID, mainActivity.getCurrentUser());
    }

}
