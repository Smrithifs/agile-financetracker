package com.example.financetracker;

import android.content.Context;
import android.util.Log;
import com.example.financetracker.models.Transaction;
import com.example.financetracker.models.Budget;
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
        
        // Sign in anonymously if not authenticated
        if (mAuth.getCurrentUser() == null) {
            signInAnonymously();
        }
    }

    private void signInAnonymously() {
        mAuth.signInAnonymously()
            .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                @Override
                public void onComplete(Task<AuthResult> task) {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Anonymous sign-in successful");
                    } else {
                        Log.e(TAG, "Anonymous sign-in failed", task.getException());
                    }
                }
            });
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
                          list.add(type.toUpperCase() + ": " + title + " - $" + amount + " (" + date + ")");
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
}
