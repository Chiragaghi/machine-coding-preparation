import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Advanced Tech Blog Search Engine
 * Supports categories, document management, and multiple sorting options
 */
public class TechBlogSearchEngine {
    // Document storage
    private Map<String, Document> documents;
    
    // Category management
    private Map<String, Category> categories;
    
    // Inverted index: word -> set of document IDs containing that word
    private Map<String, Set<String>> wordIndex;
    
    // Category index: category -> set of document IDs in that category
    private Map<String, Set<String>> categoryIndex;
    
    // Document ID counter for auto-generation
    private int documentIdCounter;
    
    public TechBlogSearchEngine() {
        this.documents = new ConcurrentHashMap<>();
        this.categories = new ConcurrentHashMap<>();
        this.wordIndex = new ConcurrentHashMap<>();
        this.categoryIndex = new ConcurrentHashMap<>();
        this.documentIdCounter = 1;
    }
    
    // Category Management
    
    /**
     * Create a new category
     * @param name Category name
     * @param description Optional description
     * @return true if created, false if already exists
     */
    public boolean createCategory(String name, String description) {
        if (categories.containsKey(name)) {
            return false;
        }
        
        Category category = new Category(name, description);
        categories.put(name, category);
        categoryIndex.put(name, Collections.synchronizedSet(new HashSet<String>()));
        return true;
    }
    
    /**
     * Create a category without description
     * @param name Category name
     * @return true if created, false if already exists
     */
    public boolean createCategory(String name) {
        return createCategory(name, "");
    }
    
    /**
     * Delete a category and remove all documents from it
     * @param name Category name
     * @return true if deleted, false if not found
     */
    public boolean deleteCategory(String name) {
        Category category = categories.remove(name);
        if (category == null) {
            return false;
        }
        
        // Remove all documents from this category
        for (String docId : category.getDocumentIds()) {
            Document doc = documents.get(docId);
            if (doc != null) {
                doc.removeCategory(name);
            }
        }
        
        categoryIndex.remove(name);
        return true;
    }
    
    /**
     * Get category information
     * @param name Category name
     * @return Category object or null if not found
     */
    public Category getCategory(String name) {
        return categories.get(name);
    }
    
    /**
     * Get all categories
     * @return List of all categories
     */
    public List<Category> getAllCategories() {
        return new ArrayList<>(categories.values());
    }
    
    // Document Management
    
    /**
     * Add a document to the search engine
     * @param title Document title
     * @param content Document content
     * @param categoryNames Set of category names
     * @return Generated document ID
     */
    public String addDocument(String title, String content, Set<String> categoryNames) {
        String docId = "doc_" + documentIdCounter++;
        return addDocument(docId, title, content, categoryNames);
    }
    
    /**
     * Add a document with specific ID
     * @param docId Document ID
     * @param title Document title
     * @param content Document content
     * @param categoryNames Set of category names
     * @return Document ID
     */
    public String addDocument(String docId, String title, String content, Set<String> categoryNames) {
        if (documents.containsKey(docId)) {
            throw new IllegalArgumentException("Document with ID " + docId + " already exists");
        }
        
        // Validate categories exist
        for (String categoryName : categoryNames) {
            if (!categories.containsKey(categoryName)) {
                throw new IllegalArgumentException("Category '" + categoryName + "' does not exist");
            }
        }
        
        Document document = new Document(docId, title, content, categoryNames);
        documents.put(docId, document);
        
        // Update indices
        updateWordIndex(document);
        updateCategoryIndex(document);
        
        return docId;
    }
    
    /**
     * Add a document without categories
     * @param title Document title
     * @param content Document content
     * @return Generated document ID
     */
    public String addDocument(String title, String content) {
        return addDocument(title, content, new HashSet<>());
    }
    
    /**
     * Update an existing document
     * @param docId Document ID
     * @param title New title
     * @param content New content
     * @param categoryNames New categories
     * @return true if updated, false if not found
     */
    public boolean updateDocument(String docId, String title, String content, Set<String> categoryNames) {
        Document document = documents.get(docId);
        if (document == null) {
            return false;
        }
        
        // Validate categories exist
        for (String categoryName : categoryNames) {
            if (!categories.containsKey(categoryName)) {
                throw new IllegalArgumentException("Category '" + categoryName + "' does not exist");
            }
        }
        
        // Remove from old categories
        for (String oldCategory : document.getCategories()) {
            categoryIndex.get(oldCategory).remove(docId);
        }
        
        // Update document
        document.setTitle(title);
        document.setContent(content);
        document.setCategories(categoryNames);
        
        // Update indices
        updateWordIndex(document);
        updateCategoryIndex(document);
        
        return true;
    }
    
    /**
     * Remove a document from the search engine
     * @param docId Document ID to remove
     * @return true if removed, false if not found
     */
    public boolean removeDocument(String docId) {
        Document document = documents.remove(docId);
        if (document == null) {
            return false;
        }
        
        // Remove from indices
        removeFromWordIndex(document);
        removeFromCategoryIndex(document);
        
        return true;
    }
    
    /**
     * Get document by ID
     * @param docId Document ID
     * @return Document or null if not found
     */
    public Document getDocument(String docId) {
        return documents.get(docId);
    }
    
    /**
     * Get all documents
     * @return List of all documents
     */
    public List<Document> getAllDocuments() {
        return new ArrayList<>(documents.values());
    }
    
    // Search Operations
    
