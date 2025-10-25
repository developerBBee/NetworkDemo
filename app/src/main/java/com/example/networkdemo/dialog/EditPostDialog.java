package com.example.networkdemo.dialog;

import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.util.Consumer;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentActivity;

import com.example.networkdemo.R;
import com.example.networkdemo.data.Post;

import java.util.Objects;
import java.util.Optional;

public class EditPostDialog extends DialogFragment {

    private static final String TAG = EditPostDialog.class.getSimpleName();
    private static final String REQUEST_KEY = "EditPostDialogRequest";
    private static final String RESULT_KEY = "EditPostDialogResult";
    private static final String ARG_POST_KEY = "EditPostDialogArgPost";

    public static void show(@NonNull FragmentActivity activity,
                            @NonNull Post post,
                            @NonNull Consumer<Post> resultListener) {
        var fragmentManager = activity.getSupportFragmentManager();
        var dialog = new EditPostDialog();
        var args = new Bundle();
        args.putSerializable(ARG_POST_KEY, post);
        dialog.setArguments(args);
        dialog.show(fragmentManager, TAG);

        fragmentManager.setFragmentResultListener(REQUEST_KEY, activity, (key, bundle) -> {
            var resultPost = (Post) bundle.getSerializable(RESULT_KEY);
            if (resultPost != null) {
                resultListener.accept(resultPost);
            }
        });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_edit_post, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // dp -> px 変換
        var sizeDp = 400f;
        var px = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                sizeDp,
                getResources().getDisplayMetrics()
        );

        Optional.ofNullable(getDialog()).flatMap(dialog ->
                Optional.ofNullable(dialog.getWindow())).ifPresent(window -> {
            var params = window.getAttributes();
            params.width = px;
            params.height = px;
            window.setAttributes(params);
        });

        var origPost = Optional.ofNullable(getArguments())
                .map(arg -> (Post) arg.getSerializable(ARG_POST_KEY))
                .orElse(null);

        if (origPost == null || origPost.getId() == null) {
            Log.w(TAG, "Arguments are missing");
            return;
        }

        EditText titleEdit = view.findViewById(R.id.edit_title_edit);
        titleEdit.setText(origPost.getTitle());

        Button createPostButton = view.findViewById(R.id.edit_post_button);
        createPostButton.setOnClickListener(v -> {
            var title = titleEdit.getText().toString();
            if (title.isEmpty()) {
                Log.w(TAG, "Title is empty");
                return;
            }

            var post = new Post(origPost.getId(), title, origPost.getViews());
            var bundle = new Bundle();
            bundle.putSerializable(RESULT_KEY, post);
            getParentFragmentManager().setFragmentResult(REQUEST_KEY, bundle);
            dismiss();
        });
    }
}
