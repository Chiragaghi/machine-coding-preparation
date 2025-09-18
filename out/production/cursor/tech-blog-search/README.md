# Tech Blog Search Engine

A comprehensive in-memory search engine designed for tech blog content with advanced categorization, document management, and multiple sorting options.

## Features

### Core Functionality
- **Category Management**: Create, delete, and manage content categories
- **Document Management**: Add, update, and remove documents with multiple categories
- **Advanced Search**: Search across all documents or within specific categories
- **Multiple Sorting Options**: Sort by relevance, frequency, last updated, or creation date
- **Case-insensitive Search**: Normalized word matching for better results

### Advanced Features
- **Word Frequency Tracking**: Documents track word frequency for better relevance scoring
- **Multi-category Support**: Documents can belong to multiple categories
- **Relevance Scoring**: Sophisticated algorithm considering word frequency and document length
- **Stable Sorting**: Consistent results with tie-breaking rules
- **Thread Safety**: Concurrent data structures for multi-threaded access

## Architecture

### Core Classes
- **Document**: Represents a blog post with title, content, categories, and timestamps
- **Category**: Manages document collections within categories
- **SearchResult**: Encapsulates search results with relevance scoring
- **TechBlogSearchEngine**: Main engine with inverted index and category management
- **TechBlogDriver**: Command-line interface

### Data Structures
- **Inverted Index**: `HashMap<String, Set<String>>` for word → document mapping
- **Category Index**: `HashMap<String, Set<String>>` for category → document mapping
- **Document Storage**: `HashMap<String, Document>` for O(1) document lookup
- **Word Frequency**: `ConcurrentHashMap<String, Integer>` for efficient frequency tracking

## Sorting Options

1. **Relevance** (Default): Sort by relevance score, then frequency, then last updated
2. **Frequency**: Sort by total word matches, then relevance, then last updated
3. **Last Updated**: Sort by last updated timestamp, then relevance
4. **Created At**: Sort by creation timestamp, then relevance

## Usage

### Compile and Run
```bash
# Compile all classes
javac *.java

# Run interactive mode
java TechBlogDriver

# Run test suite
java TestTechBlog
```

### Example Commands
```
# Create categories
createcat programming "Programming tutorials and guides"
createcat ai "Artificial Intelligence and Machine Learning"

# Add documents
adddoc "Java Basics" "Introduction to Java programming" programming,tech
adddoc "Machine Learning" "Python for ML with scikit-learn" ai,programming

# Search with different sorting
search "machine learning" relevance
search "python programming" frequency
searchcat programming "algorithms" lastupdated

# List and manage
listcats
listdocs programming
stats
```

## Performance Characteristics

- **Add Document**: O(W + C) where W = words, C = categories
- **Remove Document**: O(W + C) where W = words, C = categories
- **Search**: O(min(doc1, doc2, ..., docN)) for word intersection
- **Category Search**: O(min(word_results, category_results))
- **Memory Efficient**: Only stores document IDs in indices

## Design Patterns Used

1. **Inverted Index Pattern**: For efficient text search
2. **Command Pattern**: For different search operations
3. **Strategy Pattern**: For different sorting strategies
4. **Observer Pattern**: For maintaining indices when documents change
5. **Factory Pattern**: For creating search results with different sorting

## Key Features for Machine Coding Round

### Requirements Met
- ✅ **Category Creation**: Create and manage categories
- ✅ **Document Management**: Insert and delete documents in categories
- ✅ **Search Functionality**: Search through documents with pattern matching
- ✅ **Advanced Sorting**: Multiple sorting criteria (relevance, frequency, timestamps)
- ✅ **Case-insensitive**: All searches are case-insensitive
- ✅ **Multi-category Support**: Documents can belong to multiple categories
- ✅ **Stable Sorting**: Consistent results with proper tie-breaking
- ✅ **Frequency-based Ranking**: Higher frequency documents appear first
- ✅ **Content Size Limit**: Optimized for documents under 2000 characters

### Advanced Features
- **Relevance Scoring**: Normalized scoring considering document length
- **Timestamp Tracking**: Both creation and last updated timestamps
- **Comprehensive Statistics**: Detailed analytics and reporting
- **Error Handling**: Robust error handling and validation
- **Extensible Design**: Easy to add new features and sorting criteria

## Test Coverage

The test suite covers:
- Category creation and management
- Document addition with multiple categories
- All sorting criteria (relevance, frequency, timestamps)
- Category-specific searches
- Document updates and removal
- Statistics and analytics
- Edge cases and error handling

## Future Enhancements

- **Caching**: Implement search result caching
- **Ranking Algorithms**: Add TF-IDF or PageRank scoring
- **Fuzzy Search**: Support for approximate matching
- **Pagination**: Handle large result sets
- **Real-time Updates**: Live search result updates
- **Analytics**: Search analytics and user behavior tracking
