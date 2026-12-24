package org.example;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Represents individual record items inside the data array of API responses.
 * Contains fields for both article records and author user records.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecordItem {
    // User record fields
    private String about;
    private String username;

    // Article record fields
    private String title;
    private String story_title;
    private String author;

    public String getAbout() {
        return about;
    }

    public void setAbout(String about) {
        this.about = about;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getStory_title() {
        return story_title;
    }

    public void setStory_title(String story_title) {
        this.story_title = story_title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }
}
