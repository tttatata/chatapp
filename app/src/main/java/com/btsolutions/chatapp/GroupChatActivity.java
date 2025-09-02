package com.btsolutions.chatapp;

import static com.btsolutions.chatapp.R.*;
import static com.btsolutions.chatapp.R.id.*;


import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.StorageTask;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;


public class GroupChatActivity extends AppCompatActivity {


    private TextView NameGroup;
    private RecyclerView chatlist;
    private CircleImageView userImage;
    private Toolbar ChatToolBar;
    private ImageButton sendFileButton,addParButton;
    private FrameLayout sendMessageButton;
    private EditText MessageInputText;
    private DatabaseReference RootRef;
    private FirebaseAuth mAuth;
    private final List<Messages> messagesList = new ArrayList<>();
    private LinearLayoutManager linearLayoutManager;
    private MessageAdapter messageAdapter;
    private RecyclerView userMessagesList;
    private String groupId, myGroupRole;
    private String checker = "", myUrl = "";
    private StorageTask uploadTask;
    private ProgressDialog loadingBar;
    private Uri fileUri;
    private ArrayList<GroupsChat> groupsChatList;
    private AdapterGroupChat adapterGroupChat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(layout.activity_group_chat);
        ChatToolBar= findViewById(toolbar);
        NameGroup = findViewById(groupTitleTV);
        sendFileButton = findViewById(send_files_btn);
        sendMessageButton = findViewById(send_message_button);
        MessageInputText = findViewById(input_message);
        addParButton = findViewById(action_add_participant);
        chatlist = findViewById(chats_list);
        setSupportActionBar(ChatToolBar);
        Intent intent = getIntent();
        groupId = intent.getStringExtra("groupId");
        mAuth = FirebaseAuth.getInstance();
        loadGroupinfo();
        loadGroupMessages();
        loadMyGroupRole();


        sendMessageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String message = MessageInputText.getText().toString().trim();
                ///valid
                if (TextUtils.isEmpty(message)) {
                    Toast.makeText(GroupChatActivity.this, "Can't send empty message", Toast.LENGTH_SHORT).show();
                } else {
                    sendMessage(message);
                }
            }
        });
        addParButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addParActivity();
            }
        });

    }

    private void loadMyGroupRole() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Groups");
        ref.child(groupId).child("Participants").orderByChild("uid").equalTo(mAuth.getUid())
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            myGroupRole = "" + ds.child("role").getValue();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
    }

