import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Represents a document in the tech blog search engine
 * Supports multiple categories, word frequency tracking, and timestamps
 */
public class Document {
    private String id;
    private String title;
    private String content;
    private Set<String> categories;
    private long createdAt;
    private long lastUpdatedAt;
    private Map<String, Integer> wordFrequency;
    private int totalWordCount;
    
    public Document(String id, String title, String content, Set<String> categories) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.categories = new HashSet<>(categories);
        this.createdAt = System.currentTimeMillis();
        this.lastUpdatedAt = this.createdAt;
        this.wordFrequency = new ConcurrentHashMap<>();
        this.totalWordCount = 0;
        
        // Build word frequency map
        buildWordFrequency();
    }
    
    public Document(String id, String title, String content) {
        this(id, title, content, new HashSet<>());
    }
    
    // Getters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public Set<String> getCategories() { return new HashSet<>(categories); }
    public long getCreatedAt() { return createdAt; }
    public long getLastUpdatedAt() { return lastUpdatedAt; }
    public int getTotalWordCount() { return totalWordCount; }
    
    // Setters
    public void setTitle(String title) { 
        this.title = title; 
        updateTimestamp();
    }
    
    public void setContent(String content) { 
        this.content = content; 
        buildWordFrequency();
        updateTimestamp();
    }
    
    public void addCategory(String category) {
        this.categories.add(category);
        updateTimestamp();
    }
    
    public void removeCategory(String category) {
        this.categories.remove(category);
        updateTimestamp();
    }
    
    public void setCategories(Set<String> categories) {
        this.categories = new HashSet<>(categories);
        updateTimestamp();
    }
    
    // Word frequency methods
    public int getWordFrequency(String word) {
        return wordFrequency.getOrDefault(word.toLowerCase(), 0);
    }
    
    public Map<String, Integer> getWordFrequencyMap() {
        return new HashMap<>(wordFrequency);
    }
    
    public Set<String> getWords() {
        return new HashSet<>(wordFrequency.keySet());
    }
    
    // Check if document contains all given words
    public boolean containsAllWords(Set<String> words) {
        for (String word : words) {
            if (getWordFrequency(word) == 0) {
                return false;
            }
        }
        return true;
    }
    
    // Check if document has any of the given categories
    public boolean hasAnyCategory(Set<String> searchCategories) {
        for (String category : searchCategories) {
            if (categories.contains(category)) {
                return true;
            }
        }
        return false;
    }
    
    // Check if document belongs to a specific category
    public boolean belongsToCategory(String category) {
        return categories.contains(category);
    }
    
    // Calculate relevance score for a search query
    public double calculateRelevanceScore(Set<String> queryWords) {
        if (queryWords.isEmpty()) return 0.0;
        
        int totalMatches = 0;
        for (String word : queryWords) {
            totalMatches += getWordFrequency(word);
        }
        
        // Normalize by total word count to avoid bias towards longer documents
        return totalMatches / (double) Math.max(totalWordCount, 1);
    }
    
    // Private helper methods
    private void buildWordFrequency() {
        wordFrequency.clear();
        totalWordCount = 0;
        
        // Process both title and content
        String fullText = (title + " " + content).toLowerCase();
        String[] words = fullText.split("\\W+");
        
        for (String word : words) {
            if (!word.isEmpty() && word.length() > 1) { // Ignore single characters
                wordFrequency.put(word, wordFrequency.getOrDefault(word, 0) + 1);
                totalWordCount++;
            }
        }
    }
    
    private void updateTimestamp() {
        this.lastUpdatedAt = System.currentTimeMillis();
    }
    
    @Override
    public String toString() {
        return "Document{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", categories=" + categories +
                ", createdAt=" + new Date(createdAt) +
                ", lastUpdatedAt=" + new Date(lastUpdatedAt) +
                ", wordCount=" + totalWordCount +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Document document = (Document) obj;
        return Objects.equals(id, document.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
