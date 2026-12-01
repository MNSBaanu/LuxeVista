package com.example.luxevista.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.luxevista.BookingRepository;
import com.example.luxevista.R;
import com.example.luxevista.models.Booking;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    private Context context;
    private List<Booking> bookingList;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    public BookingAdapter(Context context, List<Booking> bookingList) {
        this.context = context;
        this.bookingList = bookingList;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookingList.get(position);
        
        holder.bookingItemNameTextView.setText(booking.getItemName());
        holder.bookingItemTypeTextView.setText(booking.getItemType());
        holder.bookingDateTextView.setText(dateFormat.format(booking.getStartDate()) +  " - " + dateFormat.format(booking.getEndDate()));
        holder.bookingPriceTextView.setText("LKR " + booking.getTotalPrice());
        holder.bookingStatusTextView.setText(booking.getStatus());
        
        // Set status color
        String status = booking.getStatus() != null ? booking.getStatus() : Booking.STATUS_PENDING;
        holder.bookingStatusTextView.setText(status);
        if (Booking.STATUS_APPROVED.equals(status) || Booking.STATUS_CONFIRMED.equals(status)) {
            holder.bookingStatusTextView.setTextColor(context.getResources().getColor(R.color.colorConfirmed));
        } else if (Booking.STATUS_PENDING.equals(status)) {
            holder.bookingStatusTextView.setTextColor(context.getResources().getColor(R.color.colorPending));
        } else {
            // cancelled or rejected
            holder.bookingStatusTextView.setTextColor(context.getResources().getColor(R.color.colorCancelled));
        }

        // Guests can cancel any booking that is still active
        boolean cancellable = Booking.STATUS_PENDING.equals(status)
                || Booking.STATUS_APPROVED.equals(status)
                || Booking.STATUS_CONFIRMED.equals(status);
        holder.cancelBookingButton.setVisibility(cancellable ? View.VISIBLE : View.GONE);
        holder.cancelBookingButton.setEnabled(true);

        // Cancelling keeps the booking as history, and frees the room/service atomically
        holder.cancelBookingButton.setOnClickListener(v -> {
            holder.cancelBookingButton.setEnabled(false);
            BookingRepository.updateStatus(booking.getId(), Booking.STATUS_CANCELLED)
                    .addOnSuccessListener(unused -> {
                        booking.setStatus(Booking.STATUS_CANCELLED);
                        int pos = holder.getBindingAdapterPosition();
                        if (pos != RecyclerView.NO_POSITION) {
                            notifyItemChanged(pos);
                        }
                    })
                    .addOnFailureListener(e -> {
                        holder.cancelBookingButton.setEnabled(true);
                        Toast.makeText(context, "Could not cancel booking: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    });
        });
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public class BookingViewHolder extends RecyclerView.ViewHolder {
        CardView bookingCardView;
        TextView bookingItemNameTextView, bookingItemTypeTextView, bookingDateTextView, 
                 bookingPriceTextView, bookingStatusTextView;
        Button cancelBookingButton;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            bookingCardView = itemView.findViewById(R.id.bookingCardView);
            bookingItemNameTextView = itemView.findViewById(R.id.bookingItemNameTextView);
            bookingItemTypeTextView = itemView.findViewById(R.id.bookingItemTypeTextView);
            bookingDateTextView = itemView.findViewById(R.id.bookingDateTextView);
            bookingPriceTextView = itemView.findViewById(R.id.bookingPriceTextView);
            bookingStatusTextView = itemView.findViewById(R.id.bookingStatusTextView);
            cancelBookingButton = itemView.findViewById(R.id.cancelBookingButton);
        }
    }
}
