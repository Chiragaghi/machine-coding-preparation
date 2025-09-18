# Search Engine System

A complete search engine implementation with efficient document storage, word-based search, and tag-based filtering.

## Features

### Core Functionality
- **Add Documents**: Add documents with content and optional tags
- **Remove Documents**: Remove documents by ID
- **Word-based Search**: Find documents containing all words in a query
- **Tag-based Search**: Find documents with specific tags
- **Combined Search**: Search by both words and tags
- **Document Management**: List all documents and get statistics

### Technical Features
- **Inverted Index**: Efficient word-to-document mapping
- **Tag Index**: Fast tag-based document retrieval
- **Thread Safety**: Concurrent data structures for multi-threaded access
- **Case-insensitive Search**: Normalized word matching
- **Timestamp Ordering**: Results sorted by creation time (newest first)

## Data Structures Used

### 1. Document Storage
- **HashMap<String, Document>**: O(1) document lookup by ID
- **Document**: Contains ID, content, tags, and timestamp

### 2. Inverted Index
- **HashMap<String, Set<String>>**: Word → Set of Document IDs
- Enables O(1) word lookup and efficient intersection operations

### 3. Tag Index
- **HashMap<String, Set<String>>**: Tag → Set of Document IDs
- Fast tag-based filtering

## Time Complexity

- **Add Document**: O(W + T) where W = words, T = tags
- **Remove Document**: O(W + T) where W = words, T = tags
- **Search by Words**: O(min(doc1, doc2, ..., docN)) where docN = documents containing word N
- **Search by Tags**: O(T) where T = total documents with any of the tags
- **Combined Search**: O(min(word_results, tag_results))

## Usage

### Compile and Run
```bash
javac *.java
java SearchEngineDriver
```

### Example Commands
```
> add "Java programming tutorial" tech,programming
> addid "doc1" "Machine learning basics" ai,tech
> search "Java programming"
> searchtags "tech,programming"
> searchboth "Java" "tech"
> list
> stats
> exit
```

## Design Patterns Used

1. **Inverted Index Pattern**: For efficient text search
2. **Command Pattern**: For handling different search operations
3. **Strategy Pattern**: For different search strategies (words vs tags)
4. **Builder Pattern**: For document creation
5. **Observer Pattern**: For maintaining indices when documents change

## Extensibility

The system is designed to be easily extensible:
- Add new search criteria (date ranges, document types)
- Implement ranking algorithms (TF-IDF, PageRank)
- Add document versioning
- Implement distributed search across multiple nodes
- Add caching for frequently searched terms

## Performance Considerations

- **Memory Efficient**: Only stores document IDs in indices, not full documents
- **Fast Search**: O(1) word/tag lookup with efficient set operations
- **Scalable**: Can handle large document collections
- **Concurrent**: Thread-safe operations for multi-user environments
