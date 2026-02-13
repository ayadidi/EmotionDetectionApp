package com.exemple;

public class CommentReddit {
    private String author;
    private int score;
    private String body;
    private String title;
    private String subreddit;

    public CommentReddit(String author, int score, String body, String title, String subreddit) {
        this.author = author;
        this.score = score;
        this.body = body;
        this.title = title;
        this.subreddit = subreddit;
    }

    public String getAuthor() {
        return author;
    }

    public int getScore() {
        return score;
    }

    public String getBody() {
        return body;
    }

    public String getTitle() {
        return title;
    }

    public String getSubreddit() {
        return subreddit;
    }
}
