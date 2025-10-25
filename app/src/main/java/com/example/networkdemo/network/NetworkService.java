package com.example.networkdemo.network;

import android.util.Range;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.WorkerThread;

import com.example.networkdemo.data.Post;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class NetworkService {
    private static final String BASE_URL = "http://10.0.2.2:3000";
    private static final Range<Integer> SUCCESS_CODES =
            Range.create(HttpURLConnection.HTTP_OK, 299);

    @WorkerThread
    @Nullable
    public ArrayList<Post> getPosts() throws IOException, JSONException {
        var url = new URL(BASE_URL + "/posts");
        var connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.connect();

        var responseBody = checkResponse(connection);
        connection.disconnect();

        return parsePosts(responseBody);
    }

    @NonNull
    public String createPost(@NonNull Post post) throws IOException {
        var url = new URL(BASE_URL + "/posts");
        var connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
        connection.setDoOutput(true); // bodyを送信するために必要
        connection.connect();

        var json = post.toJson();
        sendRequestBody(connection, json);

        var responseBody = checkResponse(connection);
        connection.disconnect();

        return responseBody;
    }

    @NonNull
    public String editPost(@NonNull Post post) throws IOException {
        var url = new URL(BASE_URL + "/posts/" + post.getId());
        var connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("PUT");
        connection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
        connection.setDoOutput(true); // bodyを送信するために必要
        connection.connect();

        var json = post.toJson();
        sendRequestBody(connection, json);

        var responseBody = checkResponse(connection);
        connection.disconnect();

        return responseBody;
    }

    @NonNull
    public String deletePost(@NonNull Post post) throws IOException {
        var url = new URL(BASE_URL + "/posts/" + post.getId());
        var connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("DELETE");
        connection.connect();

        var responseBody = checkResponse(connection);
        connection.disconnect();

        return responseBody;
    }

    private void sendRequestBody(@NonNull HttpURLConnection connection,
                                 @NonNull String json) throws IOException {
        try (var os = connection.getOutputStream();
             var osw = new OutputStreamWriter(os)
        ) {
            osw.write(json);
            osw.flush();
        }
    }

    @NonNull
    private String checkResponse(@NonNull HttpURLConnection connection) throws IOException {
        int responseCode = connection.getResponseCode();

        String responseBody;
        if (SUCCESS_CODES.contains(responseCode)) {
            try (var in = connection.getInputStream()) {
                responseBody = readResponse(in);
            }
        } else {
            throw new IOException("HTTP error code: " + responseCode);
        }
        return responseBody;
    }

    @NonNull
    private String readResponse(InputStream in) throws IOException {
        try (var reader = new InputStreamReader(in);
             var bufferedReader = new BufferedReader(reader)
        ) {
            var sb = new StringBuilder();
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        }
    }

    @NonNull
    private ArrayList<Post> parsePosts(String body) throws JSONException {
        var jsonArray = new JSONArray(body);
        var size = jsonArray.length();
        var posts = new ArrayList<Post>(size);

        for (int i = 0; i < size; i++) {
            var obj = jsonArray.getJSONObject(i);
            var id = obj.getString("id");
            var title = obj.getString("title");
            var views = obj.getInt("views");
            var post = new Post(id, title, views);
            posts.add(post);
        }

        return posts;
    }
}
