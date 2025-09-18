import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Represents a category in the tech blog search engine
 * Manages documents within a category and provides category-specific operations
 */
public class Category {
    private String name;
    private String description;
    private Set<String> documentIds;
    private long createdAt;
    private long lastUpdatedAt;
    
    public Category(String name, String description) {
        this.name = name;
        this.description = description;
        this.documentIds = Collections.synchronizedSet(new HashSet<String>());
        this.createdAt = System.currentTimeMillis();
        this.lastUpdatedAt = this.createdAt;
    }
    
    public Category(String name) {
        this(name, "");
    }
    
    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Set<String> getDocumentIds() { return new HashSet<>(documentIds); }
    public long getCreatedAt() { return createdAt; }
    public long getLastUpdatedAt() { return lastUpdatedAt; }
    public int getDocumentCount() { return documentIds.size(); }
    
    // Setters
    public void setDescription(String description) {
        this.description = description;
        this.lastUpdatedAt = System.currentTimeMillis();
    }
    
    // Document management
    public boolean addDocument(String documentId) {
        boolean added = documentIds.add(documentId);
        if (added) {
            this.lastUpdatedAt = System.currentTimeMillis();
        }
        return added;
    }
    
    public boolean removeDocument(String documentId) {
        boolean removed = documentIds.remove(documentId);
        if (removed) {
            this.lastUpdatedAt = System.currentTimeMillis();
        }
        return removed;
    }
    
    public boolean containsDocument(String documentId) {
        return documentIds.contains(documentId);
    }
    
    public boolean isEmpty() {
        return documentIds.isEmpty();
    }
    
    public void clear() {
        documentIds.clear();
        this.lastUpdatedAt = System.currentTimeMillis();
    }
    
    @Override
    public String toString() {
        return "Category{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", documentCount=" + documentIds.size() +
                ", createdAt=" + new Date(createdAt) +
                ", lastUpdatedAt=" + new Date(lastUpdatedAt) +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Category category = (Category) obj;
        return Objects.equals(name, category.name);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
