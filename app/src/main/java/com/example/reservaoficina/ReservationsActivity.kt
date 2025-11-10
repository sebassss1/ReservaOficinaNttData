package com.example.reservaoficina

import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ReservationsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reservations)

        val reservationsRecyclerView = findViewById<RecyclerView>(R.id.reservationsRecyclerView)
        reservationsRecyclerView.layoutManager = LinearLayoutManager(this)

        val reservations = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableArrayListExtra("RESERVATIONS_LIST", Reservation::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableArrayListExtra("RESERVATIONS_LIST")
        }

        if (reservations != null) {
            val adapter = ReservationAdapter(reservations)
            reservationsRecyclerView.adapter = adapter
        }
    }
}

