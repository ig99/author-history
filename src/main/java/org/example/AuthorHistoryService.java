package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class responsible for fetching author information and articles,
 * and building the author history array according to specifications.
 */
public class AuthorHistoryService {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    /**
     * Default constructor pointing to the production HackerRank API base URL.
     */
    public AuthorHistoryService() {
        this("https://jsonmock.hackerrank.com/api");
    }

    /**
     * Constructor allowing custom base URL (useful for local stub/mock server in tests).
     *
     * @param baseUrl the API base URL
     */
    public AuthorHistoryService(String baseUrl) {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper();
        this.baseUrl = baseUrl;
    }

    /**
     * Given an author name, fetches author information and all submitted articles
     * across all pages, compiling them into a history array.
     *
     * @param authorName the username of the author
     * @return List of strings representing the author history (about info + article/story titles)
     */
    public List<String> getAuthorHistory(String authorName) {
        List<String> history = new ArrayList<>();

        if (authorName == null || authorName.trim().isEmpty()) {
            return history;
        }

        // Task 2 & 3: Query author user info and add 'about' field if valid
        fetchAndAddAuthorAbout(authorName, history);

        // Task 4, 5, 6 & 7: Query author articles with pagination and add titles/story_titles
        fetchAndAddArticles(authorName, history);

        return history;
    }

    /**
     * Queries the author_users endpoint and adds the 'about' field to history if non-empty or non-null.
     */
    private void fetchAndAddAuthorAbout(String authorName, List<String> history) {
        String url = String.format("%s/article_users?username=%s", baseUrl, authorName);
        ApiResponse response = fetchApiResponse(url);

        if (response != null && response.getData() != null) {
            for (RecordItem item : response.getData()) {
                String about = item.getAbout();
                if (about != null && !about.trim().isEmpty()) {
                    history.add(about);
                    // Typically one user record per username, but handle first match
                    break;
                }
            }
        }
    }

    /**
     * Queries the articles endpoint, handles pagination based on total_pages,
     * and adds valid titles or story_titles to the history list.
     */
    private void fetchAndAddArticles(String authorName, List<String> history) {
        int currentPage = 1;
        int totalPages = 1;

        do {
            String url = String.format("%s/articles?author=%s&page=%d", baseUrl, authorName, currentPage);
            ApiResponse response = fetchApiResponse(url);

            if (response != null) {
                totalPages = response.getTotal_pages();
                if (response.getData() != null) {
                    for (RecordItem item : response.getData()) {
                        String titleToUse = determineArticleTitle(item);
                        if (titleToUse != null) {
                            history.add(titleToUse);
                        }
                    }
                }
            } else {
                break;
            }

            currentPage++;
        } while (currentPage <= totalPages);
    }

    /**
     * Determines the appropriate title for an article record:
     * 1. If title field is null or empty, use story_title.
     * 2. If both title and story_title fields are null or empty, ignore the record (returns null).
     */
    private String determineArticleTitle(RecordItem item) {
        String title = item.getTitle();
        if (title != null && !title.trim().isEmpty()) {
            return title;
        }

        String storyTitle = item.getStory_title();
        if (storyTitle != null && !storyTitle.trim().isEmpty()) {
            return storyTitle;
        }

        return null;
    }

    /**
     * Helper method to perform HTTP GET request and deserialize JSON response into ApiResponse.
     */
    private ApiResponse fetchApiResponse(String urlString) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(urlString))
                    .GET()
                    .build();

            HttpResponse<String> httpResponse = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (httpResponse.statusCode() == 200) {
                return objectMapper.readValue(httpResponse.body(), ApiResponse.class);
            }
        } catch (Exception e) {
            // Log or handle network/parsing exceptions
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Main method to execute getAuthorHistory for a given author (e.g., "olalonde")
     * and print the results.
     */
    public static void main(String[] args) {
        String authorName = (args.length > 0) ? args[0] : "panny";
        System.out.println("Fetching author history for: " + authorName);

        AuthorHistoryService service = new AuthorHistoryService();
        List<String> history = service.getAuthorHistory(authorName);

        System.out.println("\nAuthor History Result:");
        System.out.println(history);
    }
}

