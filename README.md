# Author History

A Java 17 application that queries HackerRank mock APIs (`article_users` and `articles`) to retrieve author details and paginated article histories, combining them into a formatted list.

---

## Features & Implementation
- **Author Information Querying**: Fetches author data from `/api/article_users` and appends the `about` field (if present and non-empty) to the history.
- **Article Pagination & Querying**: Queries `/api/articles` across all pages (`total_pages`) to retrieve article records.
- **Title Fallback Logic**:
  - Uses `title` if present and non-empty.
  - Fallbacks to `story_title` if `title` is null or empty.
  - Ignores the record if both `title` and `story_title` are null or empty.
- **Modular Design**: `getAuthorHistory` is broken down into clean, well-documented helper functions (`fetchAndAddAuthorAbout`, `fetchAndAddArticles`, `determineArticleTitle`, `fetchApiResponse`).

---

## Local Setup & Execution

### Prerequisites
- **Java 17** (or higher)
- **Maven 3.x**

### Building and Testing
1. Clone or open the repository in your terminal.
2. Run unit tests with Maven:
   ```bash
   mvn clean test
   ```
   *Note: Unit tests spin up a local embedded HTTP stub server using JUnit 5 and sample JSON response files (`src/test/users-olalonde.json` and `src/test/articles-olalonde.json`).*

### Running the Application
You can run the application using the included `main` method (defaults to author `olalonde`):
```bash
mvn exec:java -Dexec.mainClass="org.example.AuthorHistoryService"
```
Or with a specific author argument:
```bash
mvn exec:java -Dexec.mainClass="org.example.AuthorHistoryService" -Dexec.args="someauthor"
```

---

## AI Tools Used
- **Cline** (AI assistant coding agent running inside VS Code)
- **Gemini & Claude** (Used during planning and preparation phases)

---

## Known Limitations
- **Network Dependency**: When running against the live HackerHistory API (`https://jsonmock.hackerrank.com/api`), network connectivity and API uptime are required.
- **Rate Limiting**: Public mock APIs may have rate limits or availability constraints if queried extensively in quick succession.
