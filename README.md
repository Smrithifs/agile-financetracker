# Agile Finance Tracker

A comprehensive personal finance management Android application built with Java and Firebase, featuring expense tracking, budget management, and financial reporting.

## Features Overview

### Core Financial Management
- **Income Management**: Add, track, and manage multiple income sources
- **Expense Tracking**: Comprehensive expense logging with categories and notes
- **Budget Management**: Set, edit, and monitor monthly budgets with real-time notifications
- **Financial Reports**: Visual analytics with charts and spending insights

### Advanced Features
- **Transaction History**: View, edit, and delete past transactions
- **Date Range Filtering**: Filter expenses by custom date ranges
- **Budget Notifications**: Smart alerts at 50%, 80%, and 100% budget usage
- **User Authentication**: Secure login/registration with Firebase
- **Data Synchronization**: Real-time cloud storage with Firebase Firestore

### User Experience
- **Modern UI**: Material Design with intuitive navigation
- **Responsive Layout**: Optimized for various screen sizes
- **Offline Support**: Basic functionality available offline
- **Currency Support**: Indian Rupee (INR) currency display

## App Screens

### 1. Authentication
- **Login Screen**: Secure user authentication
- **Registration Screen**: New user account creation
- **Password Recovery**: Forgot password functionality

### 2. Main Dashboard
- **Financial Overview**: Total income, expenses, and balance
- **Quick Actions**: Easy access to add income/expenses
- **Recent Transactions**: Latest financial activities
- **Budget Status**: Current budget usage indicator

### 3. Income Management
- **Add Income**: Log new income sources with details
- **Income Categories**: Organize income by source type
- **Income History**: View and manage income records

### 4. Expense Management
- **Add Expenses**: Log expenses with categories and notes
- **Expense Categories**: Pre-defined categories (Food, Travel, Shopping, etc.)
- **Expense History**: Complete transaction history with filtering options
- **Edit/Delete Expenses**: Modify or remove existing transactions

### 5. Budget Management
- **Set Budget**: Define monthly spending limits
- **Budget Tracking**: Real-time budget usage monitoring
- **Budget Alerts**: Notifications when approaching limits
- **Edit/Delete Budget**: Modify or remove budget settings

### 6. Reports & Analytics
- **Financial Summaries**: Generate comprehensive summaries by time period (Today, This Week, This Month, This Year, All Time)
- **Advanced Charts**: Multiple chart types including Pie, Bar, and Line charts
  - **Pie Chart**: Category-wise expense distribution with percentages
  - **Bar Chart**: Income vs expense comparison with color-coded visualization
  - **Line Chart**: Daily spending trends over time with animated graphs
- **Smart Filtering**: Filter reports by date range or specific expense categories
- **Export Functionality**: Export filtered reports to CSV format with complete transaction details
- **Real-time Updates**: Instant chart and summary updates when filters are applied
- **Interactive Analytics**: Touch-enabled charts with legends and animations

### 7. User Profile
- **Profile Management**: Update user information
- **Account Settings**: Manage preferences
- **Logout**: Secure session termination

## Technical Architecture

### Technology Stack
- **Platform**: Android (Java)
- **Backend**: Firebase (Authentication, Firestore)
- **UI Framework**: Material Design Components
- **Architecture**: MVC with Fragment-based navigation
- **Build System**: Gradle

### Key Components
- **Firebase Integration**: Real-time data synchronization
- **Session Management**: Secure user session handling
- **Navigation Drawer**: Easy app navigation
- **Fragment-based UI**: Modular screen management
- **Material Design**: Modern, consistent UI

## Java Files Description

### Core Activities

#### `MainActivity.java`
**Purpose**: Main application container and navigation hub
- Manages navigation drawer and fragment transactions
- Handles user session and authentication state
- Coordinates between different app sections
- Implements modern back navigation with `OnBackPressedDispatcher`

#### `LoginActivity.java`
**Purpose**: User authentication and session initialization
- Handles user login with email/password
- Validates user credentials with Firebase Auth
- Initializes user session upon successful login
- Provides password recovery navigation

#### `RegisterActivity.java`
**Purpose**: New user registration and account creation
- Validates registration input fields
- Creates new user accounts with Firebase Auth
- Stores user profile data in Firestore
- Handles registration success/error states

#### `ProfileActivity.java`
**Purpose**: User profile management and account settings
- Displays and updates user profile information
- Handles profile data synchronization with Firebase
- Provides logout functionality
- Manages user preferences and settings

#### `ExpenseHistoryActivity.java`
**Purpose**: Comprehensive expense transaction management
- Displays complete expense history with filtering
- Provides edit/delete functionality for transactions
- Implements date range filtering (All Time, This Month, This Week, Custom)
- Shows expense totals and category breakdowns

### Core Fragments

#### `HomeFragment.java`
**Purpose**: Main dashboard and financial overview
- Displays total income, expenses, and balance
- Shows recent transactions and budget status
- Provides quick action buttons for adding income/expenses
- Updates data in real-time from Firebase

#### `IncomeFragment.java`
**Purpose**: Income management and tracking
- Handles adding new income transactions
- Validates income data before saving
- Manages income categories and sources
- Provides income history and summaries

