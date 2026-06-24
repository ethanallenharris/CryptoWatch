package com.example.cryptowatch.RecyclerViews.Adapters.PeopleRecylerView;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cryptowatch.DataBaseManager;
import com.example.cryptowatch.Fragments.FriendsFragment;
import com.example.cryptowatch.R;
import com.example.cryptowatch.person;

import java.util.ArrayList;

public class peopleAdapter extends RecyclerView.Adapter<peopleAdapter.ViewHolder>{

    private ArrayList<person> peopleList = new ArrayList<>();
    private Context context;
    public FriendsFragment fragment;
    public String currentUser;


    public peopleAdapter(ArrayList<person> peopleList, Context context, FriendsFragment fFragment, String currentUser) {
        this.peopleList = peopleList;
        this.context = context;
        this.fragment = fFragment;
        this.currentUser = currentUser;
    }

    @NonNull
    @Override
    public peopleAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.person_item, parent, false);
        peopleAdapter.ViewHolder evh = new peopleAdapter.ViewHolder(v);
        return evh;
    }

    @Override
    public void onBindViewHolder(@NonNull peopleAdapter.ViewHolder holder, int position) {
        person currentPerson = peopleList.get(position);
//        holder.profilePicture.setImageResource(ADD IMAGE THING);
        holder.fullname.setText(currentPerson.getForename() + " " + currentPerson.getSurname());
        holder.username.setText(currentPerson.getUsername());
        holder.usernameString = currentPerson.getUsername();
        holder.currentUser = this.currentUser;

        holder.fFragment = fragment;

        if (currentPerson.getRelationship().equals("friends")){
            holder.decline.setVisibility(View.GONE);
            holder.accept.setVisibility(View.GONE);
        }


    }

    @Override
    public int getItemCount() {
        return peopleList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        public ImageView profilePicture;
        public TextView username;
        public TextView fullname;
        public String usernameString;
        private FriendsFragment fFragment;
        private CardView accept;
        private CardView decline;
        private CardView backCard;
        private String currentUser;

        public ViewHolder(View itemView){
            super(itemView);
            profilePicture = itemView.findViewById(R.id.profileItem);
            username = itemView.findViewById(R.id.usernameItem);
            fullname = itemView.findViewById(R.id.fullnameItem);
            accept = itemView.findViewById(R.id.accept);
            decline = itemView.findViewById(R.id.decline);
            backCard = itemView.findViewById(R.id.backCardPerson);

            DataBaseManager dataBaseManager = new DataBaseManager(context);


            backCard.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    //fragment change to user
                    fFragment.changeToUser(usernameString);
                }
            });

            accept.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    dataBaseManager.makeFriends(usernameString, currentUser);
                    Toast.makeText(context, usernameString + " is now a friend", Toast.LENGTH_SHORT).show();
                    fFragment.refreshSelf();
                }
            });

            decline.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    dataBaseManager.removeFrienship(usernameString, currentUser);
                    Toast.makeText(context, usernameString + " declined", Toast.LENGTH_SHORT).show();
                    fFragment.refreshSelf();
                }
            });
        }

    }
}
