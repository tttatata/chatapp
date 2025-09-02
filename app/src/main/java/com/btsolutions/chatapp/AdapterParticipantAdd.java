package com.btsolutions.chatapp;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.provider.ContactsContract;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.HashMap;

public class AdapterParticipantAdd extends  RecyclerView.Adapter<AdapterParticipantAdd.HolderParticipantAdd> {
private Context context;
private ArrayList<ModelContactsList> userlist;
private String groupId,myGroupRole;

    public AdapterParticipantAdd(Context context, ArrayList<ModelContactsList> userlist, String groupId, String myGroupRole) {
        this.context = context;
        this.userlist = userlist;
        this.groupId = groupId;
        this.myGroupRole = myGroupRole;
    }

    @NonNull
    @Override
    public HolderParticipantAdd onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
       View view = LayoutInflater.from(context).inflate(R.layout.participant_add,parent,false);
       return new HolderParticipantAdd(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HolderParticipantAdd holder, int position) {
            ModelContactsList modelUser = userlist.get(position);
            String name = modelUser.getName();

             String image = modelUser.getImage();
      //  String email = modelUser.getEmail();
    final String uid = modelUser.getUid();
    holder.nameTv.setText(name);
    try {
        Picasso.get().load(image).placeholder(R.drawable.profileicon).into(holder.avatarIv);

    }
    catch (Exception e){
        holder.avatarIv.setImageResource(R.drawable.profileicon);
    }
    checkIfAlreadyExists(modelUser,holder);
    holder.itemView.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Groups");
            ref.child(groupId).child("Participants").child(uid)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                String hisPreviousRole = "" + snapshot.child("role").getValue();

                                String[] options;
                                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                                builder.setTitle("Choose Option");
                                if (myGroupRole.equals("creator")) {
                                    if (hisPreviousRole.equals("admin")) {
                                        options = new String[]{"Remove Admin", "Remove user"};
                                        builder.setItems(options, new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface dialogInterface, int i) {
                                                if (i == 0) {
                                                    removeAdmin(modelUser);
                                                } else {
                                                    removeParticipant(modelUser);
                                                }
                                            }

                                        }).show();
                                    }
                                    else if(hisPreviousRole.equals("participants")){
                                        options = new String[]{"Make Admin","Remove User"};
                                        builder.setItems(options, new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface dialogInterface, int i) {
                                                if(i==0)
                                                {
                                                    makeAdmin(modelUser);
                                                }
                                                else {
                                                    removeParticipant(modelUser);
                                                }
                                            }
                                        }).show();

                                }
                            }
                            else if(myGroupRole.equals("admin")) {
                                    if (hisPreviousRole.equals("creator")) {
                                        Toast.makeText(context, "Creator of Group", Toast.LENGTH_SHORT).show();
                                    } else if (hisPreviousRole.equals("admin")) {
                                        options = new String[]{"Remove Admin", "Remove user"};
                                        builder.setItems(options, new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface dialogInterface, int i) {
                                                if (i == 0) {
                                                    removeAdmin(modelUser);
                                                } else {
                                                    removeParticipant(modelUser);
                                                }
                                            }

                                        }).show();
                                    }
                                    else if(hisPreviousRole.equals("participant")){
                                        options = new String[]{"Make admin","Remove User"};
                                        builder.setItems(options, new DialogInterface.OnClickListener() {
                                            @Override
                                            public void onClick(DialogInterface dialogInterface, int i) {
                                                if(i==0)
                                                {
                                                    makeAdmin(modelUser);
                                                }
                                                else {
                                                    removeParticipant(modelUser);
                                                }
                                            }
                                        }).show();
                                    }
                                }
                                }
                                else{
                                    AlertDialog.Builder builder = new AlertDialog.Builder(context);
                                    builder.setTitle("Add Participant")
                                            .setMessage("Add this user in this group?")
                                            .setPositiveButton("ADD", new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialogInterface, int i) {
                                                    addParticipant(modelUser);
                                                }
                                            }).setNegativeButton("CANCEL", new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialogInterface, int i) {
                                                    dialogInterface.dismiss();
                                                }
                                            }).show();
                                }
                            }


                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {

                        }
                    });
        }
    });


    }

    private void makeAdmin(ModelContactsList modelUser) {

        HashMap<String,Object> hashMap = new HashMap<>();

        hashMap.put("role","admin");
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Groups");
        ref.child(groupId).child("Participants").child(modelUser.getUid()).updateChildren(hashMap)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Toast.makeText(context, "The user is now admin", Toast.LENGTH_SHORT).show();
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(context, " "+e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }



    private void removeParticipant(ModelContactsList modelUser) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Groups");
        ref.child(groupId).child("Participants").child(modelUser.getUid()).removeValue()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {

                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {

                    }
                });
    }

    private void removeAdmin(ModelContactsList modelUser) {

        HashMap<String,Object> hashMap = new HashMap<>();

        hashMap.put("role","participant ");
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Groups");
        ref.child(groupId).child("Participants").child(modelUser.getUid()).updateChildren(hashMap)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Toast.makeText(context, "The user is now admin", Toast.LENGTH_SHORT).show();
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(context, " "+e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void addParticipant(ModelContactsList modelUser) {
        String timestamp = " "+System.currentTimeMillis();
        HashMap<String,String> hashMap = new HashMap<>();
        hashMap.put("uid", modelUser.getUid());
        hashMap.put("role","participant");
        hashMap.put("timestamp", ""+timestamp);
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Groups");
        ref.child(groupId).child("Participants").child(modelUser.getUid()).setValue(hashMap).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                Toast.makeText(context, "Added successfull ", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkIfAlreadyExists(ModelContactsList modelUser, HolderParticipantAdd holder) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Groups");
        ref.child(groupId).child("Participants").child(modelUser.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if(snapshot.exists()){
                            String hisRole = ""+snapshot.child("role").getValue();
                            holder.statusTv.setText(hisRole);
                        }else {
                            holder.statusTv.setText("");

                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
    }

    @Override
    public int getItemCount() {
        return userlist.size();
    }

    class HolderParticipantAdd extends RecyclerView.ViewHolder{
        private ImageView avatarIv;
        private TextView nameTv,emailTv,statusTv;

        public HolderParticipantAdd(@NonNull View itemView) {
            super(itemView);
            avatarIv = itemView.findViewById(R.id.avatarIv);
            nameTv = itemView.findViewById(R.id.nameTv);
            emailTv = itemView.findViewById(R.id.emailTv);
            statusTv = itemView.findViewById(R.id.statusTv);
        }
    }
}
