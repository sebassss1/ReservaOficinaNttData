package com.example.reservaoficina

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SeatAdapter(
    private val seats: List<String>,
    private var unavailableSeats: List<String>,
    private val onSeatClick: (String) -> Unit
) : RecyclerView.Adapter<SeatAdapter.SeatViewHolder>() {

    private var selectedPosition = RecyclerView.NO_POSITION

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SeatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_seat, parent, false)
        return SeatViewHolder(view)
    }

    override fun onBindViewHolder(holder: SeatViewHolder, position: Int) {
        val seat = seats[position]
        holder.seatTextView.text = seat.substringAfter(' ') // Show only the number

        when {
            unavailableSeats.contains(seat) -> {
                holder.itemView.setBackgroundResource(R.drawable.seat_unavailable_background)
                holder.itemView.isClickable = false
            }
            position == selectedPosition -> {
                holder.itemView.setBackgroundResource(R.drawable.seat_selected_background)
                holder.itemView.isClickable = true
            }
            else -> {
                holder.itemView.setBackgroundResource(R.drawable.seat_available_background)
                holder.itemView.isClickable = true
            }
        }

        holder.itemView.setOnClickListener {
            if (!unavailableSeats.contains(seat)) {
                val previousSelectedPosition = selectedPosition
                selectedPosition = holder.adapterPosition

                // Notify the adapter to refresh the previous and new selected items
                if (previousSelectedPosition != RecyclerView.NO_POSITION) {
                    notifyItemChanged(previousSelectedPosition)
                }
                notifyItemChanged(selectedPosition)
                onSeatClick(seat)
            }
        }
    }

    override fun getItemCount() = seats.size

    fun updateUnavailableSeats(newUnavailableSeats: List<String>) {
        unavailableSeats = newUnavailableSeats
        selectedPosition = RecyclerView.NO_POSITION // Reset selection when unavailable seats change
        notifyDataSetChanged()
    }

    class SeatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val seatTextView: TextView = itemView.findViewById(R.id.seatTextView)
    }
}