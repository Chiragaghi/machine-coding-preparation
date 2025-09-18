import java.util.*;

/**
 * Driver class for the Tech Blog Search Engine
 * Provides comprehensive command-line interface
 */
public class TechBlogDriver {
    private TechBlogSearchEngine searchEngine;
    private Scanner scanner;
    
    public TechBlogDriver() {
        this.searchEngine = new TechBlogSearchEngine();
        this.scanner = new Scanner(System.in);
    }
    
    public void run() {
        System.out.println("=== Tech Blog Search Engine ===");
        System.out.println("Advanced search engine for tech blog content");
        System.out.println();
        showHelp();
        
        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) continue;
            
            String[] parts = input.split("\\s+");
            String command = parts[0].toLowerCase();
            
            try {
                switch (command) {
                    case "createcat":
                        handleCreateCategory(parts);
                        break;
                    case "deletecat":
                        handleDeleteCategory(parts);
                        break;
                    case "listcats":
                        handleListCategories();
                        break;
                    case "adddoc":
                        handleAddDocument(parts);
                        break;
                    case "updatedoc":
                        handleUpdateDocument(parts);
                        break;
                    case "removedoc":
                        handleRemoveDocument(parts);
                        break;
                    case "search":
                        handleSearch(parts);
                        break;
                    case "searchcat":
                        handleSearchInCategory(parts);
                        break;
                    case "listdocs":
                        handleListDocuments(parts);
                        break;
                    case "stats":
                        handleStats();
                        break;
                    case "help":
                        showHelp();
                        break;
                    case "exit":
                        System.out.println("Goodbye!");
                        return;
                    default:
                        System.out.println("Unknown command. Type 'help' for available commands.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }
    }
    
    // Category Management Commands
    
    private void handleCreateCategory(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: createcat <name> [description]");
            return;
        }
        
        String name = parts[1];
        String description = "";
        
        if (parts.length > 2) {
            StringBuilder descBuilder = new StringBuilder();
            for (int i = 2; i < parts.length; i++) {
                if (i > 2) descBuilder.append(" ");
                descBuilder.append(parts[i]);
            }
            description = descBuilder.toString();
        }
        
        boolean created = searchEngine.createCategory(name, description);
        if (created) {
            System.out.println("Category created: " + name);
        } else {
            System.out.println("Category already exists: " + name);
        }
    }
    
    private void handleDeleteCategory(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: deletecat <name>");
            return;
        }
        
        String name = parts[1];
        boolean deleted = searchEngine.deleteCategory(name);
        if (deleted) {
            System.out.println("Category deleted: " + name);
        } else {
            System.out.println("Category not found: " + name);
        }
    }
    
    private void handleListCategories() {
        List<Category> categories = searchEngine.getAllCategories();
        System.out.println("Categories (" + categories.size() + "):");
        if (categories.isEmpty()) {
            System.out.println("No categories found.");
        } else {
            for (Category category : categories) {
                System.out.println("- " + category.getName() + 
                    " (" + category.getDocumentCount() + " documents)");
                if (!category.getDescription().isEmpty()) {
                    System.out.println("  Description: " + category.getDescription());
                }
            }
        }
    }
    
    // Document Management Commands
    
    private void handleAddDocument(String[] parts) {
        if (parts.length < 3) {
            System.out.println("Usage: adddoc <title> <content> [categories]");
            return;
        }
        
        String title = parts[1];
        StringBuilder contentBuilder = new StringBuilder();
        Set<String> categories = new HashSet<>();
        
        // Find where content ends and categories begin
        int contentEndIndex = parts.length;
        for (int i = 2; i < parts.length; i++) {
            if (parts[i].contains(",")) {
                contentEndIndex = i;
                break;
            }
        }
        
        // Build content
        for (int i = 2; i < contentEndIndex; i++) {
            if (i > 2) contentBuilder.append(" ");
            contentBuilder.append(parts[i]);
        }
        String content = contentBuilder.toString();
        
        // Parse categories
        if (contentEndIndex < parts.length) {
            String[] categoryArray = parts[contentEndIndex].split(",");
            for (String category : categoryArray) {
                categories.add(category.trim());
            }
        }
        
        String docId = searchEngine.addDocument(title, content, categories);
        System.out.println("Document added with ID: " + docId);
    }
    
