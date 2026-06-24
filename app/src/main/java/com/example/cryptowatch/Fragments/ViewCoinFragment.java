package com.example.cryptowatch.Fragments;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.drawable.PictureDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.example.cryptowatch.Activities.MainActivity;
import com.example.cryptowatch.svg_rendering.SvgSoftwareLayerSetter;
import com.example.cryptowatch.R;
import com.jjoe64.graphview.DefaultLabelFormatter;
import com.jjoe64.graphview.GraphView;
import com.jjoe64.graphview.series.DataPoint;
import com.jjoe64.graphview.series.LineGraphSeries;

import java.text.Format;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import kong.unirest.Unirest;
import kong.unirest.json.JSONObject;

public class ViewCoinFragment extends Fragment {

    public String coinUUID;
    public String CoinName;
    public String CoinRank;
    public int count = 0;
    private RequestBuilder<PictureDrawable> requestBuilder;
    Uri uri;

    public ViewCoinFragment(String pCoinUUID) {
        coinUUID = pCoinUUID;
    }

    @SuppressLint("ResourceAsColor")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.view_coin_fragment, container, false);

        MainActivity mainActivity = (MainActivity) getActivity();




//        MAKE IT SO THAT THE BUTTON WILL REMEBER THE PREVIOUS PAGE AND JAVA CLASS USED SO IT CAN GO BACK TO IT
        ImageView backButton = (ImageView) v.findViewById(R.id.backButton);
        backButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainerView, new CoinsFragment()).commit();

                //profile
                //favs
                //coins

                String previousFragment = mainActivity.getPreviousFragmentID();
                if (previousFragment.contains("profile_fragment")){
                    String[] fragParts = previousFragment.split("\\.");
                    getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainerView, new ProfileFragment(fragParts[1])).commit();
                } else if (previousFragment.equals("favourite_fragment")){
                    getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainerView, new FavouriteFragment()).commit();
                } else if (previousFragment.equals("coins_fragment")){
                    getActivity().getSupportFragmentManager().beginTransaction().replace(R.id.fragmentContainerView, new CoinsFragment()).commit();
                }
            }
        });

        //calls fuction to retrieve and set coin data
