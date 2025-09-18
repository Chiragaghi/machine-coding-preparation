import java.util.*;

/**
 * Driver class for the Search Engine System
 * Provides command-line interface for testing
 */
public class SearchEngineDriver {
    private SearchEngine searchEngine;
    private Scanner scanner;
    
    public SearchEngineDriver() {
        this.searchEngine = new SearchEngine();
        this.scanner = new Scanner(System.in);
    }
    
    public void run() {
        System.out.println("=== Search Engine System ===");
        System.out.println("Commands:");
        System.out.println("1. add <content> [tags] - Add document");
        System.out.println("2. addid <id> <content> [tags] - Add document with ID");
        System.out.println("3. remove <id> - Remove document");
        System.out.println("4. search <query> - Search by words");
        System.out.println("5. searchtags <tag1,tag2,...> - Search by tags");
        System.out.println("6. searchboth <query> <tag1,tag2,...> - Search by words and tags");
        System.out.println("7. list - List all documents");
        System.out.println("8. stats - Show statistics");
        System.out.println("9. help - Show this help");
        System.out.println("10. exit - Exit program");
        System.out.println();
        
        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) continue;
            
            String[] parts = input.split("\\s+");
            String command = parts[0].toLowerCase();
            
            try {
                switch (command) {
                    case "add":
                        handleAdd(parts);
                        break;
                    case "addid":
                        handleAddWithId(parts);
                        break;
                    case "remove":
                        handleRemove(parts);
                        break;
                    case "search":
                        handleSearch(parts);
                        break;
                    case "searchtags":
                        handleSearchTags(parts);
                        break;
                    case "searchboth":
                        handleSearchBoth(parts);
                        break;
                    case "list":
                        handleList();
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
    
    private void handleAdd(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: add <content> [tags]");
            return;
        }
        
        // Reconstruct content from all parts except the first (command) and last (tags)
        StringBuilder contentBuilder = new StringBuilder();
        Set<String> tags = new HashSet<>();
        
        // Check if last part contains commas (tags)
        String lastPart = parts[parts.length - 1];
        boolean hasTags = lastPart.contains(",");
        
        if (hasTags) {
            // Last part is tags, everything else is content
            for (int i = 1; i < parts.length - 1; i++) {
                if (i > 1) contentBuilder.append(" ");
                contentBuilder.append(parts[i]);
            }
            
            String[] tagArray = lastPart.split(",");
            for (String tag : tagArray) {
                tags.add(tag.trim());
            }
        } else {
            // No tags, everything after command is content
            for (int i = 1; i < parts.length; i++) {
                if (i > 1) contentBuilder.append(" ");
                contentBuilder.append(parts[i]);
            }
        }
        
        String content = contentBuilder.toString();
        String docId = searchEngine.addDocument(content, tags);
        System.out.println("Document added with ID: " + docId);
    }
    
    private void handleAddWithId(String[] parts) {
        if (parts.length < 3) {
            System.out.println("Usage: addid <id> <content> [tags]");
            return;
        }
        
        String docId = parts[1];
        String content = parts[2];
        Set<String> tags = new HashSet<>();
        
        if (parts.length > 3) {
            String[] tagArray = parts[3].split(",");
            for (String tag : tagArray) {
                tags.add(tag.trim());
            }
        }
        
        searchEngine.addDocument(docId, content, tags);
        System.out.println("Document added with ID: " + docId);
    }
    
    private void handleRemove(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: remove <id>");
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
    
    private void handleSearch(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: search <query>");
            return;
        }
        
        // Reconstruct query from all parts except the first (command)
        StringBuilder queryBuilder = new StringBuilder();
        for (int i = 1; i < parts.length; i++) {
            if (i > 1) queryBuilder.append(" ");
            queryBuilder.append(parts[i]);
        }
        
        String query = queryBuilder.toString();
        List<Document> results = searchEngine.search(query);
        
        System.out.println("Search results for: \"" + query + "\"");
        if (results.isEmpty()) {
            System.out.println("No documents found.");
        } else {
            System.out.println("Found " + results.size() + " document(s):");
            for (int i = 0; i < results.size(); i++) {
                Document doc = results.get(i);
                System.out.println((i + 1) + ". ID: " + doc.getId());
                System.out.println("   Content: " + doc.getContent());
                System.out.println("   Tags: " + doc.getTags());
                System.out.println();
            }
        }
    }
    
    private void handleSearchTags(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: searchtags <tag1,tag2,...>");
            return;
        }
        
        String[] tagArray = parts[1].split(",");
        Set<String> tags = new HashSet<>();
        for (String tag : tagArray) {
            tags.add(tag.trim());
        }
        
        List<Document> results = searchEngine.searchByTags(tags);
        
        System.out.println("Search results for tags: " + tags);
        if (results.isEmpty()) {
            System.out.println("No documents found.");
        } else {
            System.out.println("Found " + results.size() + " document(s):");
            for (int i = 0; i < results.size(); i++) {
                Document doc = results.get(i);
                System.out.println((i + 1) + ". ID: " + doc.getId());
                System.out.println("   Content: " + doc.getContent());
                System.out.println("   Tags: " + doc.getTags());
                System.out.println();
            }
        }
    }
    
