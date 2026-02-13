package com.exemple;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public class CommentExtractor {
    private static final String USER_AGENT = "RedditCommentExtractor/1.0";
    private static final int TIMEOUT = 10000;
    private static final int MAX_COMMENTS = 100;

    public List<CommentReddit> extractComments(String redditUrl) throws ExceptionReddit {
        try {
            String jsonUrl = buildJsonUrl(redditUrl);  
            String jsonResponse = fetchJsonResponse(jsonUrl);  
            return parseComments(jsonResponse);  
        } catch (ExceptionReddit e) {
            throw e;  
        } catch (Exception e) {
            throw new ExceptionReddit("Error extracting comments: " + e.getMessage());
        }
    }

    private String buildJsonUrl(String redditUrl) throws ExceptionReddit {
        try {
            String cleanUrl = redditUrl.split("\\?")[0].split("#")[0];
            
            if (!cleanUrl.matches(".*reddit\\.com/r/.*/comments/.*")) {
                throw new ExceptionReddit("Invalid Reddit URL: The URL must point to a Reddit post");
            }

            String postId = cleanUrl.substring(cleanUrl.indexOf("comments/") + 9).split("/")[0];
            return "https://www.reddit.com/comments/" + postId + ".json?limit=" + MAX_COMMENTS;
        } catch (Exception e) {
            throw new ExceptionReddit("Failed to parse Reddit URL: " + e.getMessage());
        }
    }

    private String fetchJsonResponse(String jsonUrl) throws ExceptionReddit {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(jsonUrl);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", USER_AGENT);
            conn.setConnectTimeout(TIMEOUT); 
            conn.setReadTimeout(TIMEOUT);  

            int responseCode = conn.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                throw new ExceptionReddit("HTTP error: " + responseCode);
            }

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();
            return response.toString();
        } catch (Exception e) {
            throw new ExceptionReddit("Connection error: " + e.getMessage());
        } finally {
            if (conn != null) conn.disconnect(); 
        }
    }

    private List<CommentReddit> parseComments(String jsonResponse) throws ExceptionReddit {
        List<CommentReddit> comments = new ArrayList<>();
        try {
            JSONArray jsonArray = new JSONArray(jsonResponse);

            if (jsonArray.length() < 2) {
                throw new ExceptionReddit("No comments found in the response");
            }

            JSONArray commentArray = jsonArray.getJSONObject(1).getJSONObject("data").getJSONArray("children");

            for (int i = 0; i < commentArray.length() && i < MAX_COMMENTS; i++) {
                JSONObject commentData = commentArray.getJSONObject(i).getJSONObject("data");
                if (commentData.has("body") && !commentData.isNull("body")) {
                    comments.add(new CommentReddit(
                        commentData.getString("author"),  
                        commentData.getInt("score"),  
                        commentData.getString("body"),  
                        commentData.optString("link_title", ""),  
                        commentData.optString("subreddit", "")  
                    ));
                }
            }

            if (comments.isEmpty()) throw new ExceptionReddit("No valid comments found");

            return comments;
        } catch (Exception e) {
            throw new ExceptionReddit("Error parsing JSON response: " + e.getMessage());
        }
    }
}
