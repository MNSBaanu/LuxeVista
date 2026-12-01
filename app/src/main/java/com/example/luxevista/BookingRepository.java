package com.example.luxevista;

import androidx.annotation.NonNull;

import com.example.luxevista.models.Booking;
import com.example.luxevista.models.BookingStatus;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

/**
 * Booking writes that must stay consistent with the availability flag of the
 * booked room or service. Every method runs as a single Firestore transaction,
 * so a booking can never be saved without its item being locked (or released).
 */
public final class BookingRepository {

    private static final String ROOMS = "rooms";
    private static final String SERVICES = "services";
    private static final String BOOKINGS = "bookings";

    // Firestore field names. Room maps its flag to "isAvailable" through @PropertyName,
    // while Service has no annotation, so its getter isAvailable() is stored as "available".
    private static final String ROOM_AVAILABLE_FIELD = "isAvailable";
    private static final String SERVICE_AVAILABLE_FIELD = "available";

    private BookingRepository() {
    }

    private static String collectionFor(String itemType) {
        return Booking.TYPE_SERVICE.equals(itemType) ? SERVICES : ROOMS;
    }

    private static String availabilityFieldFor(String itemType) {
        return Booking.TYPE_SERVICE.equals(itemType) ? SERVICE_AVAILABLE_FIELD : ROOM_AVAILABLE_FIELD;
    }

    public static boolean isTerminal(String status) {
        return BookingStatus.isTerminal(status);
    }

    /** True if any pending or approved booking still points at this room or service. */
    public static Task<Boolean> hasActiveBookings(@NonNull String itemId) {
        return FirebaseFirestore.getInstance()
                .collection(BOOKINGS)
                .whereEqualTo("itemId", itemId)
                .get()
                .continueWith(task -> {
                    for (DocumentSnapshot doc : task.getResult().getDocuments()) {
                        if (BookingStatus.isActive(doc.getString("status"))) {
                            return true;
                        }
                    }
                    return false;
                });
    }

    /**
     * Saves the booking and marks the room/service unavailable, but only if it is still
     * available at the moment the transaction commits. Fails otherwise.
     */
    public static Task<Void> createBooking(@NonNull Booking booking) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference itemRef = db.collection(collectionFor(booking.getItemType()))
                .document(booking.getItemId());
        DocumentReference bookingRef = db.collection(BOOKINGS).document(booking.getId());
        String field = availabilityFieldFor(booking.getItemType());

        return db.runTransaction(transaction -> {
            DocumentSnapshot item = transaction.get(itemRef);
            if (!item.exists()) {
                throw new FirebaseFirestoreException("This item no longer exists.",
                        FirebaseFirestoreException.Code.NOT_FOUND);
            }
            if (!Boolean.TRUE.equals(item.getBoolean(field))) {
                throw new FirebaseFirestoreException("This item is no longer available.",
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            }
            transaction.set(bookingRef, booking);
            transaction.update(itemRef, field, false);
            return null;
        });
    }

    /**
     * Changes a booking's status. Moving a booking to rejected or cancelled also frees the
     * room/service again, in the same transaction. A booking that is already rejected or
     * cancelled is never released twice.
     */
    public static Task<Void> updateStatus(@NonNull String bookingId, @NonNull String newStatus) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference bookingRef = db.collection(BOOKINGS).document(bookingId);

        return db.runTransaction(transaction -> {
            // All reads must come before any write inside a transaction.
            DocumentSnapshot bookingSnap = transaction.get(bookingRef);
            if (!bookingSnap.exists()) {
                throw new FirebaseFirestoreException("Booking not found.",
                        FirebaseFirestoreException.Code.NOT_FOUND);
            }

            String currentStatus = bookingSnap.getString("status");
            String itemType = bookingSnap.getString("itemType");
            String itemId = bookingSnap.getString("itemId");

            boolean release = isTerminal(newStatus) && !isTerminal(currentStatus)
                    && itemType != null && itemId != null;

            DocumentReference itemRef = null;
            boolean itemExists = false;
            if (release) {
                itemRef = db.collection(collectionFor(itemType)).document(itemId);
                itemExists = transaction.get(itemRef).exists();
            }

            transaction.update(bookingRef, "status", newStatus);
            if (release && itemExists) {
                transaction.update(itemRef, availabilityFieldFor(itemType), true);
            }
            return null;
        });
    }
}