    private void handleUpdateDocument(String[] parts) {
        if (parts.length < 4) {
            System.out.println("Usage: updatedoc <id> <title> <content> [categories]");
            return;
        }
        
        String docId = parts[1];
        String title = parts[2];
        StringBuilder contentBuilder = new StringBuilder();
        Set<String> categories = new HashSet<>();
        
        // Find where content ends and categories begin
        int contentEndIndex = parts.length;
        for (int i = 3; i < parts.length; i++) {
            if (parts[i].contains(",")) {
                contentEndIndex = i;
                break;
            }
        }
        
        // Build content
        for (int i = 3; i < contentEndIndex; i++) {
            if (i > 3) contentBuilder.append(" ");
            contentBuilder.append(parts[i]);
        }
        String content = contentBuilder.toString();
        
        // Parse categories
        if (contentEndIndex < parts.length) {
            String[] categoryArray = parts[contentEndIndex].split(",");
            for (String category : categoryArray) {
                categories.add(category.trim());
            }
        }
        
        boolean updated = searchEngine.updateDocument(docId, title, content, categories);
        if (updated) {
            System.out.println("Document updated: " + docId);
        } else {
            System.out.println("Document not found: " + docId);
        }
    }
    
    private void handleRemoveDocument(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: removedoc <id>");
            return;
        }
        
