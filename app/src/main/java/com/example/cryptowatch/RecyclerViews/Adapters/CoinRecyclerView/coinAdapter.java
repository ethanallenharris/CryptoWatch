package com.example.cryptowatch.RecyclerViews.Adapters.CoinRecyclerView;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.PictureDrawable;
import android.net.Uri;
import android.provider.ContactsContract;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cryptowatch.Coin_Item;

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.example.cryptowatch.svg_rendering.SvgSoftwareLayerSetter;
import com.example.cryptowatch.Fragments.CoinsFragment;
import com.example.cryptowatch.R;

import java.util.ArrayList;

public class coinAdapter extends RecyclerView.Adapter<coinAdapter.ViewHolder>{

    private ArrayList<Coin_Item> vCoinList;
    private Context context;
    private RequestBuilder<PictureDrawable> requestBuilder;
    public CoinsFragment fragment;


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.crypto_item, parent, false);
        ViewHolder evh = new ViewHolder(v);
        return evh;
    }

    public coinAdapter(Context context, ArrayList<Coin_Item> coinList, CoinsFragment pFragment) {
        this.context = context;
        this.vCoinList = coinList;
        this.fragment = pFragment;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Coin_Item currentCoinItem = vCoinList.get(position);
        Uri uri = Uri.parse(currentCoinItem.getImageResource());
        requestBuilder =
                Glide.with(context)
                    .as(PictureDrawable.class)
                    .placeholder(R.drawable.ic_default_coin_foreground)
                    .error(R.drawable.ic_default_coin_foreground)
                    .listener(new SvgSoftwareLayerSetter());
        requestBuilder.load(uri).into(holder.coinLogo);
//        Glide.with(context).load(currentCoinItem.getImageResource()).into(holder.vImageView);
        holder.coinName.setText(currentCoinItem.getCoinName());
        holder.coinID.setText(currentCoinItem.getCoinIdentifier());
        holder.coinChange.setText(currentCoinItem.getCoinHistory());
        holder.coinUUID = currentCoinItem.getCoinUUID();
        holder.hFragment = fragment;
        if (Double.parseDouble(currentCoinItem.getCoinHistory()) >= 0.01){
            holder.coinChange.setTextColor(Color.parseColor("#4ECF30"));
            holder.coingChangeIcon.setImageResource(R.drawable.ic_up_foreground);
        } else if (Double.parseDouble(currentCoinItem.getCoinHistory()) < 0.00){
            holder.coinChange.setTextColor(Color.parseColor("#ff1100"));
            holder.coingChangeIcon.setImageResource(R.drawable.ic_down_foreground);
        }

        if (!holder.hFragment.checkIfCoinIsUserFav(holder.coinUUID)){
            holder.coinFav.setVisibility(View.GONE);
        }

    }

    @Override
    public int getItemCount() {
        return vCoinList.size();
    }



    public static class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        public ImageView coinLogo;
        public TextView coinName;
        public TextView coinID;
        public TextView coinChange;
        public ImageView coingChangeIcon;
        public String coinUUID;
        private CoinsFragment hFragment;
        public ImageView coinFav;

        public ViewHolder(View itemView){
            super(itemView);
            coinLogo = itemView.findViewById(R.id.CoinImage);
            coinName = itemView.findViewById(R.id.CoinName);
            coinID = itemView.findViewById(R.id.CoinID);
            coinChange = itemView.findViewById(R.id.CoinChange);
            coingChangeIcon = itemView.findViewById(R.id.CoinChangeIcon);
            coinFav = itemView.findViewById(R.id.coinStar);
            itemView.setOnClickListener(this);
        }


        public void onClick(View view) {
//            CoinsFragment coin = new CoinsFragment();
//            coin.changeFragmentToCoin();
            hFragment.ChangeToCoin(coinUUID);
        }


    }





}