#### `ExpenseFragment.java`
**Purpose**: Expense logging and basic management
- Handles adding new expense transactions
- Manages expense categories (Food, Travel, Shopping, etc.)
- Validates expense data and amounts
- Provides expense entry forms with notes

#### `BudgetFragment.java`
**Purpose**: Budget setting, monitoring, and notifications
- Sets monthly budget limits with validation
- Tracks real-time budget usage and remaining amounts
- Provides smart notifications at 50%, 80%, 100% usage
- Supports budget editing and deletion with confirmation dialogs

#### `ReportFragment.java`
**Purpose**: Advanced financial analytics and comprehensive reporting
- **Multi-period Analysis**: Generate summaries for Today, This Week, This Month, This Year, or All Time
- **Interactive Charts**: Three chart types with animations and touch interactions
  - Pie chart for category-wise expense distribution
  - Bar chart for income vs expense comparison
  - Line chart for daily spending trends over time
- **Smart Filtering**: Filter reports by date range or specific expense categories
- **CSV Export**: Export filtered transaction data with complete details
- **Real-time Updates**: Instant chart and summary updates when filters change
- **Data Visualization**: Professional-grade financial analytics with MPAndroidChart library

### Data Models

#### `models/Transaction.java`
**Purpose**: Represents financial transactions (income/expense)
- Stores transaction details (title, amount, category, date, note)
- Includes transaction type identification
- Supports Firestore serialization
- Contains unique document ID for CRUD operations

#### `models/User.java`
**Purpose**: User profile and account information
- Stores user personal data and preferences
- Supports Firebase authentication integration
- Contains user metadata and timestamps
- Handles profile synchronization

### Utilities and Helpers

#### `FirebaseHelper.java`
**Purpose**: Centralized Firebase operations and data management
- Handles all Firebase Firestore operations
- Manages user authentication data
- Provides CRUD operations for transactions and budgets
- Implements callback-based async operations
- Includes advanced features like date range filtering

#### `SessionManager.java`
**Purpose**: Local session storage and user state management
- Stores user session data locally
- Manages login/logout state persistence
- Provides quick access to user information
- Handles session cleanup and security

#### `ExpenseAdapter.java`
**Purpose**: Custom adapter for displaying expense lists
- Renders expense items in ListView with Material Design
- Handles expense data formatting and display
- Supports transaction details and categorization
- Optimizes list performance and memory usage

### Configuration Files

#### `AndroidManifest.xml`
**Purpose**: App configuration and component declarations
- Declares all activities, services, and permissions
- Configures app themes and launch settings
- Defines activity hierarchies and parent relationships
- Sets up Firebase and other required permissions

#### `build.gradle (app level)`
**Purpose**: App-level build configuration and dependencies
- Manages Android SDK versions and build tools
- Declares Firebase and third-party library dependencies
- Configures build variants (debug/release)
- Sets up ProGuard rules for code obfuscation

#### `themes.xml`
**Purpose**: App theme and styling configuration
- Defines Material Design themes and color schemes
- Configures app-wide styling and appearance
- Sets up custom themes for different activities
- Manages color resources and design tokens

## Key Features Implementation

### Reports & Analytics System
- **Multi-period Analysis**: Financial summaries for Today, This Week, This Month, This Year, All Time
- **Advanced Visualization**: Three chart types (Pie, Bar, Line) with animations
- **Smart Filtering**: Filter by date range or expense categories with real-time updates
- **Export Capabilities**: CSV export with complete transaction details
- **Interactive Charts**: Touch-enabled charts with legends and professional styling
- **Trend Analysis**: Daily spending patterns and financial insights and color-coded status

### Transaction Management
- **CRUD Operations**: Complete create, read, update, delete functionality
- **Date Filtering**: Flexible date range queries
- **Category Organization**: Pre-defined and custom categories

### User Experience
- **Material Design**: Consistent, modern UI components
- **Responsive Layout**: Adapts to different screen sizes
- **Error Handling**: Comprehensive validation and user feedback
- **Performance**: Optimized data loading and caching

## Security Features
- **Firebase Authentication**: Secure user login/registration
- **Data Encryption**: Encrypted data transmission
- **Session Management**: Secure local session storage
- **Input Validation**: Comprehensive data validation

## Future Enhancements
- **Advanced Analytics**: AI-powered financial insights and predictions
- **Multi-currency Support**: Support for multiple currencies and exchange rates
- **Recurring Transactions**: Automated recurring income/expenses
- **Goal Setting**: Financial goals and savings targets with progress tracking
- **PDF Reports**: Enhanced report generation with PDF export
- **Investment Tracking**: Portfolio management and investment performance
- **Bill Reminders**: Automated bill payment reminders and notifications

## Getting Started

### Prerequisites
- Android Studio Arctic Fox or higher
- Java Development Kit (JDK) 17+
- Android SDK (API level 21+)
- Firebase project configuration

### Installation
1. Clone the repository
2. Configure Firebase project
3. Add `google-services.json` to app directory
4. Build and run the application

### Configuration
- Set up Firebase Authentication and Firestore
- Configure app signing keys for release builds
- Customize themes and colors as needed

## Support and Contributing

This application demonstrates modern Android development practices with Firebase integration, Material Design UI, and comprehensive financial management features. The codebase is structured for maintainability and extensibility, making it suitable for further development and customization.
