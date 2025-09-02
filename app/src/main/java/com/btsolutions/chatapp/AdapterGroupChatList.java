package com.btsolutions.chatapp;

import android.content.Context;
import android.content.Intent;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;


import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.blogspot.atifsoftwares.circularimageview.CircularImageView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.Calendar;

public class AdapterGroupChatList extends RecyclerView.Adapter<AdapterGroupChatList.HolderGroupChatList> {
    private Context context;
    private ArrayList<ModelGroupChatList> groupChatLists;

    public AdapterGroupChatList(Context context, ArrayList<ModelGroupChatList> groupChatLists) {
        this.context = context;
        this.groupChatLists = groupChatLists;
    }

    @NonNull
    @Override
    public HolderGroupChatList onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View  view = LayoutInflater.from(parent.getContext()).inflate(R.layout.groups_display_layout,parent,false);

        return new HolderGroupChatList(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HolderGroupChatList holder, int position) {
        ///get data
        ModelGroupChatList model = groupChatLists.get(position);
        String groupId = model.getGroupId();
        String groupicon = model.getGroupIcon();
        String groupTitle = model.getGroupTitle();


        holder.nameTv.setText("");
        holder.timeTv.setText("");
        holder.mesageTv.setText("");


        //////////load last mesage
        LoadLastMessage(model,holder);

        ////set data
         holder.groupTitleTv.setText((groupTitle));
        try {
            Picasso.get().load(groupicon).placeholder(R.drawable.profileicon).into(holder.groupIconTv);
        }
        catch (Exception e){
            holder.groupIconTv.setImageResource(R.drawable.profileicon);
        }
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context,GroupChatActivity.class);
                intent.putExtra("groupId",groupId);
                context.startActivity(intent);
            }
        });

    }

    private void LoadLastMessage(ModelGroupChatList model, HolderGroupChatList holder) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Groups");
        ref.child(model.getGroupId()).child("Messages").limitToLast(1)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for(DataSnapshot ds: snapshot.getChildren()){
                            String message = ""+ds.child("message").getValue();
                            String timestamp= ""+ds.child("timestamp").getValue();
                            String sender = ""+ds.child("sender").getValue();
                            Calendar cal = Calendar.getInstance();
                            cal.setTimeInMillis(Long.parseLong(timestamp));
                            String dateTime = DateFormat.format("dd/MM/yyyy hh:mm",cal).toString();


                            holder.mesageTv.setText(message);
                            holder.timeTv.setText(dateTime);
                            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Users");
                            ref.orderByChild("uid").equalTo(sender)
                                    .addValueEventListener(new ValueEventListener() {
                                        @Override
                                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                                            for(DataSnapshot ds: snapshot.getChildren())
                                            {
                                                String name = ""+ds.child("name").getValue();
                                                holder.nameTv.setText(name);
                                            }
                                        }

                                        @Override
                                        public void onCancelled(@NonNull DatabaseError error) {

                                        }
                                    });


                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
    }

    @Override
    public int getItemCount() {
        return groupChatLists.size();
    }

    class HolderGroupChatList extends RecyclerView.ViewHolder{
        CircularImageView groupIconTv;
        TextView groupTitleTv,nameTv,mesageTv,timeTv;

        public HolderGroupChatList(@NonNull View itemView) {
            super(itemView);
            groupIconTv = itemView.findViewById(R.id.groupIconIv);
            groupTitleTv = (TextView) itemView.findViewById(R.id.groupTitleTV);
            nameTv = itemView.findViewById(R.id.nameTV);
            mesageTv = itemView.findViewById(R.id.messageTV);
            timeTv= itemView.findViewById(R.id.timeTV);
        }
    }
}
