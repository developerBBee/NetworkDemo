package com.example.networkdemo;

import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.networkdemo.adapter.PostData;
import com.example.networkdemo.adapter.PostsAdapter;
import com.example.networkdemo.data.Post;
import com.example.networkdemo.dialog.EditPostDialog;
import com.example.networkdemo.dialog.CreatePostDialog;
import com.example.networkdemo.network.NetworkService;

import org.json.JSONException;

import java.io.IOException;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = MainActivity.class.getSimpleName();

    private final NetworkService networkService = new NetworkService();
    private final PostsAdapter adapter = new PostsAdapter(
            /* editListener = */ this::showEditPostDialog,
            /* deleteListener = */ this::deletePost
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setAdapter(adapter);

        var getButton = findViewById(R.id.get_button);
        getButton.setOnClickListener(v -> getPosts());

        var addButton = findViewById(R.id.add_button);
        addButton.setOnClickListener(v -> showCreatePostDialog());
    }

    private void showCreatePostDialog() {
        CreatePostDialog.show(this, this::addPost);
    }

    private void showEditPostDialog(@NonNull Post post) {
        EditPostDialog.show(this, post, this::editPost);
    }

    private void getPosts() {
        new Thread(() -> {
            try {
                var posts = networkService.getPosts();
                Log.i(TAG, "posts = " + posts);
                if (posts == null) return;
                runOnUiThread(() -> adapter.submitList(PostData.from(posts)));
            } catch (IOException | JSONException e) {
                Log.e(TAG, "Error fetching posts", e);
            }
        }).start();
    }

    private void addPost(Post post) {
        new Thread(() -> {
            try {
                var responseBody = networkService.createPost(post);
                Log.i(TAG, "responseBody = " + responseBody);
                // 追加後に再取得
                getPosts();
            } catch (IOException e) {
                Log.e(TAG, "Error creating post : " + post, e);
            }
        }).start();
    }

    private void editPost(Post post) {
        new Thread(() -> {
            try {
                var responseBody = networkService.editPost(post);
                Log.i(TAG, "responseBody = " + responseBody);
                // 変更後に再取得
                getPosts();
            } catch (IOException e) {
                Log.e(TAG, "Error creating post : " + post, e);
            }
        }).start();
    }

    private void deletePost(Post post) {
        new Thread(() -> {
            try {
                var responseBody = networkService.deletePost(post);
                Log.i(TAG, "responseBody = " + responseBody);
                // 削除後に再取得
                getPosts();
            } catch (IOException e) {
                Log.e(TAG, "Error deleting post : " + post, e);
            }
        }).start();
    }
}