        String docId = parts[1];
        boolean removed = searchEngine.removeDocument(docId);
        if (removed) {
            System.out.println("Document removed: " + docId);
        } else {
            System.out.println("Document not found: " + docId);
        }
    }
    
    // Search Commands
    
    private void handleSearch(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: search <query> [sort]");
            System.out.println("Sort options: relevance, frequency, lastupdated, createdat");
            return;
        }
        
        StringBuilder queryBuilder = new StringBuilder();
        String sortOption = "relevance";
        
        // Find where query ends and sort option begins
        int queryEndIndex = parts.length;
        for (int i = 1; i < parts.length; i++) {
            if (parts[i].equals("relevance") || parts[i].equals("frequency") || 
                parts[i].equals("lastupdated") || parts[i].equals("createdat")) {
                queryEndIndex = i;
                sortOption = parts[i];
                break;
            }
        }
        
        // Build query
        for (int i = 1; i < queryEndIndex; i++) {
            if (i > 1) queryBuilder.append(" ");
            queryBuilder.append(parts[i]);
        }
        
        String query = queryBuilder.toString();
        TechBlogSearchEngine.SortCriteria sortBy = parseSortCriteria(sortOption);
        
        List<SearchResult> results = searchEngine.search(query, sortBy);
        displaySearchResults(query, results, null);
    }
    
    private void handleSearchInCategory(String[] parts) {
        if (parts.length < 3) {
            System.out.println("Usage: searchcat <category> <query> [sort]");
            System.out.println("Sort options: relevance, frequency, lastupdated, createdat");
            return;
        }
        
        String category = parts[1];
        StringBuilder queryBuilder = new StringBuilder();
        String sortOption = "relevance";
        
        // Find where query ends and sort option begins
        int queryEndIndex = parts.length;
        for (int i = 2; i < parts.length; i++) {
            if (parts[i].equals("relevance") || parts[i].equals("frequency") || 
                parts[i].equals("lastupdated") || parts[i].equals("createdat")) {
                queryEndIndex = i;
                sortOption = parts[i];
                break;
            }
        }
        
        // Build query
        for (int i = 2; i < queryEndIndex; i++) {
            if (i > 2) queryBuilder.append(" ");
            queryBuilder.append(parts[i]);
        }
        
        String query = queryBuilder.toString();
        TechBlogSearchEngine.SortCriteria sortBy = parseSortCriteria(sortOption);
        
        List<SearchResult> results = searchEngine.search(query, category, sortBy);
        displaySearchResults(query, results, category);
    }
    
    private void handleListDocuments(String[] parts) {
        String category = null;
        if (parts.length > 1) {
            category = parts[1];
        }
        
        List<Document> documents;
        if (category != null) {
            Category cat = searchEngine.getCategory(category);
            if (cat == null) {
                System.out.println("Category not found: " + category);
                return;
            }
            documents = new ArrayList<>();
            for (String docId : cat.getDocumentIds()) {
                Document doc = searchEngine.getDocument(docId);
                if (doc != null) {
                    documents.add(doc);
                }
            }
        } else {
            documents = searchEngine.getAllDocuments();
        }
        
        System.out.println("Documents" + (category != null ? " in " + category : "") + 
            " (" + documents.size() + "):");
        if (documents.isEmpty()) {
            System.out.println("No documents found.");
        } else {
            for (Document doc : documents) {
                System.out.println("- " + doc.getId() + ": " + doc.getTitle());
                System.out.println("  Categories: " + doc.getCategories());
                System.out.println("  Created: " + new Date(doc.getCreatedAt()));
                System.out.println("  Updated: " + new Date(doc.getLastUpdatedAt()));
                System.out.println();
            }
        }
    }
    
    private void handleStats() {
        Map<String, Object> stats = searchEngine.getStatistics();
        System.out.println("=== Search Engine Statistics ===");
        System.out.println("Total Documents: " + stats.get("totalDocuments"));
        System.out.println("Total Categories: " + stats.get("totalCategories"));
        System.out.println("Total Words: " + stats.get("totalWords"));
        System.out.println("Average Words per Document: " + stats.get("averageWordsPerDocument"));
        
        @SuppressWarnings("unchecked")
        Map<String, Integer> categoryStats = (Map<String, Integer>) stats.get("categoryStats");
        System.out.println("\nCategory Statistics:");
        for (Map.Entry<String, Integer> entry : categoryStats.entrySet()) {
            System.out.println("- " + entry.getKey() + ": " + entry.getValue() + " documents");
        }
    }
    
    // Helper methods
    
    private void displaySearchResults(String query, List<SearchResult> results, String category) {
        String searchContext = category != null ? " in category '" + category + "'" : "";
        System.out.println("Search results for: \"" + query + "\"" + searchContext);
        
        if (results.isEmpty()) {
            System.out.println("No documents found.");
        } else {
            System.out.println("Found " + results.size() + " result(s):");
            for (int i = 0; i < results.size(); i++) {
                SearchResult result = results.get(i);
                Document doc = result.getDocument();
                System.out.println((i + 1) + ". " + doc.getTitle());
                System.out.println("   ID: " + doc.getId());
                System.out.println("   Content: " + doc.getContent().substring(0, Math.min(100, doc.getContent().length())) + 
                    (doc.getContent().length() > 100 ? "..." : ""));
                System.out.println("   Categories: " + doc.getCategories());
                System.out.println("   Relevance: " + String.format("%.4f", result.getRelevanceScore()) + 
                    ", Matches: " + result.getTotalMatches());
                System.out.println("   Updated: " + new Date(doc.getLastUpdatedAt()));
                System.out.println();
            }
        }
    }
    
    private TechBlogSearchEngine.SortCriteria parseSortCriteria(String sortOption) {
        switch (sortOption.toLowerCase()) {
            case "frequency":
                return TechBlogSearchEngine.SortCriteria.FREQUENCY;
            case "lastupdated":
                return TechBlogSearchEngine.SortCriteria.LAST_UPDATED;
            case "createdat":
                return TechBlogSearchEngine.SortCriteria.CREATED_AT;
            case "relevance":
            default:
                return TechBlogSearchEngine.SortCriteria.RELEVANCE;
        }
    }
    
    private void showHelp() {
        System.out.println("=== Available Commands ===");
        System.out.println();
        System.out.println("Category Management:");
        System.out.println("  createcat <name> [description] - Create a new category");
        System.out.println("  deletecat <name> - Delete a category");
        System.out.println("  listcats - List all categories");
        System.out.println();
        System.out.println("Document Management:");
        System.out.println("  adddoc <title> <content> [categories] - Add a document");
        System.out.println("  updatedoc <id> <title> <content> [categories] - Update a document");
        System.out.println("  removedoc <id> - Remove a document");
        System.out.println("  listdocs [category] - List documents (optionally in category)");
        System.out.println();
        System.out.println("Search Operations:");
        System.out.println("  search <query> [sort] - Search all documents");
        System.out.println("  searchcat <category> <query> [sort] - Search in specific category");
        System.out.println("  Sort options: relevance, frequency, lastupdated, createdat");
        System.out.println();
        System.out.println("Other:");
        System.out.println("  stats - Show search engine statistics");
        System.out.println("  help - Show this help");
        System.out.println("  exit - Exit program");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  createcat programming 'Programming tutorials and guides'");
        System.out.println("  adddoc 'Java Basics' 'Introduction to Java programming' programming,tech");
        System.out.println("  search 'machine learning' frequency");
        System.out.println("  searchcat programming 'algorithms' lastupdated");
    }
    
    public static void main(String[] args) {
        TechBlogDriver driver = new TechBlogDriver();
        driver.run();
    }
}
