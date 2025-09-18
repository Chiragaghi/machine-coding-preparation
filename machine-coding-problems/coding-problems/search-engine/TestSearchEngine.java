import java.util.*;

/**
 * Test class to demonstrate the Search Engine functionality
 */
public class TestSearchEngine {
    public static void main(String[] args) {
        SearchEngine searchEngine = new SearchEngine();
        
        System.out.println("=== Search Engine Test ===\n");
        
        // Add documents
        System.out.println("Adding documents...");
        String doc1 = searchEngine.addDocument("Java programming tutorial for beginners", 
            new HashSet<>(Arrays.asList("tech", "programming", "java")));
        String doc2 = searchEngine.addDocument("Machine learning algorithms and data science", 
            new HashSet<>(Arrays.asList("ai", "tech", "ml")));
        String doc3 = searchEngine.addDocument("Data structures and algorithms in Python", 
            new HashSet<>(Arrays.asList("programming", "cs", "python")));
        String doc4 = searchEngine.addDocument("Web development with JavaScript and React", 
            new HashSet<>(Arrays.asList("web", "programming", "javascript")));
        
        System.out.println("Added documents: " + doc1 + ", " + doc2 + ", " + doc3 + ", " + doc4);
        System.out.println();
        
        // Test word-based search
        System.out.println("=== Word-based Search ===");
        testSearch(searchEngine, "Java programming");
        testSearch(searchEngine, "algorithms");
        testSearch(searchEngine, "machine learning");
        testSearch(searchEngine, "web development");
        
        // Test tag-based search
        System.out.println("=== Tag-based Search ===");
        testSearchByTags(searchEngine, new HashSet<>(Arrays.asList("tech")));
        testSearchByTags(searchEngine, new HashSet<>(Arrays.asList("programming")));
        testSearchByTags(searchEngine, new HashSet<>(Arrays.asList("ai", "ml")));
        
        // Test combined search
        System.out.println("=== Combined Search (words + tags) ===");
        testSearchWithTags(searchEngine, "programming", new HashSet<>(Arrays.asList("tech")));
        testSearchWithTags(searchEngine, "algorithms", new HashSet<>(Arrays.asList("cs")));
        
        // Show statistics
        System.out.println("=== Statistics ===");
        Map<String, Object> stats = searchEngine.getStatistics();
        System.out.println("Total Documents: " + stats.get("totalDocuments"));
        System.out.println("Total Words: " + stats.get("totalWords"));
        System.out.println("Total Tags: " + stats.get("totalTags"));
        System.out.println("Average Words per Document: " + stats.get("averageWordsPerDocument"));
        System.out.println("All Tags: " + searchEngine.getAllTags());
        
        // Test document removal
        System.out.println("\n=== Document Removal ===");
        System.out.println("Removing document: " + doc2);
        boolean removed = searchEngine.removeDocument(doc2);
        System.out.println("Removed: " + removed);
        
        // Search after removal
        testSearch(searchEngine, "machine learning");
        testSearchByTags(searchEngine, new HashSet<>(Arrays.asList("ai")));
    }
    
    private static void testSearch(SearchEngine searchEngine, String query) {
        System.out.println("Searching for: \"" + query + "\"");
        List<Document> results = searchEngine.search(query);
        if (results.isEmpty()) {
            System.out.println("  No results found.");
        } else {
            System.out.println("  Found " + results.size() + " result(s):");
            for (Document doc : results) {
                System.out.println("    - " + doc.getContent() + " [Tags: " + doc.getTags() + "]");
            }
        }
        System.out.println();
    }
    
    private static void testSearchByTags(SearchEngine searchEngine, Set<String> tags) {
        System.out.println("Searching by tags: " + tags);
        List<Document> results = searchEngine.searchByTags(tags);
        if (results.isEmpty()) {
            System.out.println("  No results found.");
        } else {
            System.out.println("  Found " + results.size() + " result(s):");
            for (Document doc : results) {
                System.out.println("    - " + doc.getContent() + " [Tags: " + doc.getTags() + "]");
            }
        }
        System.out.println();
    }
    
    private static void testSearchWithTags(SearchEngine searchEngine, String query, Set<String> tags) {
        System.out.println("Searching for: \"" + query + "\" with tags: " + tags);
        List<Document> results = searchEngine.searchWithTags(query, tags);
        if (results.isEmpty()) {
            System.out.println("  No results found.");
        } else {
            System.out.println("  Found " + results.size() + " result(s):");
            for (Document doc : results) {
                System.out.println("    - " + doc.getContent() + " [Tags: " + doc.getTags() + "]");
            }
        }
        System.out.println();
    }
}