    private void handleSearchBoth(String[] parts) {
        if (parts.length < 3) {
            System.out.println("Usage: searchboth <query> <tag1,tag2,...>");
            return;
        }
        
        String query = parts[1];
        String[] tagArray = parts[2].split(",");
        Set<String> tags = new HashSet<>();
        for (String tag : tagArray) {
            tags.add(tag.trim());
        }
        
        List<Document> results = searchEngine.searchWithTags(query, tags);
        
        System.out.println("Search results for: \"" + query + "\" with tags: " + tags);
        if (results.isEmpty()) {
            System.out.println("No documents found.");
        } else {
            System.out.println("Found " + results.size() + " document(s):");
            for (int i = 0; i < results.size(); i++) {
                Document doc = results.get(i);
                System.out.println((i + 1) + ". ID: " + doc.getId());
                System.out.println("   Content: " + doc.getContent());
                System.out.println("   Tags: " + doc.getTags());
                System.out.println();
            }
        }
    }
    
    private void handleList() {
        List<Document> documents = searchEngine.getAllDocuments();
        System.out.println("All documents (" + documents.size() + "):");
        if (documents.isEmpty()) {
            System.out.println("No documents found.");
        } else {
            for (int i = 0; i < documents.size(); i++) {
                Document doc = documents.get(i);
                System.out.println((i + 1) + ". ID: " + doc.getId());
                System.out.println("   Content: " + doc.getContent());
                System.out.println("   Tags: " + doc.getTags());
                System.out.println();
            }
        }
    }
    
    private void handleStats() {
        Map<String, Object> stats = searchEngine.getStatistics();
        System.out.println("Search Engine Statistics:");
        System.out.println("Total Documents: " + stats.get("totalDocuments"));
        System.out.println("Total Words: " + stats.get("totalWords"));
        System.out.println("Total Tags: " + stats.get("totalTags"));
        System.out.println("Average Words per Document: " + stats.get("averageWordsPerDocument"));
        System.out.println("All Tags: " + searchEngine.getAllTags());
    }
    
    private void showHelp() {
        System.out.println("=== Search Engine Commands ===");
        System.out.println("1. add <content> [tags] - Add document with auto-generated ID");
        System.out.println("2. addid <id> <content> [tags] - Add document with specific ID");
        System.out.println("3. remove <id> - Remove document by ID");
        System.out.println("4. search <query> - Search documents containing all words in query");
        System.out.println("5. searchtags <tag1,tag2,...> - Search documents by tags");
        System.out.println("6. searchboth <query> <tag1,tag2,...> - Search by words AND tags");
        System.out.println("7. list - List all documents");
        System.out.println("8. stats - Show search engine statistics");
        System.out.println("9. help - Show this help");
        System.out.println("10. exit - Exit program");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  add 'Java programming tutorial' tech,programming");
        System.out.println("  addid 'doc1' 'Machine learning basics' ai,tech");
        System.out.println("  search 'Java programming'");
        System.out.println("  searchtags 'tech,programming'");
        System.out.println("  searchboth 'Java' 'tech'");
    }
    
    public static void main(String[] args) {
        SearchEngineDriver driver = new SearchEngineDriver();
        driver.run();
    }
}
