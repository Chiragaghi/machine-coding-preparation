import java.util.*;

/**
 * Comprehensive test suite for the Tech Blog Search Engine
 */
public class TestTechBlog {
    public static void main(String[] args) {
        TechBlogSearchEngine searchEngine = new TechBlogSearchEngine();
        
        System.out.println("=== Tech Blog Search Engine Test Suite ===\n");
        
        // Test 1: Create Categories
        System.out.println("=== Test 1: Creating Categories ===");
        testCreateCategories(searchEngine);
        
        // Test 2: Add Documents
        System.out.println("=== Test 2: Adding Documents ===");
        testAddDocuments(searchEngine);
        
        // Test 3: Search by Relevance
        System.out.println("=== Test 3: Search by Relevance ===");
        testSearchByRelevance(searchEngine);
        
        // Test 4: Search by Frequency
        System.out.println("=== Test 4: Search by Frequency ===");
        testSearchByFrequency(searchEngine);
        
        // Test 5: Search by Last Updated
        System.out.println("=== Test 5: Search by Last Updated ===");
        testSearchByLastUpdated(searchEngine);
        
        // Test 6: Search by Created At
        System.out.println("=== Test 6: Search by Created At ===");
        testSearchByCreatedAt(searchEngine);
        
        // Test 7: Category-specific Search
        System.out.println("=== Test 7: Category-specific Search ===");
        testCategorySpecificSearch(searchEngine);
        
        // Test 8: Document Updates
        System.out.println("=== Test 8: Document Updates ===");
        testDocumentUpdates(searchEngine);
        
        // Test 9: Document Removal
        System.out.println("=== Test 9: Document Removal ===");
        testDocumentRemoval(searchEngine);
        
        // Test 10: Statistics
        System.out.println("=== Test 10: Statistics ===");
        testStatistics(searchEngine);
        
        System.out.println("=== All Tests Completed Successfully! ===");
    }
    
    private static void testCreateCategories(TechBlogSearchEngine searchEngine) {
        // Create categories
        searchEngine.createCategory("programming", "Programming tutorials and guides");
        searchEngine.createCategory("ai", "Artificial Intelligence and Machine Learning");
        searchEngine.createCategory("web", "Web development technologies");
        searchEngine.createCategory("data", "Data science and analytics");
        
        // Try to create duplicate category
        boolean duplicate = searchEngine.createCategory("programming", "Duplicate category");
        System.out.println("Duplicate category creation (should be false): " + duplicate);
        
        // List categories
        List<Category> categories = searchEngine.getAllCategories();
        System.out.println("Created " + categories.size() + " categories:");
        for (Category category : categories) {
            System.out.println("- " + category.getName() + ": " + category.getDescription());
        }
        System.out.println();
    }
    
    private static void testAddDocuments(TechBlogSearchEngine searchEngine) {
        // Add documents with different categories
        String doc1 = searchEngine.addDocument(
            "Introduction to Java Programming",
            "Java is a popular programming language used for building enterprise applications. It's object-oriented and platform-independent.",
            new HashSet<>(Arrays.asList("programming", "web"))
        );
        
        String doc2 = searchEngine.addDocument(
            "Machine Learning with Python",
            "Python is excellent for machine learning. We'll explore scikit-learn, pandas, and numpy for data science projects.",
            new HashSet<>(Arrays.asList("ai", "programming"))
        );
        
        String doc3 = searchEngine.addDocument(
            "Advanced Machine Learning Algorithms",
            "Deep learning and neural networks are revolutionizing AI. TensorFlow and PyTorch are popular frameworks for machine learning.",
            new HashSet<>(Arrays.asList("ai", "data"))
        );
        
        String doc4 = searchEngine.addDocument(
            "Web Development with React",
            "React is a JavaScript library for building user interfaces. It's component-based and uses virtual DOM for performance.",
            new HashSet<>(Arrays.asList("web", "programming"))
        );
        
        String doc5 = searchEngine.addDocument(
            "Data Analysis with Python",
            "Python provides powerful tools for data analysis. Pandas, matplotlib, and seaborn are essential libraries for data scientists.",
            new HashSet<>(Arrays.asList("data", "programming"))
        );
        
        System.out.println("Added documents:");
        System.out.println("- " + doc1 + ": Introduction to Java Programming");
        System.out.println("- " + doc2 + ": Machine Learning with Python");
        System.out.println("- " + doc3 + ": Advanced Machine Learning Algorithms");
        System.out.println("- " + doc4 + ": Web Development with React");
        System.out.println("- " + doc5 + ": Data Analysis with Python");
        System.out.println();
    }
    
    private static void testSearchByRelevance(TechBlogSearchEngine searchEngine) {
        System.out.println("Searching for 'machine learning' (by relevance):");
        List<SearchResult> results = searchEngine.search("machine learning", TechBlogSearchEngine.SortCriteria.RELEVANCE);
        displaySearchResults(results);
        
        System.out.println("Searching for 'python programming' (by relevance):");
        results = searchEngine.search("python programming", TechBlogSearchEngine.SortCriteria.RELEVANCE);
        displaySearchResults(results);
        System.out.println();
    }
    
