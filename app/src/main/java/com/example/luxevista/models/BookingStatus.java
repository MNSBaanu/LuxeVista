package com.example.luxevista.models;

/** Helpers for booking status strings, kept free of Android/Firebase types so they are unit-testable. */
public final class BookingStatus {

    private BookingStatus() {
    }

    /** A rejected, cancelled or completed booking no longer holds its room or service. */
    public static boolean isTerminal(String status) {
        return Booking.STATUS_REJECTED.equals(status) || Booking.STATUS_CANCELLED.equals(status)
                || Booking.STATUS_COMPLETED.equals(status);
    }

    /** "confirmed" is the value older app versions wrote for what is now "approved". */
    public static boolean isApproved(String status) {
        return Booking.STATUS_APPROVED.equals(status) || Booking.STATUS_CONFIRMED.equals(status);
    }

    public static boolean isPending(String status) {
        return status == null || Booking.STATUS_PENDING.equals(status);
    }

    /** True while the booking still holds its room or service (pending or approved). */
    public static boolean isActive(String status) {
        return isPending(status) || isApproved(status);
    }

    /** Guests may cancel any booking that is still active. */
    public static boolean isCancellable(String status) {
        return isActive(status);
    }
}
