Smart Spend – Personal Expense & Budget Analytics App

An Android app that helps students and young professionals record their income and expenses, set monthly budgets and understand their spending through simple analytics. All data is stored locally on the phone, so the app works offline and keeps financial data private.

Course project – HICT 31033 (Mobile App Individual Project)

Features:-
Add income and expenses – amount, category / income source, date and note
Separate categories – Food, Transport, Bills, Fun, Other (expenses) and Allowance, Salary, Freelance, Gift, Other (income)
Monthly budgets – set a limit per category, colour-coded progress bars and alerts at 80 % and 100 % of the limit
Analytics dashboard
Income, expense and amount saved this month
Spending by category pie chart (this month / this year / all time)
Monthly trend chart and yearly trend chart
All-time summary: net savings, savings rate, average monthly spending
History – search, filter (All / Income / Expense) and delete transactions
CSV export – export the current history list as a CSV file
Savings goal – set a goal, add savings and track progress
Light / Dark theme – follows the phone setting or can be switched manually
Formatted amount input – thousands separators while typing (e.g. 40,000)

Technology:-
Language - Kotlin
UI - Jetpack Compose (Material 3)
Database - Room (SQLite)
Build - Android Studio, Gradle (Kotlin DSL), KSP

Database:-
transactions - id, type (income / expense), amount, category, date, note
budgets - id, category, month, limitAmount

The savings goal and theme choice are stored in SharedPreferences.

app/src/main/java/com/example/spendwise/
├── data/                  - Room entities, DAO and database
├── ui/theme/              - Colours, theme and typography
├── MainActivity.kt        - Navigation bar and theme toggle
├── MainViewModel.kt       - Connects screens to the database
├── HomeScreen.kt          - Balance, history, search, filter, CSV export
├── AddTransactionScreen.kt
├── BudgetScreen.kt
├── StatsScreen.kt         - Charts and summaries
├── SavingsGoalScreen.kt
├── AmountFormat.kt        - Thousands-separator input formatting
└── Graphics.kt            - Category icons and colours

Author
Name: Chathurya Athukorala
Student number: GWU-HICT-2022-37
GitHub: chathurya-athukorala