    private static void testSearchByFrequency(TechBlogSearchEngine searchEngine) {
        System.out.println("Searching for 'python' (by frequency):");
        List<SearchResult> results = searchEngine.search("python", TechBlogSearchEngine.SortCriteria.FREQUENCY);
        displaySearchResults(results);
        
        System.out.println("Searching for 'programming' (by frequency):");
        results = searchEngine.search("programming", TechBlogSearchEngine.SortCriteria.FREQUENCY);
        displaySearchResults(results);
        System.out.println();
    }
    
    private static void testSearchByLastUpdated(TechBlogSearchEngine searchEngine) {
        System.out.println("Searching for 'learning' (by last updated):");
        List<SearchResult> results = searchEngine.search("learning", TechBlogSearchEngine.SortCriteria.LAST_UPDATED);
        displaySearchResults(results);
        System.out.println();
    }
    
    private static void testSearchByCreatedAt(TechBlogSearchEngine searchEngine) {
        System.out.println("Searching for 'web' (by created at):");
        List<SearchResult> results = searchEngine.search("web", TechBlogSearchEngine.SortCriteria.CREATED_AT);
        displaySearchResults(results);
        System.out.println();
    }
    
    private static void testCategorySpecificSearch(TechBlogSearchEngine searchEngine) {
        System.out.println("Searching for 'python' in 'ai' category:");
        List<SearchResult> results = searchEngine.search("python", "ai", TechBlogSearchEngine.SortCriteria.RELEVANCE);
        displaySearchResults(results);
        
        System.out.println("Searching for 'programming' in 'web' category:");
        results = searchEngine.search("programming", "web", TechBlogSearchEngine.SortCriteria.RELEVANCE);
        displaySearchResults(results);
        
        System.out.println("Searching for 'data' in 'data' category:");
        results = searchEngine.search("data", "data", TechBlogSearchEngine.SortCriteria.RELEVANCE);
        displaySearchResults(results);
        System.out.println();
    }
    
    private static void testDocumentUpdates(TechBlogSearchEngine searchEngine) {
        System.out.println("Updating document with more 'python' content:");
        
        // Get first document and update it
        List<Document> allDocs = searchEngine.getAllDocuments();
        if (!allDocs.isEmpty()) {
            Document doc = allDocs.get(0);
            String newContent = doc.getContent() + " Python is also great for web development with Django and Flask frameworks.";
            Set<String> newCategories = new HashSet<>(doc.getCategories());
            newCategories.add("web");
            
            boolean updated = searchEngine.updateDocument(doc.getId(), doc.getTitle(), newContent, newCategories);
            System.out.println("Document updated: " + updated);
            
            // Search again to see the difference
            System.out.println("Searching for 'python' after update:");
            List<SearchResult> results = searchEngine.search("python", TechBlogSearchEngine.SortCriteria.FREQUENCY);
            displaySearchResults(results);
        }
        System.out.println();
    }
    
    private static void testDocumentRemoval(TechBlogSearchEngine searchEngine) {
        System.out.println("Testing document removal:");
        
        // Get a document to remove
        List<Document> allDocs = searchEngine.getAllDocuments();
        if (allDocs.size() > 1) {
            Document docToRemove = allDocs.get(1);
            System.out.println("Removing document: " + docToRemove.getTitle());
            
            boolean removed = searchEngine.removeDocument(docToRemove.getId());
            System.out.println("Document removed: " + removed);
            
            // Search to confirm removal
            System.out.println("Searching for content from removed document:");
            List<SearchResult> results = searchEngine.search("scikit-learn", TechBlogSearchEngine.SortCriteria.RELEVANCE);
            displaySearchResults(results);
        }
        System.out.println();
    }
    
    private static void testStatistics(TechBlogSearchEngine searchEngine) {
        Map<String, Object> stats = searchEngine.getStatistics();
        System.out.println("Search Engine Statistics:");
        System.out.println("- Total Documents: " + stats.get("totalDocuments"));
        System.out.println("- Total Categories: " + stats.get("totalCategories"));
        System.out.println("- Total Words: " + stats.get("totalWords"));
        System.out.println("- Average Words per Document: " + stats.get("averageWordsPerDocument"));
        
        @SuppressWarnings("unchecked")
        Map<String, Integer> categoryStats = (Map<String, Integer>) stats.get("categoryStats");
        System.out.println("\nCategory Statistics:");
        for (Map.Entry<String, Integer> entry : categoryStats.entrySet()) {
            System.out.println("- " + entry.getKey() + ": " + entry.getValue() + " documents");
        }
        System.out.println();
    }
    
    private static void displaySearchResults(List<SearchResult> results) {
        if (results.isEmpty()) {
            System.out.println("  No results found.");
        } else {
            System.out.println("  Found " + results.size() + " result(s):");
            for (int i = 0; i < results.size(); i++) {
                SearchResult result = results.get(i);
                Document doc = result.getDocument();
                System.out.println("  " + (i + 1) + ". " + doc.getTitle());
                System.out.println("     Relevance: " + String.format("%.4f", result.getRelevanceScore()) + 
                    ", Matches: " + result.getTotalMatches());
                System.out.println("     Categories: " + doc.getCategories());
            }
        }
    }
}
