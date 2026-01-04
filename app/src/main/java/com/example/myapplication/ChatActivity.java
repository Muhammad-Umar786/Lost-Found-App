package com.example.myapplication;

import android.app.Activity;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.myapplication.data.DBHelper;
import com.example.myapplication.model.Message;

import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends Activity {

    private LinearLayout messagesContainer;
    private EditText etMessage;
    private Button btnSend;
    private DBHelper db;
    private long itemId = -1;
    private long fromUser = -1;
    private long toUser = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        db = new DBHelper(this);

        if (getIntent() != null) {
            itemId = getIntent().getLongExtra("item_id", -1);
            fromUser = getIntent().getLongExtra("from_user", -1);
            toUser = getIntent().getLongExtra("to_user", -1);
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int padding = (int)(16 * getResources().getDisplayMetrics().density);
        root.setPadding(padding,padding,padding,padding);
        root.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        messagesContainer = new LinearLayout(this);
        messagesContainer.setOrientation(LinearLayout.VERTICAL);

        ScrollView sv = new ScrollView(this);
        sv.addView(messagesContainer);
        root.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        etMessage = new EditText(this);
        root.addView(etMessage, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        btnSend = new Button(this);
        btnSend.setText("Send");
        root.addView(btnSend);

        setContentView(root);

        loadMessages();

        btnSend.setOnClickListener(v -> {
            String text = etMessage.getText().toString().trim();
            if (text.length() == 0) return;
            if (fromUser == -1) {
                Toast.makeText(this, "You must be logged in to send messages", Toast.LENGTH_SHORT).show();
                return;
            }
            Message m = new Message();
            m.setFromId(fromUser);
            m.setToId(toUser);
            m.setItemId(itemId);
            m.setBody(text);
            m.setTime(System.currentTimeMillis());
            long id = saveMessageToDb(m);
            if (id > 0) {
                etMessage.setText("");
                loadMessages();
            } else {
                Toast.makeText(this, "Failed to send", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private long saveMessageToDb(Message m) {
        SQLiteDatabase sqlDb = db.getWritableDatabase();
        android.content.ContentValues cv = new android.content.ContentValues();
        cv.put("from_id", m.getFromId());
        cv.put("to_id", m.getToId());
        cv.put("item_id", m.getItemId());
        cv.put("body", m.getBody());
        cv.put("time", m.getTime());
        long id = sqlDb.insert("messages", null, cv);
        sqlDb.close();
        return id;
    }

    private List<Message> loadMessagesFromDb(long itemId) {
        List<Message> list = new ArrayList<>();
        SQLiteDatabase sqlDb = db.getReadableDatabase();
        Cursor c = sqlDb.query("messages", null, "item_id=?", new String[]{String.valueOf(itemId)}, null, null, "time ASC");
        if (c != null) {
            while (c.moveToNext()) {
                Message m = new Message();
                m.setId(c.getLong(c.getColumnIndexOrThrow("id")));
                m.setFromId(c.getLong(c.getColumnIndexOrThrow("from_id")));
                m.setToId(c.getLong(c.getColumnIndexOrThrow("to_id")));
                m.setItemId(c.getLong(c.getColumnIndexOrThrow("item_id")));
                m.setBody(c.getString(c.getColumnIndexOrThrow("body")));
                m.setTime(c.getLong(c.getColumnIndexOrThrow("time")));
                list.add(m);
            }
            c.close();
        }
        sqlDb.close();
        return list;
    }

    private void loadMessages() {
        messagesContainer.removeAllViews();
        if (itemId != -1) {
            List<Message> got = loadMessagesFromDb(itemId);
            if (got != null) {
                for (Message m : got) {
                    TextView t = new TextView(this);
                    t.setText((m.getFromId()==fromUser?"You: ":"Them: ") + m.getBody());
                    t.setPadding(0,6,0,6);
                    messagesContainer.addView(t);
                }
            }
        }
    }
}
