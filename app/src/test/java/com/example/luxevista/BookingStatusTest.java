package com.example.luxevista;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.luxevista.models.Booking;
import com.example.luxevista.models.BookingStatus;
import com.example.luxevista.models.BookingSummary;

import org.junit.Test;

public class BookingStatusTest {

    @Test
    public void rejectedCancelledAndCompletedAreTerminal() {
        assertTrue(BookingStatus.isTerminal(Booking.STATUS_REJECTED));
        assertTrue(BookingStatus.isTerminal(Booking.STATUS_CANCELLED));
        assertTrue(BookingStatus.isTerminal(Booking.STATUS_COMPLETED));
        assertFalse(BookingStatus.isCancellable(Booking.STATUS_COMPLETED));
        assertFalse(BookingStatus.isTerminal(Booking.STATUS_PENDING));
        assertFalse(BookingStatus.isTerminal(Booking.STATUS_APPROVED));
        assertFalse(BookingStatus.isTerminal(null));
    }

    @Test
    public void legacyConfirmedCountsAsApproved() {
        assertTrue(BookingStatus.isApproved(Booking.STATUS_APPROVED));
        assertTrue(BookingStatus.isApproved(Booking.STATUS_CONFIRMED));
        assertFalse(BookingStatus.isApproved(Booking.STATUS_PENDING));
    }

    @Test
    public void missingStatusIsTreatedAsPending() {
        assertTrue(BookingStatus.isPending(null));
        assertTrue(BookingStatus.isActive(null));
    }

    @Test
    public void onlyActiveBookingsCanBeCancelled() {
        assertTrue(BookingStatus.isCancellable(Booking.STATUS_PENDING));
        assertTrue(BookingStatus.isCancellable(Booking.STATUS_APPROVED));
        assertTrue(BookingStatus.isCancellable(Booking.STATUS_CONFIRMED));
        assertFalse(BookingStatus.isCancellable(Booking.STATUS_REJECTED));
        assertFalse(BookingStatus.isCancellable(Booking.STATUS_CANCELLED));
    }

    @Test
    public void summaryCountsStatusesAndOnlyApprovedRevenue() {
        BookingSummary summary = new BookingSummary();
        summary.add(Booking.STATUS_PENDING, 100);
        summary.add(Booking.STATUS_APPROVED, 200);
        summary.add(Booking.STATUS_CONFIRMED, 300);
        summary.add(Booking.STATUS_REJECTED, 400);
        summary.add(Booking.STATUS_CANCELLED, 500);
        summary.add(null, 600);

        assertEquals(6, summary.getTotal());
        assertEquals(2, summary.getPending());
        assertEquals(2, summary.getApproved());
        assertEquals(1, summary.getRejected());
        assertEquals(1, summary.getCancelled());
        assertEquals(500.0, summary.getRevenue(), 0.001);
        assertTrue(summary.toText().contains("Total bookings: 6"));
    }

    @Test
    public void newBookingRecordsCreationTime() {
        Booking booking = new Booking("id", "user", "item", Booking.TYPE_ROOM, "Room",
                null, null, 10, Booking.STATUS_PENDING);
        assertTrue(booking.getCreatedAt() != null);
    }
}
