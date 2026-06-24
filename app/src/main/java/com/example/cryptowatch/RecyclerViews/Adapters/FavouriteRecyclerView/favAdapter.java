package com.example.cryptowatch.RecyclerViews.Adapters.FavouriteRecyclerView;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.PictureDrawable;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.example.cryptowatch.svg_rendering.SvgSoftwareLayerSetter;
import com.example.cryptowatch.Coin_Item;
import com.example.cryptowatch.Fragments.FavouriteFragment;
import com.example.cryptowatch.R;
import com.jjoe64.graphview.DefaultLabelFormatter;
import com.jjoe64.graphview.GraphView;
import com.jjoe64.graphview.series.DataPoint;
import com.jjoe64.graphview.series.LineGraphSeries;

import java.util.ArrayList;
import java.util.Arrays;

public class favAdapter extends RecyclerView.Adapter<favAdapter.ViewHolder> {

    private Context context;
    public FavouriteFragment fragment;
    private ArrayList<Coin_Item> CoinList;
    private RequestBuilder<PictureDrawable> requestBuilder;

    public favAdapter(Context context, ArrayList<Coin_Item> coinList, FavouriteFragment pFragment){
        this.context = context;
        CoinList = coinList;
        fragment = pFragment;
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.favourite_item, parent, false);
        favAdapter.ViewHolder evh = new favAdapter.ViewHolder(v);
        return evh;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Coin_Item currentCoinItem = CoinList.get(position);
        Uri uri = Uri.parse(currentCoinItem.getImageResource());
        requestBuilder =
                Glide.with(context)
                        .as(PictureDrawable.class)
                        .placeholder(R.drawable.ic_default_coin_foreground)
                        .error(R.drawable.ic_default_coin_foreground)
                        .listener(new SvgSoftwareLayerSetter());
        requestBuilder.load(uri).into(holder.coinLogo);
        holder.coinName.setText(currentCoinItem.getCoinName());
        holder.coinID.setText(currentCoinItem.getCoinIdentifier());
        holder.coinChange.setText(currentCoinItem.getCoinHistory());
        holder.coinUUID = currentCoinItem.getCoinUUID();
        holder.fFragment = fragment;
        if (Double.parseDouble(currentCoinItem.getCoinHistory()) >= 0.01) {
            holder.coinChange.setTextColor(Color.parseColor("#4ECF30"));
            holder.coingChangeIcon.setImageResource(R.drawable.ic_up_foreground);
        } else if (Double.parseDouble(currentCoinItem.getCoinHistory()) < 0.00) {
            holder.coinChange.setTextColor(Color.parseColor("#ff1100"));
            holder.coingChangeIcon.setImageResource(R.drawable.ic_down_foreground);
        }

//        holder.sparklineGraph
        LineGraphSeries<DataPoint> series = new LineGraphSeries<>();
        String[] sparkline = currentCoinItem.getSparkLine();
        try {
            for (int i = 0; i < 10; i++) {
                series.appendData(new DataPoint(i, Float.parseFloat(sparkline[i])), true, 1000);
            }
        } catch (Exception e) {
            System.out.println(e);
        }


        series.setColor(R.color.deepPurple);
        holder.sparklineGraph.getViewport().setXAxisBoundsManual(true);
        holder.sparklineGraph.getViewport().setMinX(0);
        holder.sparklineGraph.getViewport().setMaxX(9);

        holder.sparklineGraph.getGridLabelRenderer().setLabelFormatter(new DefaultLabelFormatter() {
            @Override
            public String formatLabel(double value, boolean isValueX) {
                return null;
            }
        });

        holder.sparklineGraph.addSeries(series);

        try {
            if (currentCoinItem.getPrice().length() > 8){
                String[] coinPriceSplit = currentCoinItem.getPrice().split("\\.");
                System.out.println(Arrays.toString(coinPriceSplit));
                int leftAmount = coinPriceSplit[0].length();
                holder.coinPrice.setText(new StringBuilder().append("$").append(coinPriceSplit[0]).append(".").append(coinPriceSplit[1].substring(0, 7 - leftAmount)).toString());

            } else {
                holder.coinPrice.setText(new StringBuilder().append("$").append(currentCoinItem.getPrice()).toString());
            }
        } catch (Exception e){
            holder.coinPrice.setText(new StringBuilder().append("$").append(currentCoinItem.getPrice()).toString());
        }



    }

    @Override
    public int getItemCount() {
        return CoinList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        public ImageView coinLogo;
        public TextView coinName;
        public TextView coinID;
        public TextView coinChange;
        public ImageView coingChangeIcon;
        public String coinUUID;
        private FavouriteFragment fFragment;
        public GraphView sparklineGraph;
        public TextView coinPrice;

        public ViewHolder(View itemView){
            super(itemView);
            coinLogo = itemView.findViewById(R.id.favCoinIcon);
            coinName = itemView.findViewById(R.id.favCoinName);
            coinID = itemView.findViewById(R.id.favCoinID);
            coinChange = itemView.findViewById(R.id.favChange);
            coingChangeIcon = itemView.findViewById(R.id.favCoinChangeIcon);
            sparklineGraph = itemView.findViewById(R.id.sparklineGraph);
            coinPrice = itemView.findViewById(R.id.favCoinPrice);
            itemView.setOnClickListener(this);
        }


        public void onClick(View view) {
//            CoinsFragment coin = new CoinsFragment();
//            coin.changeFragmentToCoin();
            fFragment.ChangeToCoin(coinUUID);
        }
    }
}
