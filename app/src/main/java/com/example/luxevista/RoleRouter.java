package com.example.luxevista;

import android.app.Activity;
import android.content.Intent;

/** Sends an already signed-in user to the right home screen, based on the role stored in Firestore. */
public final class RoleRouter {

    private RoleRouter() {
    }

    /**
     * Opens AdminActivity for "Admin" and HomeActivity for everyone else, then finishes the
     * calling activity. If there is no signed-in user or the profile can't be read, nothing
     * is opened and onFailure runs instead.
     */
    public static void openHome(Activity from, Runnable onFailure) {
        openHome(from, null, onFailure);
    }

    /** Same as {@link #openHome(Activity, Runnable)}, running onSuccess just before the home screen opens. */
    public static void openHome(Activity from, Runnable onSuccess, Runnable onFailure) {
        String uid = FirebaseManager.getInstance().getCurrentUserId();
        if (uid == null) {
            onFailure.run();
            return;
        }
        FirebaseManager.getInstance().getFirestore()
                .collection("users").document(uid)
                .get()
                .addOnSuccessListener(document -> {
                    if (!document.exists()) {
                        onFailure.run();
                        return;
                    }
                    Class<?> target = "Admin".equals(document.getString("role"))
                            ? AdminActivity.class : HomeActivity.class;
                    if (onSuccess != null) {
                        onSuccess.run();
                    }
                    Intent intent = new Intent(from, target);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    from.startActivity(intent);
                    from.finish();
                })
                .addOnFailureListener(e -> onFailure.run());
    }
}