    /**
     * Search for documents containing all words in the query within a specific category
     * @param query Search query
     * @param categoryName Category to search in (null for all categories)
     * @param sortBy Sorting criteria
     * @return List of search results sorted by specified criteria
     */
    public List<SearchResult> search(String query, String categoryName, SortCriteria sortBy) {
        Set<String> queryWords = extractWords(query);
        if (queryWords.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Find documents containing all words
        Set<String> candidateDocIds = null;
        for (String word : queryWords) {
            Set<String> docIds = wordIndex.getOrDefault(word, new HashSet<>());
            if (candidateDocIds == null) {
                candidateDocIds = new HashSet<>(docIds);
            } else {
                candidateDocIds.retainAll(docIds);
            }
            
            if (candidateDocIds.isEmpty()) {
                return new ArrayList<>();
            }
        }
        
        // Filter by category if specified
        if (categoryName != null) {
            Set<String> categoryDocIds = categoryIndex.getOrDefault(categoryName, new HashSet<>());
            candidateDocIds.retainAll(categoryDocIds);
        }
        
        // Create search results
        List<SearchResult> results = new ArrayList<>();
        for (String docId : candidateDocIds) {
            Document doc = documents.get(docId);
            if (doc != null) {
                double relevanceScore = doc.calculateRelevanceScore(queryWords);
                int totalMatches = calculateTotalMatches(doc, queryWords);
                results.add(new SearchResult(doc, relevanceScore, totalMatches));
            }
        }
        
        // Sort results
        sortResults(results, sortBy);
        
        return results;
    }
    
    /**
     * Search in all categories
     * @param query Search query
     * @param sortBy Sorting criteria
     * @return List of search results
     */
    public List<SearchResult> search(String query, SortCriteria sortBy) {
        return search(query, null, sortBy);
    }
    
    /**
     * Search with default sorting (by relevance)
     * @param query Search query
     * @param categoryName Category to search in
     * @return List of search results
     */
    public List<SearchResult> search(String query, String categoryName) {
        return search(query, categoryName, SortCriteria.RELEVANCE);
    }
    
    /**
     * Search in all categories with default sorting
     * @param query Search query
     * @return List of search results
     */
    public List<SearchResult> search(String query) {
        return search(query, null, SortCriteria.RELEVANCE);
    }
    
    // Statistics and Analytics
    
    /**
     * Get search engine statistics
     * @return Map containing various statistics
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDocuments", documents.size());
        stats.put("totalCategories", categories.size());
        stats.put("totalWords", wordIndex.size());
        stats.put("averageWordsPerDocument", 
            documents.values().stream()
                .mapToInt(Document::getTotalWordCount)
                .average()
                .orElse(0.0));
        
        // Category statistics
        Map<String, Integer> categoryStats = new HashMap<>();
        for (Category category : categories.values()) {
            categoryStats.put(category.getName(), category.getDocumentCount());
        }
        stats.put("categoryStats", categoryStats);
        
        return stats;
    }
    
    // Private helper methods
    
    private void updateWordIndex(Document document) {
        for (String word : document.getWords()) {
            wordIndex.computeIfAbsent(word, k -> Collections.synchronizedSet(new HashSet<String>())).add(document.getId());
        }
    }
    
    private void updateCategoryIndex(Document document) {
        for (String category : document.getCategories()) {
            categoryIndex.computeIfAbsent(category, k -> Collections.synchronizedSet(new HashSet<String>())).add(document.getId());
        }
    }
    
    private void removeFromWordIndex(Document document) {
        for (String word : document.getWords()) {
            Set<String> docIds = wordIndex.get(word);
            if (docIds != null) {
                docIds.remove(document.getId());
                if (docIds.isEmpty()) {
                    wordIndex.remove(word);
                }
            }
        }
    }
    
    private void removeFromCategoryIndex(Document document) {
        for (String category : document.getCategories()) {
            Set<String> docIds = categoryIndex.get(category);
            if (docIds != null) {
                docIds.remove(document.getId());
            }
        }
    }
    
    private Set<String> extractWords(String query) {
        Set<String> words = new HashSet<>();
        String[] tokens = query.toLowerCase().split("\\W+");
        for (String token : tokens) {
            if (!token.isEmpty() && token.length() > 1) {
                words.add(token);
            }
        }
        return words;
    }
    
    private int calculateTotalMatches(Document document, Set<String> queryWords) {
        int totalMatches = 0;
        for (String word : queryWords) {
            totalMatches += document.getWordFrequency(word);
        }
        return totalMatches;
    }
    
    private void sortResults(List<SearchResult> results, SortCriteria sortBy) {
        switch (sortBy) {
            case RELEVANCE:
                results.sort(new SearchResult.RelevanceComparator());
                break;
            case FREQUENCY:
                results.sort(new SearchResult.FrequencyComparator());
                break;
            case LAST_UPDATED:
                results.sort(new SearchResult.LastUpdatedComparator());
                break;
            case CREATED_AT:
                results.sort(new SearchResult.CreatedAtComparator());
                break;
            default:
                results.sort(new SearchResult.RelevanceComparator());
        }
    }
    
    // Sorting criteria enum
    public enum SortCriteria {
        RELEVANCE,      // Sort by relevance score (default)
        FREQUENCY,      // Sort by word frequency matches
        LAST_UPDATED,   // Sort by last updated date
        CREATED_AT      // Sort by creation date
    }
}
