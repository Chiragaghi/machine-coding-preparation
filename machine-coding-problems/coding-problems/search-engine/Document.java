import java.util.*;

/**
 * Represents a document in the search engine
 */
public class Document {
    private String id;
    private String content;
    private Set<String> tags;
    private long timestamp;
    
    public Document(String id, String content, Set<String> tags) {
        this.id = id;
        this.content = content;
        this.tags = new HashSet<>(tags);
        this.timestamp = System.currentTimeMillis();
    }
    
    public Document(String id, String content) {
        this(id, content, new HashSet<>());
    }
    
    // Getters
    public String getId() { return id; }
    public String getContent() { return content; }
    public Set<String> getTags() { return new HashSet<>(tags); }
    public long getTimestamp() { return timestamp; }
    
    // Setters
    public void setContent(String content) { this.content = content; }
    public void addTag(String tag) { this.tags.add(tag); }
    public void removeTag(String tag) { this.tags.remove(tag); }
    
    // Get all words in the document (lowercase, no punctuation)
    public Set<String> getWords() {
        Set<String> words = new HashSet<>();
        String[] tokens = content.toLowerCase().split("\\W+");
        for (String token : tokens) {
            if (!token.isEmpty()) {
                words.add(token);
            }
        }
        return words;
    }
    
    // Check if document contains all given words
    public boolean containsAllWords(Set<String> words) {
        Set<String> docWords = getWords();
        return docWords.containsAll(words);
    }
    
    // Check if document has any of the given tags
    public boolean hasAnyTag(Set<String> searchTags) {
        for (String tag : searchTags) {
            if (tags.contains(tag)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public String toString() {
        return "Document{id='" + id + "', content='" + content + "', tags=" + tags + "}";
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
