package com.example.networkdemo.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.util.Consumer;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.networkdemo.R;
import com.example.networkdemo.data.Post;

public class PostsAdapter extends ListAdapter<PostData, PostsAdapter.ViewHolder> {

    @NonNull private final Consumer<Post> editListener;
    @NonNull private final Consumer<Post> deleteListener;

    public PostsAdapter(@NonNull Consumer<Post> editListener,
                        @NonNull Consumer<Post> deleteListener) {
        super(PostData.DIFF_CALLBACK);

        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        var itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_post, parent, false);
        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        var data = getItem(position);
        holder.bind(data.post, editListener, deleteListener);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView titleView;
        private final TextView idView;
        private final TextView countView;
        private final ImageView editButton;
        private final ImageView deleteButton;

        ViewHolder(View itemView) {
            super(itemView);

            titleView = itemView.findViewById(R.id.post_title);
            idView = itemView.findViewById(R.id.post_id);
            countView = itemView.findViewById(R.id.post_views_count);
            editButton = itemView.findViewById(R.id.edit_button);
            deleteButton = itemView.findViewById(R.id.delete_button);
        }

        void bind(@NonNull Post post,
                  @NonNull Consumer<Post> editListener,
                  @NonNull Consumer<Post> deleteListener) {
            var context = titleView.getContext();
            titleView.setText(post.getTitle());
            idView.setText(context.getString(R.string.post_id_text, post.getId()));
            countView.setText(context.getString(R.string.views_count_text, post.getViews()));
            editButton.setOnClickListener(v -> editListener.accept(post));
            deleteButton.setOnClickListener(v -> deleteListener.accept(post));
        }
    }
}
