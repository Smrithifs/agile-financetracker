package com.example.financetracker;

import android.content.Context;
import android.util.Log;
import com.example.financetracker.models.Transaction;
import com.example.financetracker.models.Budget;
import com.example.financetracker.models.User;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.ArrayList;

public class FirebaseHelper {
    private static final String TAG = "FirebaseHelper";
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private Context context;

    public FirebaseHelper(Context context) {
        this.context = context;
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
    }

    // Callback interfaces
    public interface BooleanCallback {
        void onCallback(boolean success);
    }

    public interface DoubleCallback {
        void onCallback(double value);
    }

    public interface StringListCallback {
        void onCallback(ArrayList<String> list);
    }

    public interface AuthCallback {
        void onCallback(boolean success, String message);
    }

    public interface UserCallback {
        void onCallback(User user);
    }

    // Method to insert a transaction
    public void insertTransaction(String title, double amount, String category, String type, String date, String note, BooleanCallback callback) {
        if (mAuth.getCurrentUser() == null) {
            callback.onCallback(false);
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        Transaction transaction = new Transaction(title, amount, category, type, date, note);
        
        db.collection("users").document(userId)
          .collection("transactions")
          .add(transaction)
          .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
              @Override
              public void onSuccess(DocumentReference documentReference) {
                  callback.onCallback(true);
              }
          })
          .addOnFailureListener(new OnFailureListener() {
              @Override
              public void onFailure(Exception e) {
                  Log.e(TAG, "Error adding transaction", e);
                  callback.onCallback(false);
              }
          });
    }

    // Method to save or update budget
    public void saveBudget(double amount, BooleanCallback callback) {
        if (mAuth.getCurrentUser() == null) {
            callback.onCallback(false);
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        Budget budget = new Budget(amount);
        
        // Check if budget exists, if so update, otherwise create
        db.collection("users").document(userId)
          .collection("budget")
          .limit(1)
          .get()
          .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
              @Override
              public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                  if (!queryDocumentSnapshots.isEmpty()) {
                      // Update existing budget
                      String budgetId = queryDocumentSnapshots.getDocuments().get(0).getId();
                      db.collection("users").document(userId)
                        .collection("budget")
                        .document(budgetId)
                        .set(budget)
                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void aVoid) {
                                callback.onCallback(true);
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(Exception e) {
                                Log.e(TAG, "Error updating budget", e);
                                callback.onCallback(false);
                            }
                        });
                  } else {
                      // Create new budget
                      db.collection("users").document(userId)
                        .collection("budget")
                        .add(budget)
                        .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                            @Override
                            public void onSuccess(DocumentReference documentReference) {
                                callback.onCallback(true);
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(Exception e) {
                                Log.e(TAG, "Error creating budget", e);
                                callback.onCallback(false);
                            }
                        });
                  }
              }
          })
          .addOnFailureListener(new OnFailureListener() {
              @Override
              public void onFailure(Exception e) {
                  Log.e(TAG, "Error checking budget", e);
                  callback.onCallback(false);
              }
          });
    }

    // Method to get total income
    public void getTotalIncome(DoubleCallback callback) {
        if (mAuth.getCurrentUser() == null) {
            callback.onCallback(0);
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId)
          .collection("transactions")
          .whereEqualTo("type", "income")
          .get()
          .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
              @Override
              public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                  double total = 0;
                  for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                      Double amount = document.getDouble("amount");
                      if (amount != null) {
                          total += amount;
                      }
                  }
                  callback.onCallback(total);
              }
          })
          .addOnFailureListener(new OnFailureListener() {
              @Override
              public void onFailure(Exception e) {
                  Log.e(TAG, "Error getting total income", e);
                  callback.onCallback(0);
              }
          });
    }

    // Method to get total expense
    public void getTotalExpense(DoubleCallback callback) {
        if (mAuth.getCurrentUser() == null) {
            callback.onCallback(0);
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId)
          .collection("transactions")
          .whereEqualTo("type", "expense")
          .get()
          .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
              @Override
              public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                  double total = 0;
                  for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                      Double amount = document.getDouble("amount");
                      if (amount != null) {
                          total += amount;
                      }
                  }
                  callback.onCallback(total);
              }
          })
          .addOnFailureListener(new OnFailureListener() {
              @Override
              public void onFailure(Exception e) {
                  Log.e(TAG, "Error getting total expense", e);
                  callback.onCallback(0);
              }
          });
    }

    // Method to get total expense for a specific category
    public void getCategoryExpense(String category, DoubleCallback callback) {
        if (mAuth.getCurrentUser() == null) {
            callback.onCallback(0);
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId)
          .collection("transactions")
          .whereEqualTo("type", "expense")
          .whereEqualTo("category", category)
          .get()
          .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
              @Override
              public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                  double total = 0;
                  for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                      Double amount = document.getDouble("amount");
                      if (amount != null) {
                          total += amount;
                      }
                  }
                  callback.onCallback(total);
              }
          })
          .addOnFailureListener(new OnFailureListener() {
              @Override
              public void onFailure(Exception e) {
                  Log.e(TAG, "Error getting category expense", e);
                  callback.onCallback(0);
              }
          });
    }

    // Method to get balance (Income - Expense)
    public void getBalance(DoubleCallback callback) {
        getTotalIncome(new DoubleCallback() {
            @Override
            public void onCallback(double income) {
                getTotalExpense(new DoubleCallback() {
                    @Override
                    public void onCallback(double expense) {
                        double balance = income - expense;
                        callback.onCallback(balance);
                    }
                });
            }
        });
    }

    // Method to get the current budget
    public void getBudget(DoubleCallback callback) {
        if (mAuth.getCurrentUser() == null) {
            callback.onCallback(0);
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId)
          .collection("budget")
          .limit(1)
          .get()
          .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
              @Override
              public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                  if (!queryDocumentSnapshots.isEmpty()) {
                      Double amount = queryDocumentSnapshots.getDocuments().get(0).getDouble("amount");
                      if (amount != null) {
                          callback.onCallback(amount);
                      } else {
                          callback.onCallback(0);
                      }
                  } else {
                      callback.onCallback(0);
                  }
              }
          })
          .addOnFailureListener(new OnFailureListener() {
              @Override
              public void onFailure(Exception e) {
                  Log.e(TAG, "Error getting budget", e);
                  callback.onCallback(0);
              }
          });
    }

    // Method to get all transactions as a list of strings
    public void getAllTransactions(StringListCallback callback) {
        if (mAuth.getCurrentUser() == null) {
            callback.onCallback(new ArrayList<>());
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId)
          .collection("transactions")
          .orderBy("timestamp", Query.Direction.DESCENDING)
          .get()
          .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
              @Override
              public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                  ArrayList<String> list = new ArrayList<>();
                  for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                      String title = document.getString("title");
                      Double amount = document.getDouble("amount");
                      String type = document.getString("type");
                      String date = document.getString("date");
                      
                      if (title != null && amount != null && type != null && date != null) {
                          list.add(type.toUpperCase() + ": " + title + " - ₹" + amount + " (" + date + ")");
                      }
                  }
                  callback.onCallback(list);
              }
          })
          .addOnFailureListener(new OnFailureListener() {
              @Override
              public void onFailure(Exception e) {
                  Log.e(TAG, "Error getting transactions", e);
                  callback.onCallback(new ArrayList<>());
              }
          });
    }

    // Authentication Methods
    
    // Register new user
    public void registerUser(String username, String email, String password, AuthCallback callback) {
        mAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                @Override
                public void onComplete(Task<AuthResult> task) {
                    if (task.isSuccessful()) {
                        // User registered successfully, save additional user data
                        String userId = mAuth.getCurrentUser().getUid();
                        User user = new User(userId, username, email);
                        
                        db.collection("users").document(userId)
                          .set(user)
                          .addOnCompleteListener(new OnCompleteListener<Void>() {
                              @Override
                              public void onComplete(Task<Void> task) {
                                  if (task.isSuccessful()) {
                                      callback.onCallback(true, "Registration successful");
                                  } else {
                                      callback.onCallback(false, "Failed to save user data");
                                  }
                              }
                          });
                    } else {
                        String errorMessage = task.getException() != null ? 
                            task.getException().getMessage() : "Registration failed";
                        callback.onCallback(false, errorMessage);
                    }
                }
            });
    }

    // Login user
    public void loginUser(String email, String password, AuthCallback callback) {
        mAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                @Override
                public void onComplete(Task<AuthResult> task) {
                    if (task.isSuccessful()) {
                        // Update last login time
                        String userId = mAuth.getCurrentUser().getUid();
                        db.collection("users").document(userId)
                          .update("lastLogin", com.google.firebase.firestore.FieldValue.serverTimestamp())
                          .addOnCompleteListener(new OnCompleteListener<Void>() {
                              @Override
                              public void onComplete(Task<Void> updateTask) {
                                  callback.onCallback(true, "Login successful");
                              }
                          });
                    } else {
                        String errorMessage = task.getException() != null ? 
                            task.getException().getMessage() : "Login failed";
                        callback.onCallback(false, errorMessage);
                    }
                }
            });
    }

    // Password recovery
    public void resetPassword(String email, AuthCallback callback) {
        mAuth.sendPasswordResetEmail(email)
            .addOnCompleteListener(new OnCompleteListener<Void>() {
                @Override
                public void onComplete(Task<Void> task) {
                    if (task.isSuccessful()) {
                        callback.onCallback(true, "Password reset email sent");
                    } else {
                        String errorMessage = task.getException() != null ? 
                            task.getException().getMessage() : "Failed to send reset email";
                        callback.onCallback(false, errorMessage);
                    }
                }
            });
    }

    // Logout user
    public void logoutUser() {
        mAuth.signOut();
    }

    // Get current user data
    public void getCurrentUser(UserCallback callback) {
        if (mAuth.getCurrentUser() == null) {
            callback.onCallback(null);
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId)
          .get()
          .addOnCompleteListener(new OnCompleteListener<com.google.firebase.firestore.DocumentSnapshot>() {
              @Override
              public void onComplete(Task<com.google.firebase.firestore.DocumentSnapshot> task) {
                  if (task.isSuccessful() && task.getResult().exists()) {
                      User user = task.getResult().toObject(User.class);
                      callback.onCallback(user);
                  } else {
                      callback.onCallback(null);
                  }
              }
          });
    }

    // Update user profile
    public void updateUserProfile(String username, AuthCallback callback) {
        if (mAuth.getCurrentUser() == null) {
            callback.onCallback(false, "User not logged in");
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId)
          .update("username", username)
          .addOnCompleteListener(new OnCompleteListener<Void>() {
              @Override
              public void onComplete(Task<Void> task) {
                  if (task.isSuccessful()) {
                      callback.onCallback(true, "Profile updated successfully");
                  } else {
                      String errorMessage = task.getException() != null ? 
                          task.getException().getMessage() : "Failed to update profile";
                      callback.onCallback(false, errorMessage);
                  }
              }
          });
    }

    // Check if user is logged in
    public boolean isUserLoggedIn() {
        return mAuth.getCurrentUser() != null;
    }

    // Additional Expense Management Methods
    
    // Get all transactions with date filtering
    public interface TransactionCallback {
        void onCallback(ArrayList<Transaction> transactions);
    }
    
    public void getAllTransactions(TransactionCallback callback) {
        if (mAuth.getCurrentUser() == null) {
            callback.onCallback(new ArrayList<>());
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).collection("transactions")
          .orderBy("date", com.google.firebase.firestore.Query.Direction.DESCENDING)
          .get()
          .addOnSuccessListener(queryDocumentSnapshots -> {
              ArrayList<Transaction> transactions = new ArrayList<>();
              for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                  Transaction transaction = doc.toObject(Transaction.class);
                  if (transaction != null) {
                      transaction.setId(doc.getId());
                      transactions.add(transaction);
                  }
              }
              callback.onCallback(transactions);
          })
          .addOnFailureListener(e -> {
              Log.e(TAG, "Error getting transactions", e);
              callback.onCallback(new ArrayList<>());
          });
    }

    // Get transactions by date range
    public void getTransactionsByDateRange(String startDate, String endDate, TransactionCallback callback) {
        if (mAuth.getCurrentUser() == null) {
            callback.onCallback(new ArrayList<>());
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).collection("transactions")
          .whereGreaterThanOrEqualTo("date", startDate)
          .whereLessThanOrEqualTo("date", endDate)
          .orderBy("date", com.google.firebase.firestore.Query.Direction.DESCENDING)
          .get()
          .addOnSuccessListener(queryDocumentSnapshots -> {
              ArrayList<Transaction> transactions = new ArrayList<>();
              for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                  Transaction transaction = doc.toObject(Transaction.class);
                  if (transaction != null) {
                      transaction.setId(doc.getId());
                      transactions.add(transaction);
                  }
              }
              callback.onCallback(transactions);
          })
          .addOnFailureListener(e -> {
              Log.e(TAG, "Error getting transactions by date range", e);
              callback.onCallback(new ArrayList<>());
          });
    }

    // Update transaction
    public void updateTransaction(String transactionId, Transaction transaction, BooleanCallback callback) {
        if (mAuth.getCurrentUser() == null) {
            callback.onCallback(false);
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).collection("transactions")
          .document(transactionId)
          .set(transaction)
          .addOnSuccessListener(aVoid -> callback.onCallback(true))
          .addOnFailureListener(e -> {
              Log.e(TAG, "Error updating transaction", e);
              callback.onCallback(false);
          });
    }

    // Delete transaction
    public void deleteTransaction(String transactionId, BooleanCallback callback) {
        if (mAuth.getCurrentUser() == null) {
            callback.onCallback(false);
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).collection("transactions")
          .document(transactionId)
          .delete()
          .addOnSuccessListener(aVoid -> callback.onCallback(true))
          .addOnFailureListener(e -> {
              Log.e(TAG, "Error deleting transaction", e);
              callback.onCallback(false);
          });
    }

    // Budget Management Methods
    
    // Delete budget
    public void deleteBudget(BooleanCallback callback) {
        if (mAuth.getCurrentUser() == null) {
            callback.onCallback(false);
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).collection("budget")
          .document("monthly_budget")
          .delete()
          .addOnSuccessListener(aVoid -> callback.onCallback(true))
          .addOnFailureListener(e -> {
              Log.e(TAG, "Error deleting budget", e);
              callback.onCallback(false);
          });
    }
}
