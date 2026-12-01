package com.example.luxevista.models;

import java.util.Locale;

/** Totals over a set of bookings, for the admin analytics and reports screens. */
public class BookingSummary {

    private int total;
    private int pending;
    private int approved;
    private int rejected;
    private int cancelled;
    private double revenue;

    /** Adds one booking. Revenue only counts approved bookings. */
    public void add(String status, double totalPrice) {
        total++;
        if (BookingStatus.isApproved(status)) {
            approved++;
            revenue += totalPrice;
        } else if (Booking.STATUS_REJECTED.equals(status)) {
            rejected++;
        } else if (Booking.STATUS_CANCELLED.equals(status)) {
            cancelled++;
        } else {
            pending++;
        }
    }

    public int getTotal() { return total; }
    public int getPending() { return pending; }
    public int getApproved() { return approved; }
    public int getRejected() { return rejected; }
    public int getCancelled() { return cancelled; }
    public double getRevenue() { return revenue; }

    public String toText() {
        return String.format(Locale.US,
                "Total bookings: %d%nPending: %d%nApproved: %d%nRejected: %d%nCancelled: %d%n%nRevenue (approved): LKR %,.2f",
                total, pending, approved, rejected, cancelled, revenue);
    }
}
