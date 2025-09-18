import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Efficient Search Engine System
 * Supports document storage, word-based search, and tag-based search
 */
public class SearchEngine {
    // Document storage
    private Map<String, Document> documents;
    
    // Inverted index: word -> set of document IDs containing that word
    private Map<String, Set<String>> wordIndex;
    
    // Tag index: tag -> set of document IDs with that tag
    private Map<String, Set<String>> tagIndex;
    
    // Document ID counter for auto-generation
    private int documentIdCounter;
    
    public SearchEngine() {
        this.documents = new ConcurrentHashMap<>();
        this.wordIndex = new ConcurrentHashMap<>();
        this.tagIndex = new ConcurrentHashMap<>();
        this.documentIdCounter = 1;
    }
    
    /**
     * Add a document to the search engine
     * @param content The document content
     * @param tags Optional tags for the document
     * @return The generated document ID
     */
    public String addDocument(String content, Set<String> tags) {
        String docId = "doc_" + documentIdCounter++;
        return addDocument(docId, content, tags);
    }
    
    /**
     * Add a document with specific ID
     * @param docId The document ID
     * @param content The document content
     * @param tags Optional tags for the document
     * @return The document ID
     */
    public String addDocument(String docId, String content, Set<String> tags) {
        if (documents.containsKey(docId)) {
            throw new IllegalArgumentException("Document with ID " + docId + " already exists");
        }
        
        Document document = new Document(docId, content, tags);
        documents.put(docId, document);
        
        // Update word index
        updateWordIndex(document);
        
        // Update tag index
        updateTagIndex(document);
        
        return docId;
    }
    
    /**
     * Add a document without tags
     * @param content The document content
     * @return The generated document ID
     */
    public String addDocument(String content) {
        return addDocument(content, new HashSet<>());
    }
    
    /**
     * Remove a document from the search engine
     * @param docId The document ID to remove
     * @return true if document was removed, false if not found
     */
    public boolean removeDocument(String docId) {
        Document document = documents.remove(docId);
        if (document == null) {
            return false;
        }
        
        // Remove from word index
        removeFromWordIndex(document);
        
        // Remove from tag index
        removeFromTagIndex(document);
        
        return true;
    }
    
    /**
     * Search for documents containing all words in the query
     * @param query The search query
     * @return List of documents containing all words
     */
    public List<Document> search(String query) {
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
            
            // If no documents contain this word, return empty result
            if (candidateDocIds.isEmpty()) {
                return new ArrayList<>();
            }
        }
        
        // Convert to documents and sort by timestamp (newest first)
        return candidateDocIds.stream()
                .map(documents::get)
                .filter(Objects::nonNull)
                .sorted((d1, d2) -> Long.compare(d2.getTimestamp(), d1.getTimestamp()))
                .collect(Collectors.toList());
    }
    
    /**
     * Search for documents by tags
     * @param tags Set of tags to search for
     * @return List of documents with any of the specified tags
     */
    public List<Document> searchByTags(Set<String> tags) {
        Set<String> candidateDocIds = new HashSet<>();
        for (String tag : tags) {
            candidateDocIds.addAll(tagIndex.getOrDefault(tag, new HashSet<>()));
        }
        
        return candidateDocIds.stream()
                .map(documents::get)
                .filter(Objects::nonNull)
                .sorted((d1, d2) -> Long.compare(d2.getTimestamp(), d1.getTimestamp()))
                .collect(Collectors.toList());
    }
    
    /**
     * Search for documents containing all words AND having any of the specified tags
     * @param query The search query
     * @param tags Set of tags to filter by
     * @return List of documents matching both criteria
     */
    public List<Document> searchWithTags(String query, Set<String> tags) {
        List<Document> wordResults = search(query);
        if (tags.isEmpty()) {
            return wordResults;
        }
        
        return wordResults.stream()
                .filter(doc -> doc.hasAnyTag(tags))
                .collect(Collectors.toList());
    }
    
    /**
     * Get all documents
     * @return List of all documents
     */
    public List<Document> getAllDocuments() {
        return new ArrayList<>(documents.values());
    }
    
    /**
     * Get document by ID
     * @param docId The document ID
     * @return The document or null if not found
     */
    public Document getDocument(String docId) {
        return documents.get(docId);
    }
    
    /**
     * Get total number of documents
     * @return Number of documents
     */
    public int getDocumentCount() {
        return documents.size();
    }
    
    /**
     * Get all unique tags
     * @return Set of all tags
     */
    public Set<String> getAllTags() {
        return new HashSet<>(tagIndex.keySet());
    }
    
    /**
     * Get statistics about the search engine
     * @return Map containing various statistics
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDocuments", documents.size());
        stats.put("totalWords", wordIndex.size());
        stats.put("totalTags", tagIndex.size());
        stats.put("averageWordsPerDocument", 
            documents.values().stream()
                .mapToInt(doc -> doc.getWords().size())
                .average()
                .orElse(0.0));
        return stats;
    }
    
    // Private helper methods
    
    private void updateWordIndex(Document document) {
        for (String word : document.getWords()) {
            wordIndex.computeIfAbsent(word, k -> new HashSet<>()).add(document.getId());
        }
    }
    
    private void updateTagIndex(Document document) {
        for (String tag : document.getTags()) {
            tagIndex.computeIfAbsent(tag, k -> new HashSet<>()).add(document.getId());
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
    
    private void removeFromTagIndex(Document document) {
        for (String tag : document.getTags()) {
            Set<String> docIds = tagIndex.get(tag);
            if (docIds != null) {
                docIds.remove(document.getId());
                if (docIds.isEmpty()) {
                    tagIndex.remove(tag);
                }
            }
        }
    }
    
    private Set<String> extractWords(String query) {
        Set<String> words = new HashSet<>();
        String[] tokens = query.toLowerCase().split("\\W+");
        for (String token : tokens) {
            if (!token.isEmpty()) {
                words.add(token);
            }
        }
        return words;
    }
}
