package com.example.networkdemo.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.Serializable;
import java.util.Locale;
import java.util.Objects;

public class Post implements Serializable {
    private static final String JSON_FORMAT = "{\"id\":\"%s\",\"title\":\"%s\",\"views\":%d}";
    private static final String NO_ID_JSON_FORMAT = "{\"title\":\"%s\",\"views\":%d}";
    @Nullable
    private final String id;
    @NonNull
    private final String title;
    private final int views;

    public Post(@NonNull String id, @NonNull String title, int views) {
        this.id = id;
        this.title = title;
        this.views = views;
    }

    public Post(@NonNull String title, int views) {
        this.id = null;
        this.title = title;
        this.views = views;
    }

    @Nullable
    public String getId() {
        return id;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    public int getViews() {
        return views;
    }

    public Post updateTitle(@NonNull String newTitle) {
        return new Post(Objects.requireNonNull(id), newTitle, views);
    }

    public String toJson() {
        if (id == null) {
            return String.format(Locale.JAPAN, NO_ID_JSON_FORMAT, title, views);
        } else {
            return String.format(Locale.JAPAN, JSON_FORMAT, id, title, views);
        }
    }

    @NonNull
    @Override
    public String toString() {
        return "Post{" +
                "id=" + id +
                ", title=" + title +
                ", views=" + views +
                "}";
    }
}
