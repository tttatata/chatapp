package com.btsolutions.chatapp;

import android.content.Context;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;

public class AdapterGroupChat extends RecyclerView.Adapter<AdapterGroupChat.HoderGroupChat>{
    private static final int MSG_TYPE_LEFT = 0;
    private static final int MSG_TYPE_RIGHT = 1;
    private Context context;
    private ArrayList<GroupsChat> modelGroupChatList;
    private FirebaseAuth mAuth;

    public AdapterGroupChat(Context context, ArrayList<GroupsChat> modelGroupChatList) {
        this.context = context;
        this.modelGroupChatList = modelGroupChatList;
        mAuth = FirebaseAuth.getInstance();
    }

    @NonNull
    @Override
    public HoderGroupChat onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if(viewType == MSG_TYPE_RIGHT){
            View view = LayoutInflater.from(context).inflate(R.layout.groupchat_right,parent,false);
            return new HoderGroupChat(view);
        }
        else {
            View view = LayoutInflater.from(context).inflate(R.layout.groupchat_left,parent,false);
            return new HoderGroupChat(view);
        }

    }

    @Override
    public void onBindViewHolder(@NonNull HoderGroupChat holder, int position) {
        GroupsChat model = modelGroupChatList.get(position);
        String timestamp = model.getTimestamp();

        String message = model.getMessage();
        Calendar cal = Calendar.getInstance();
       cal.setTimeInMillis(Long.parseLong(timestamp));
       String dateTime = DateFormat.format("dd/MM/yyyy hh:mm",cal).toString();
       ///////set data
        holder.mesageTv.setText(message);
        holder.timeTv.setText(dateTime);
        setUserName(model,holder);

    }

    private void setUserName(GroupsChat model, HoderGroupChat holder) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Users");
        ref.orderByChild("uid").equalTo(model.getSender())
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                            for (DataSnapshot ds: snapshot.getChildren()){
                                String name = ""+ds.child("name").getValue();
                                holder.nameTv.setText(name);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
    }


    @Override
    public int getItemCount() {
        return modelGroupChatList.size();
    }

    @Override
    public int getItemViewType(int position) {
        if(modelGroupChatList.get(position).getSender().equals(mAuth.getUid())){
            return MSG_TYPE_RIGHT;
        }
        else
        {
            return MSG_TYPE_LEFT;
        }
    }

    class HoderGroupChat extends RecyclerView.ViewHolder{
        private TextView nameTv,mesageTv,timeTv;
        public HoderGroupChat(@NonNull View itemView) {
            super(itemView);
            nameTv = itemView.findViewById(R.id.nameTv);
           mesageTv = itemView.findViewById(R.id.messageTv);
            timeTv = itemView.findViewById(R.id.timeTv);

        }

    }
}