//        GenerateCoinData(v);

        try {
            GenerateCoinGraph(v);
        } catch (Exception e) {
            Toast.makeText(getContext(), "error with api", Toast.LENGTH_SHORT).show();
        }

        GenerateCoinData(v);


        System.out.println(coinUUID);

        return v;
    }

    public void GenerateCoinGraph(View v) {
        Thread thread = new Thread(() -> {


            JSONObject response = Unirest.get("https://coinranking1.p.rapidapi.com/coin/" + coinUUID + "/history?referenceCurrencyUuid=yhjMzLPhuIDl&timePeriod=3h")
                    .header("X-RapidAPI-Host", "coinranking1.p.rapidapi.com")
                    .header("X-RapidAPI-Key", "ea6bf08877mshc1c4669002eaea5p1203a3jsn8fa70a908aa2")
                    .asJson().getBody().getObject();

            System.out.println(response);

            GraphView graph = (GraphView) v.findViewById(R.id.graph);
            LineGraphSeries<DataPoint> series = new LineGraphSeries<>();
            // calculates generates the number of minutes ago for the x axis tags
            try {
                for (int i = 0; i < (response.getJSONObject("data").getJSONArray("history").length() / 2); i++){
                    java.util.Date time = new java.util.Date((long)Integer.parseInt(response.getJSONObject("data").getJSONArray("history").getJSONObject(i).getString("timestamp"))*1000);
                    float price = Float.parseFloat(response.getJSONObject("data").getJSONArray("history").getJSONObject(i).getString("price"));
                    series.appendData(new DataPoint(i , price), true, 1000);
                }

                series.setColor(R.color.deepPurple);
                series.setThickness(10);
                graph.getViewport().setXAxisBoundsManual(true);
                graph.getViewport().setMinX(0);
                graph.getViewport().setMaxX(90);
                graph.getGridLabelRenderer().setNumHorizontalLabels(6);
                graph.getGridLabelRenderer().setVerticalLabelsColor(R.color.black);
                graph.getGridLabelRenderer().setHorizontalLabelsColor(R.color.black);
                graph.getGridLabelRenderer().reloadStyles();
                graph.getGridLabelRenderer().setGridColor(R.color.black);
                graph.getGridLabelRenderer().setHorizontalAxisTitleColor(R.color.black);
                graph.getGridLabelRenderer().setVerticalAxisTitleColor(R.color.black);
                graph.getGridLabelRenderer().setVerticalLabelsSecondScaleColor(R.color.black);


                graph.getGridLabelRenderer().setLabelFormatter(new DefaultLabelFormatter() {
                    @Override
                    public String formatLabel(double value, boolean isValueX) {
                        if (isValueX) {
                            Calendar calender = Calendar.getInstance();
                            Date currentDate = new Date();
                            calender.setTime(currentDate);
                            Format formatter = new SimpleDateFormat("HH:mm");

                            switch (count){
                                //0.0
                                case 0:
                                    ++count;
                                    calender.add(Calendar.MINUTE, -180);
                                    return formatter.format(calender.getTime());
                                //20.0
                                case 1:
                                    ++count;
                                    calender.add(Calendar.MINUTE, -150);
                                    return formatter.format(calender.getTime());
                                //40.0
                                case 2:
                                    ++count;
                                    calender.add(Calendar.MINUTE, -120);
                                    return formatter.format(calender.getTime());
                                //60.0
                                case 3:
                                    ++count;
                                    calender.add(Calendar.MINUTE, -90);
                                    return formatter.format(calender.getTime());
                                //80.0
                                case 4:
                                    ++count;
                                    calender.add(Calendar.MINUTE, -15);
                                    return formatter.format(calender.getTime());
                                //There is no 90 value for some reason :/
                                case 5:
                                    if (value == 90){
                                        return formatter.format(calender.getTime());
                                    }
                                    count = 0;
                                    return null;
                            }
                        } else {
                            return "$" + super.formatLabel(value, isValueX);
                        }
                        return null;
                    }
                });
                graph.addSeries(series);
            } catch (Exception e) {
                System.out.println(e);
            }

        });
        thread.start();
        try {
            thread.join();


        } catch (InterruptedException e) {
            e.printStackTrace();
        }


    }

    public void GenerateCoinData(View v) {
        Thread thread = new Thread(() -> {
            JSONObject response = Unirest.get("https://api.coinranking.com/v2/coin/" + coinUUID + "?referenceCurrencyUuid=5k-_VTxqtCEI")
                    .header("X-RapidAPI-Host", "coinranking1.p.rapidapi.com")
                    .header("X-RapidAPI-Key", "ea6bf08877mshc1c4669002eaea5p1203a3jsn8fa70a908aa2")
                    .asJson().getBody().getObject();
            System.out.println(response);

            //generates the green/red recent changes value and colors
            Generate24hrSummary(response.getJSONObject("data").getJSONObject("coin").getString("change"), v);

            //generate coin logo
            ImageView coinIcon = (ImageView) v.findViewById(R.id.coinImageLogo);
            uri = Uri.parse(response.getJSONObject("data").getJSONObject("coin").getString("iconUrl"));

            //generate coin name
            TextView title = (TextView) v.findViewById(R.id.CoinNameView);
            title.setText(response.getJSONObject("data").getJSONObject("coin").getString("name"));

            //generates description
            TextView descriptionText = (TextView) v.findViewById(R.id.coinDescription);
            String description = response.getJSONObject("data").getJSONObject("coin").getString("description");
            String[] description_parts = description.split("</p>");
            description = description_parts[0].substring(3);
            descriptionText.setText(description);

            //generates coin rank number
            TextView rankTxt = (TextView) v.findViewById(R.id.CoinRank);
            rankTxt.setText("#" + response.getJSONObject("data").getJSONObject("coin").getString("rank"));

            //generates price per unit
            TextView priceTxt = (TextView) v.findViewById(R.id.pricePerUnit);
            priceTxt.setText("$" + response.getJSONObject("data").getJSONObject("coin").getString("price"));

            //generates exchanges
            TextView exchangesTxt = (TextView) v.findViewById(R.id.Exchanges);
            exchangesTxt.setText(response.getJSONObject("data").getJSONObject("coin").getString("numberOfExchanges"));



        });
        thread.start();
        try {
            thread.join();
            requestBuilder = Glide.with(this)
                    .as(PictureDrawable.class)
                    .placeholder(R.drawable.ic_default_coin_foreground)
                    .error(R.drawable.ic_default_coin_foreground)
                    .listener(new SvgSoftwareLayerSetter());
            requestBuilder.load(uri).into((ImageView) v.findViewById(R.id.coinImageLogo));
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void Generate24hrSummary(String number, View v){
        TextView perfText = (TextView) v.findViewById(R.id.CoinPerformanceText);
        ImageView perfIcon = (ImageView) v.findViewById(R.id.CoinPerformanceImg);
        perfText.setText(number);
        if (Double.parseDouble(number) >= 0.01){
            perfText.setTextColor(Color.parseColor("#4ECF30"));
            perfIcon.setImageResource(R.drawable.ic_up_foreground);
        } else if (Double.parseDouble(number) < 0.00){
            perfText.setTextColor(Color.parseColor("#ff1100"));
            perfIcon.setImageResource(R.drawable.ic_down_foreground);
        }
    }

}