//    @Override
//    public boolean onCreateOptionsMenu(Menu menu) {
//        getMenuInflater().inflate(R.menu.options_menu, menu);
//        menu.findItem(R.id.main_create_group_option).setVisible(false);
//        menu.findItem(R.id.main_profile_option).setVisible(false);
//        menu.findItem(R.id.main_find_friends_option).setVisible(false);
//        menu.findItem(R.id.main_logout_option).setVisible(false);
//        if(myGroupRole.equals("creator")||myGroupRole.equals("admin")){
//            menu.findItem(action_add_participant).setVisible(true);
//
//        }
//        else{
//            menu.findItem(action_add_participant).setVisible(false);
//        }
//        return super.onCreateOptionsMenu(menu);
//    }
//
//    @Override
//    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
//
//        int id = item.getItemId();
//        if (id == R.id.action_add_participant){
//            Intent intent = new Intent(this,GroupParticipantAddActivity.class);
//            intent.putExtra("groupId",groupId);
//            startActivity(intent);
//
//        }
//        return super.onOptionsItemSelected(item);
//    }

    private void loadGroupMessages() {
        //////init list
        groupsChatList = new ArrayList<>();

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Groups");
        ref.child(groupId).child("Messages").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                groupsChatList.clear();
                for (DataSnapshot ds:snapshot.getChildren()){
                    GroupsChat model = ds.getValue(GroupsChat.class);
                    groupsChatList.add(model);
                }
                adapterGroupChat = new AdapterGroupChat(GroupChatActivity.this,groupsChatList);
                ///set to recyclerview
                chatlist.setAdapter(adapterGroupChat);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
    private void addParActivity(){
                if(myGroupRole.equals("creator")||myGroupRole.equals("admin")){
            addParButton.setVisibility(View.INVISIBLE);

        }
        else{
                    addParButton.setVisibility(View.VISIBLE);

                }



        Intent addsParIntent = new Intent(this,GroupParticipantAddActivity.class);
        addsParIntent.putExtra("groupId",groupId);
        startActivity(addsParIntent);

    }
    private void sendMessage(String message) {
        String timestamp = ""+ System.currentTimeMillis();
        ///set up message data
        HashMap<String,Object> hashMap = new HashMap<>();
        hashMap.put("sender",""+mAuth.getUid());
        hashMap.put("message",""+message);
        hashMap.put("timestamp",""+timestamp);
        hashMap.put("type",""+"text");
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Groups");
        ref.child(groupId).child("Messages").child(timestamp)
                .setValue(hashMap)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        ///message sent
                        //clear message
                        MessageInputText.setText("");

                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        ///message sending failed
                        Toast.makeText(GroupChatActivity.this, ""+e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadGroupinfo() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Groups");
        ref.orderByChild("groupId").equalTo(groupId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for(DataSnapshot ds: snapshot.getChildren())
                        {
                            String groupTitle = ""+ds.child("groupTitle").getValue();
                            String timeStamp = ""+ds.child("timestamp").getValue();
                            String groupDescription = ""+ds.child("groupDescription").getValue();
                            String createdBy = ""+ds.child("createdBy").getValue();
                            NameGroup.setText(groupTitle);

                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
    }

}
//
//        currentGroupName = getIntent().getExtras().get("groupName").toString();
//        Toast.makeText(GroupChatActivity.this,currentGroupName, Toast.LENGTH_SHORT).show();
//
//
//
//        mAuth = FirebaseAuth.getInstance();
//        curentUserID = mAuth.getCurrentUser().getUid();
//        UserRef = FirebaseDatabase.getInstance().getReference().child("Users");
//        GroupNameRef = FirebaseDatabase.getInstance().getReference().child("Groups").child(currentGroupName);
//           IntializeFields();
//
//        GetUserInfo();
//
//        sendMessageButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                SaveMessageInfoToDatabase();
//                userMessageInput.setText("");
//                mScrollView.fullScroll(ScrollView.FOCUS_DOWN);
//            }
//        });
//
//
//    }
//
//
//    @Override
//    protected void onStart() {
//        super.onStart();
//        GroupNameRef.addChildEventListener(new ChildEventListener() {
//            @Override
//            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
//                if(snapshot.exists()){
//                    DisplayMessages(snapshot);
//                }
//            }
//
//            @Override
//            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
//
//                if(snapshot.exists()){
//                    DisplayMessages(snapshot);
//                }
//            }
//            @Override
//            public void onChildRemoved(@NonNull DataSnapshot snapshot) {
//
//            }
//
//            @Override
//            public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
//
//            }
//
//            @Override
//            public void onCancelled(@NonNull DatabaseError error) {
//
//            }
//        });
//    }
//
//
//    private void IntializeFields() {
//        mToolbar = (Toolbar) findViewById(group_chat_bar_layout);
//        setSupportActionBar(mToolbar);
//        getSupportActionBar().setTitle(currentGroupName);
//     sendMessageButton = (ImageButton) findViewById(send_message_button);
//        userMessageInput= (EditText) findViewById(input_group_message);
//        displayTextMessages = (TextView) findViewById(group_chat_text_display);
//         mScrollView = (ScrollView) findViewById(my_scroll_view);
//
//
//    }
//    private void GetUserInfo() {
//UserRef.child(curentUserID).addValueEventListener(new ValueEventListener() {
//    @Override
//    public void onDataChange(@NonNull DataSnapshot snapshot) {
//        if(snapshot.exists()){
//            curentUserName = snapshot.child("name").getValue().toString();
//        }
//    }
//
//    @Override
//    public void onCancelled(@NonNull DatabaseError error) {
//
//    }
//});
//    }
//    private void SaveMessageInfoToDatabase() {
//        String message = userMessageInput.getText().toString();
//        String messageKEY = GroupNameRef.push().getKey();
//        if(TextUtils.isEmpty(message)){
//            Toast.makeText(this, "Please write message first", Toast.LENGTH_SHORT).show();
//        }
//        else{
//            Calendar calForDate = Calendar.getInstance();
//            SimpleDateFormat curentDataFormat = new SimpleDateFormat("MMM dd, yyyy");
//            currentDate = curentDataFormat.format(calForDate.getTime());
//
//            Calendar calForTime = Calendar.getInstance();
//            SimpleDateFormat curentTimeFormat = new SimpleDateFormat("hh:mm a");
//            currentTime = curentTimeFormat.format(calForTime.getTime());
//            HashMap<String,Object> groupMessageKey = new HashMap<>();
//            GroupNameRef.updateChildren(groupMessageKey);
//            GroupMessageKeyRef = GroupNameRef.child(messageKEY);
//            HashMap<String,Object> messageInforMap = new HashMap<>();
//            messageInforMap.put("name",curentUserName);
//            messageInforMap.put("message",message);
//            messageInforMap.put("date",currentDate);
//            messageInforMap.put("time",currentTime);
//            GroupMessageKeyRef.updateChildren(messageInforMap);
//        }
//
//    }
//
//    private void DisplayMessages(DataSnapshot snapshot) {
//        Iterator iterator = snapshot.getChildren().iterator();
//        while (iterator.hasNext())
//        {
//            String chatDate = (String) ((DataSnapshot)iterator.next()).getValue();
//            String chatMessage = (String) ((DataSnapshot)iterator.next()).getValue();
//            String chatName = (String) ((DataSnapshot)iterator.next()).getValue();
//            String chatTime = (String) ((DataSnapshot)iterator.next()).getValue();
//            displayTextMessages.append(chatName + ":\n"+ chatMessage + "\n" + chatName +" "+chatDate+"\n\n\n");
//            mScrollView.fullScroll(ScrollView.FOCUS_DOWN);
//        }
//    }
//}