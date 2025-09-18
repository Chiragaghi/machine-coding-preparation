import java.util.Comparator;

/**
 * Represents a search result with document and relevance information
 * Supports multiple sorting criteria
 */
public class SearchResult {
    private Document document;
    private double relevanceScore;
    private int totalMatches;
    
    public SearchResult(Document document, double relevanceScore, int totalMatches) {
        this.document = document;
        this.relevanceScore = relevanceScore;
        this.totalMatches = totalMatches;
    }
    
    // Getters
    public Document getDocument() { return document; }
    public double getRelevanceScore() { return relevanceScore; }
    public int getTotalMatches() { return totalMatches; }
    
    // Sorting comparators
    public static class RelevanceComparator implements Comparator<SearchResult> {
        @Override
        public int compare(SearchResult a, SearchResult b) {
            // Higher relevance score first (descending)
            int scoreComparison = Double.compare(b.relevanceScore, a.relevanceScore);
            if (scoreComparison != 0) return scoreComparison;
            
            // If scores are equal, sort by total matches (descending)
            int matchesComparison = Integer.compare(b.totalMatches, a.totalMatches);
            if (matchesComparison != 0) return matchesComparison;
            
            // If still equal, sort by last updated (newest first)
            return Long.compare(b.document.getLastUpdatedAt(), a.document.getLastUpdatedAt());
        }
    }
    
    public static class LastUpdatedComparator implements Comparator<SearchResult> {
        @Override
        public int compare(SearchResult a, SearchResult b) {
            // Newest last updated first (descending)
            int lastUpdatedComparison = Long.compare(b.document.getLastUpdatedAt(), a.document.getLastUpdatedAt());
            if (lastUpdatedComparison != 0) return lastUpdatedComparison;
            
            // If last updated is equal, sort by relevance score (descending)
            return Double.compare(b.relevanceScore, a.relevanceScore);
        }
    }
    
    public static class CreatedAtComparator implements Comparator<SearchResult> {
        @Override
        public int compare(SearchResult a, SearchResult b) {
            // Newest created first (descending)
            int createdAtComparison = Long.compare(b.document.getCreatedAt(), a.document.getCreatedAt());
            if (createdAtComparison != 0) return createdAtComparison;
            
            // If created at is equal, sort by relevance score (descending)
            return Double.compare(b.relevanceScore, a.relevanceScore);
        }
    }
    
    public static class FrequencyComparator implements Comparator<SearchResult> {
        @Override
        public int compare(SearchResult a, SearchResult b) {
            // Higher total matches first (descending)
            int matchesComparison = Integer.compare(b.totalMatches, a.totalMatches);
            if (matchesComparison != 0) return matchesComparison;
            
            // If matches are equal, sort by relevance score (descending)
            int scoreComparison = Double.compare(b.relevanceScore, a.relevanceScore);
            if (scoreComparison != 0) return scoreComparison;
            
            // If still equal, sort by last updated (newest first)
            return Long.compare(b.document.getLastUpdatedAt(), a.document.getLastUpdatedAt());
        }
    }
    
    @Override
    public String toString() {
        return "SearchResult{" +
                "documentId='" + document.getId() + '\'' +
                ", title='" + document.getTitle() + '\'' +
                ", relevanceScore=" + String.format("%.4f", relevanceScore) +
                ", totalMatches=" + totalMatches +
                ", categories=" + document.getCategories() +
                '}';
    }
}
