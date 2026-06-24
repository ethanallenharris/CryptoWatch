package com.example.cryptowatch.RecyclerViews.Adapters.ProfileCoinRecyclerView;

import android.content.Context;
import android.graphics.drawable.PictureDrawable;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.example.cryptowatch.Coin_Item;
import com.example.cryptowatch.Fragments.CoinsFragment;
import com.example.cryptowatch.Fragments.ProfileFragment;
import com.example.cryptowatch.R;
import com.example.cryptowatch.RecyclerViews.Adapters.CoinRecyclerView.coinAdapter;
import com.example.cryptowatch.RecyclerViews.Adapters.FavouriteRecyclerView.favAdapter;
import com.example.cryptowatch.svg_rendering.SvgSoftwareLayerSetter;

import java.util.ArrayList;

public class profileCoinAdapter extends RecyclerView.Adapter<profileCoinAdapter.ViewHolder> {

    private ArrayList<Coin_Item> coinList;
    private Context context;
    private RequestBuilder<PictureDrawable> requestBuilder;
    public ProfileFragment fragment;

    @NonNull
    @Override
    public profileCoinAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.profile_coin_item, parent, false);
        profileCoinAdapter.ViewHolder evh = new profileCoinAdapter.ViewHolder(v);
        return evh;
    }

    public profileCoinAdapter(Context context, ArrayList<Coin_Item> coinList, ProfileFragment pFragment) {
        this.context = context;
        this.coinList = coinList;
        this.fragment = pFragment;
    }

    @Override
    public void onBindViewHolder(@NonNull profileCoinAdapter.ViewHolder holder, int position) {
        Coin_Item currentCoinItem = coinList.get(position);

        Uri uri = Uri.parse(currentCoinItem.getImageResource());
        requestBuilder =
                Glide.with(context)
                        .as(PictureDrawable.class)
                        .placeholder(R.drawable.ic_default_coin_foreground)
                        .error(R.drawable.ic_default_coin_foreground)
                        .listener(new SvgSoftwareLayerSetter());
        requestBuilder.load(uri).into(holder.coinLogo);

        holder.coinUUID = currentCoinItem.getCoinUUID();
        holder.vhFragment = fragment;
    }


    @Override
    public int getItemCount() { return coinList.size(); }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {


        public String coinUUID;
        public ProfileFragment vhFragment;
        public ImageView coinLogo;

        public ViewHolder(View itemView) {
            super(itemView);
            coinLogo = itemView.findViewById(R.id.profileCoin);
            itemView.setOnClickListener(this);
        }


        @Override
        public void onClick(View view) {
            System.out.println(coinUUID + " clicked");
            vhFragment.ChangeToCoin(coinUUID);
        }
    }
}