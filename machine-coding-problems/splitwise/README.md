# Splitwise - Expense Splitting System

## Problem Statement
Design an expense splitting system that allows users to:
- Add expenses and split them among multiple users
- Track who owes whom how much
- Settle up debts between users
- View balance for each user

## Requirements
1. **User Management**: Add users to the system
2. **Expense Creation**: Create expenses with different split types
3. **Split Types**: Equal, Exact, Percentage splits
4. **Balance Tracking**: Track who owes whom
5. **Settlement**: Allow users to settle debts
6. **Balance Display**: Show individual and group balances

## Design Patterns Used
- **Strategy Pattern**: Different expense splitting strategies
- **Factory Pattern**: Create different expense types
- **Observer Pattern**: Notify users about expense updates
- **Command Pattern**: For expense operations

## Classes Design
```
SplitwiseApp
├── User
├── Expense
│   ├── EqualExpense
│   ├── ExactExpense
│   └── PercentageExpense
├── SplitStrategy
├── Balance
├── ExpenseManager
└── BalanceManager
```

## Key Methods
- `addUser(User user)`
- `addExpense(Expense expense)`
- `getBalance(String userId) -> Map<String, Double>`
- `settleUp(String userId1, String userId2, double amount)`
- `showAllBalances()`
