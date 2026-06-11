package com.example.aolmobileprogramming;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Date;
import java.util.Locale;

public class LookThreadActivity extends AppCompatActivity {

    private Post currentPost;
    private String replyImageUri = null;

    private LinearLayout layoutThreadReplies;
    private EditText editNewReply;

    private Button btnAddReply;
    private Button btnDiscontinue;
    private Button btnAddImage;

    private static final int PICK_IMAGE = 200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_look_thread);

        TextView txtTopic = findViewById(R.id.txtTopic);
        TextView txtDescription = findViewById(R.id.txtDescription);

        layoutThreadReplies = findViewById(R.id.layoutThreadReplies);
        editNewReply = findViewById(R.id.editNewReply);

        btnAddReply = findViewById(R.id.btnAddReply);
        btnDiscontinue = findViewById(R.id.btnDiscontinue);
        btnAddImage = findViewById(R.id.btnAddImageReply);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        String postId = getIntent().getStringExtra("postId");

        if (postId == null) {
            Toast.makeText(this, "Post not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        for (Post p : MainActivity.getPostList()) {
            if (p.id.equals(postId)) {
                currentPost = p;
                break;
            }
        }

        if (currentPost == null) {
            Toast.makeText(this, "Post not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtTopic.setText(currentPost.topic);
        txtDescription.setText(currentPost.description);

        // ================= MAIN POST IMAGE =================
        if (currentPost.imageUri != null &&
                !currentPost.imageUri.isEmpty()) {

            ImageView img = new ImageView(this);

            img.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    500
            ));

            ImageUtil.load(
                    img,
                    currentPost.imageUri
            );

            layoutThreadReplies.addView(img);
        }

        // ================= LOAD REPLIES =================
        for (ThreadReply r : currentPost.getReplies()) {
            addReplyToUI(r);
        }

        // ================= PICK IMAGE =================
        btnAddImage.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("image/*");
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(i, PICK_IMAGE);
        });

        // ================= ADD REPLY =================
        btnAddReply.setOnClickListener(v -> {

            String text = editNewReply.getText().toString().trim();

            if (text.isEmpty() && replyImageUri == null) {
                Toast.makeText(this, "Add text or image", Toast.LENGTH_SHORT).show();
                return;
            }

            ThreadReply reply = new ThreadReply(
                    text.isEmpty() ? null : text,
                    replyImageUri
            );

            replyImageUri = null;

            currentPost.addReply(reply);
            addReplyToUI(reply);

            editNewReply.setText("");
        });

        // ================= DISCONTINUE =================
        btnDiscontinue.setOnClickListener(v -> {
            currentPost.discontinue();

            btnAddReply.setEnabled(false);
            btnDiscontinue.setEnabled(false);
            editNewReply.setEnabled(false);
        });
    }

    // ================= ADD REPLY UI =================
    private void addReplyToUI(ThreadReply reply) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20, 20, 20, 20);

        TextView txt = new TextView(this);
        txt.setText(reply.getUpdateText() != null ? reply.getUpdateText() : "");
        card.addView(txt);

        if (reply.getImageUri() != null) {
            ImageView img = new ImageView(this);
            img.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    500
            ));

            ImageUtil.load(img, reply.getImageUri());
            card.addView(img);
        }

        TextView time = new TextView(this);
        time.setText(new java.text.SimpleDateFormat(
                "dd MMM HH:mm",
                Locale.getDefault()
        ).format(new Date(reply.getTimestamp())));

        card.addView(time);

        layoutThreadReplies.addView(card);
    }

    // ================= SAFE IMAGE LOADER =================
    // ONLY CHANGES SHOWN FULL FILE CORE PART

    /*private void loadImage(ImageView imageView, String uriString) {
        try {
            if (uriString == null || uriString.isEmpty()) return;

            Uri uri = Uri.parse(uriString);

            imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            imageView.setImageURI(uri);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }*/

    // ================= IMAGE PICK RESULT =================
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null) {

            replyImageUri = data.getData() != null
                    ? data.getData().toString()
                    : null;

            Toast.makeText(this,
                    "Image selected",
                    Toast.LENGTH_SHORT).show();
        }
    }
}