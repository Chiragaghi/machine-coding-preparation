# Library Management System

## Problem Statement
Design a library management system that handles:
- Books and their availability
- Members and their borrowing history
- Book reservations and notifications
- Fine calculation for overdue books
- Search and filtering capabilities

## Requirements
1. **Book Management**: Add, remove, search books
2. **Member Management**: Register members, track borrowing
3. **Borrowing System**: Check out and return books
4. **Reservation System**: Reserve books when not available
5. **Fine System**: Calculate fines for overdue books
6. **Search & Filter**: Search by title, author, category

## Design Patterns Used
- **Observer Pattern**: Notify when books become available
- **Strategy Pattern**: Different fine calculation strategies
- **Factory Pattern**: Create different book types
- **Command Pattern**: For book operations

## Classes Design
```
LibraryManagementSystem
├── Book
│   ├── FictionBook
│   ├── NonFictionBook
│   └── ReferenceBook
├── Member
├── BorrowingRecord
├── Reservation
├── FineCalculator
└── LibraryManager
```

## Key Methods
- `addBook(Book book)`
- `registerMember(Member member)`
- `borrowBook(String memberId, String bookId) -> boolean`
- `returnBook(String memberId, String bookId) -> double`
- `reserveBook(String memberId, String bookId)`
- `searchBooks(String query) -> List<Book>`
