package com.example.networkdemo.adapter;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;

import com.example.networkdemo.data.Post;

import java.util.List;
import java.util.stream.Collectors;

public class PostData {
    public static final DiffUtil.ItemCallback<PostData> DIFF_CALLBACK = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull PostData oldItem, @NonNull PostData newItem) {
            return false;
        }

        @Override
        public boolean areContentsTheSame(@NonNull PostData oldItem, @NonNull PostData newItem) {
            return false;
        }
    };

    @NonNull
    public final Post post;
    public final boolean isChecked;

    public PostData(@NonNull Post post) {
        this.post = post;
        this.isChecked = false;
    }

    private PostData(@NonNull Post post, boolean isChecked) {
        this.post = post;
        this.isChecked = isChecked;
    }

    @NonNull
    public static List<PostData> from(@NonNull List<Post> posts) {
        return posts.stream().map(PostData::new).collect(Collectors.toList());
    }

    PostData setChecked(boolean isChecked) {
        return new PostData(post, isChecked);
    }
}
