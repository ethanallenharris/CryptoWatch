package com.example.cryptowatch.Fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cryptowatch.Activities.MainActivity;
import com.example.cryptowatch.Coin_Item;
import com.example.cryptowatch.DataBaseManager;
import com.example.cryptowatch.RecyclerViews.Adapters.FavouriteRecyclerView.favAdapter;
import com.example.cryptowatch.R;
import com.google.android.gms.common.util.ArrayUtils;

import java.util.ArrayList;

import kong.unirest.Unirest;
import kong.unirest.json.JSONArray;

public class FavouriteFragment extends Fragment {

    private MainActivity mainActivity;
    ArrayList<Coin_Item> coinListConstructor = new ArrayList<>();
    private RecyclerView.Adapter favAdapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.favourite_fragment, container, false);

        mainActivity = (MainActivity) getActivity();

        assert mainActivity != null;
        mainActivity.setCurrentFragment("favourite_fragment");

        getFavCoins();

        ArrayList<Coin_Item> coinList = new ArrayList<>();
        String[] sample = new String[0];
        for (int i = 0; i < coinListConstructor.size(); i++){
            coinList.add(new Coin_Item(coinListConstructor.get(i).getImageResource(), coinListConstructor.get(i).getCoinName(), coinListConstructor.get(i).getCoinAccronym(), coinListConstructor.get(i).getCoinChange(), coinListConstructor.get(i).getCoinUUID(), coinListConstructor.get(i).getSparkLine(), coinListConstructor.get(i).getPrice(), ""));
        }

        if (coinListConstructor.size() > 0){
            v.findViewById(R.id.defaultFavText).setVisibility(View.GONE);
        }

        RecyclerView recyclerView = v.findViewById(R.id.favouriteRecyclerView);
        recyclerView.setHasFixedSize(true);
        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(getActivity());
        favAdapter = new favAdapter(getActivity().getApplicationContext(), coinList, FavouriteFragment.this);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(favAdapter);
        new ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(recyclerView);

        return v;
    }


    public void getFavCoins(){
        Thread thread = new Thread(() -> {
            JSONArray response = Unirest.get("https://coinranking1.p.rapidapi.com/coins?referenceCurrencyUuid=yhjMzLPhuIDl&timePeriod=24h&tiers=1&orderBy=marketCap&orderDirection=desc&limit=20&offset=0")
                    .header("x-rapidapi-host", "coinranking1.p.rapidapi.com")
                    .header("x-rapidapi-key", "ea6bf08877mshc1c4669002eaea5p1203a3jsn8fa70a908aa2")
                    .asJson().getBody().getObject().getJSONObject("data").getJSONArray("coins");

            DataBaseManager dataBaseManager = new DataBaseManager(getActivity().getApplicationContext());
            String[] coinUUIDs = dataBaseManager.getUsersFavCoinsFromUsername(mainActivity.getCurrentUser());

            String[] sample = new String[10];

            for (int i = 0; i < response.length(); i++){
                if (ArrayUtils.contains(coinUUIDs, response.getJSONObject(i).getString("uuid"))){
                    //System.out.println(response.getJSONObject(i).getString("name") + " added to list"); // I can do this more efficient by putting all the setters in the instance
                    Coin_Item currentCoin = new Coin_Item("","","", "", "", sample, "", "");
                    currentCoin.setCoinName(response.getJSONObject(i).getString("name"));
                    currentCoin.setCoinAccronym(response.getJSONObject(i).getString("symbol"));
                    currentCoin.setImageResource(response.getJSONObject(i).getString("iconUrl"));
                    currentCoin.setCoinChange(response.getJSONObject(i).getString("change"));
                    currentCoin.setCoinUUID(response.getJSONObject(i).getString("uuid"));
                    currentCoin.setPrice(response.getJSONObject(i).getString("price"));

                    //gets sparkline and formats it
                    JSONArray sparklineResponse = response.getJSONObject(i).getJSONArray("sparkline");

                    String[] sparkLine = new String[10];
                    sparkLine[0] = sparklineResponse.getString(0);
                    sparkLine[1] = sparklineResponse.getString(1);
                    sparkLine[2] = sparklineResponse.getString(2);
                    sparkLine[3] = sparklineResponse.getString(3);
                    sparkLine[4] = sparklineResponse.getString(4);
                    sparkLine[5] = sparklineResponse.getString(5);
                    sparkLine[6] = sparklineResponse.getString(6);
                    sparkLine[7] = sparklineResponse.getString(7);
                    sparkLine[8] = sparklineResponse.getString(8);
                    sparkLine[9] = sparklineResponse.getString(9);

                    currentCoin.setSparkLine(sparkLine);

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
        dataBaseManager.outputAllFavCoinData(); // REMOVE
        getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainerView, new ViewCoinFragment(coinUUID)).commit();
    }


    ItemTouchHelper.SimpleCallback itemTouchHelperCallback =
            new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT | ItemTouchHelper.LEFT) {
                @Override
                public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                    return false;
                }

                @Override
                public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {

                    DataBaseManager dataBaseManager = new DataBaseManager(getActivity().getApplicationContext());
                    if (direction == 4){
                        if (dataBaseManager.removeFavouriteCoin(mainActivity.getCurrentUser(), coinListConstructor.get(viewHolder.getLayoutPosition()).getCoinUUID())){
                            Toast.makeText(getContext(), coinListConstructor.get(viewHolder.getLayoutPosition()).getCoinName() + " removed from favourites", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(getContext(), "error removing coin", Toast.LENGTH_SHORT).show();
                        }
                        mainActivity.refreshFavouriteFragment();
                    } else {
                        favAdapter.notifyDataSetChanged();
                    }
                }
            };

}

