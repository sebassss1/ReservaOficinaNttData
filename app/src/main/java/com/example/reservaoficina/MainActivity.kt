package com.example.reservaoficina

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// Refactored to use Long for date/time
class MainActivity : AppCompatActivity() {

    private lateinit var selectedDateTextView: TextView
    private lateinit var selectedTimeTextView: TextView
    private lateinit var seatRecyclerView: RecyclerView
    private lateinit var seatAdapter: SeatAdapter

    private val calendar = Calendar.getInstance()
    private var selectedSeat: String? = null
    private val reservations = mutableListOf<Reservation>()

    private val PREFS_NAME = "ReservaOficinaPrefs"
    private val RESERVATIONS_KEY = "reservations_set_v2"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        loadReservations()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        selectedDateTextView = findViewById(R.id.selectedDateTextView)
        selectedTimeTextView = findViewById(R.id.selectedTimeTextView)
        seatRecyclerView = findViewById(R.id.seatRecyclerView)

        val dateButton = findViewById<Button>(R.id.dateButton)
        val timeButton = findViewById<Button>(R.id.timeButton)
        val reserveButton = findViewById<Button>(R.id.reserveButton)
        val viewReservationsButton = findViewById<Button>(R.id.viewReservationsButton)

        setupSeatMap()
        
        // Set initial date and time to now, then update map
        updateDateLabel()
        updateTimeLabel()
        updateSeatMap()

        dateButton.setOnClickListener { showDatePickerDialog() }
        timeButton.setOnClickListener { showTimePickerDialog() }

        reserveButton.setOnClickListener {
            if (selectedSeat == null) {
                Toast.makeText(this, "Por favor, seleccione un asiento", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val normalizedTimeMillis = getNormalizedTime(calendar)
            val seat = selectedSeat!!

            val isAlreadyReserved = reservations.any { it.dateTimeMillis == normalizedTimeMillis && it.seat == seat }
            if (isAlreadyReserved) {
                Toast.makeText(this, "Este asiento ya está reservado para esta fecha y hora.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val reservation = Reservation(normalizedTimeMillis, seat)
            reservations.add(reservation)
            saveReservations()

            val formattedDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(calendar.time)
            val formattedTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(calendar.time)
            val reservationDetails = "Reserva confirmada:\nFecha: $formattedDate\nHora: $formattedTime\nAsiento: $seat"
            Toast.makeText(this, reservationDetails, Toast.LENGTH_LONG).show()

            updateSeatMap()
        }

        viewReservationsButton.setOnClickListener {
            val intent = Intent(this, ReservationsActivity::class.java)
            intent.putParcelableArrayListExtra("RESERVATIONS_LIST", ArrayList(reservations))
            startActivity(intent)
        }
    }

    private fun setupSeatMap() {
        seatRecyclerView.layoutManager = GridLayoutManager(this, 5)
        val seats = (1..20).map { "Asiento $it" }
        seatAdapter = SeatAdapter(seats, emptyList()) { seat ->
            selectedSeat = seat
        }
        seatRecyclerView.adapter = seatAdapter
    }

    private fun updateSeatMap() {
        val normalizedTimeMillis = getNormalizedTime(calendar)
        val unavailableSeats = reservations
            .filter { it.dateTimeMillis == normalizedTimeMillis }
            .map { it.seat }
        
        seatAdapter.updateUnavailableSeats(unavailableSeats)
        selectedSeat = null
    }

    private fun showDatePickerDialog() {
        val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            updateDateLabel()
            updateSeatMap()
        }
        DatePickerDialog(this, dateSetListener, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun showTimePickerDialog() {
        val timeSetListener = TimePickerDialog.OnTimeSetListener { _, hourOfDay, minute ->
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
            calendar.set(Calendar.MINUTE, minute)
            updateTimeLabel()
            updateSeatMap()
        }
        TimePickerDialog(this, timeSetListener, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
    }

    private fun updateDateLabel() {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        selectedDateTextView.text = "Fecha: ${sdf.format(calendar.time)}"
    }

    private fun updateTimeLabel() {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        selectedTimeTextView.text = "Hora: ${sdf.format(calendar.time)}"
    }

    private fun getNormalizedTime(cal: Calendar): Long {
        val tempCal = cal.clone() as Calendar
        tempCal.set(Calendar.SECOND, 0)
        tempCal.set(Calendar.MILLISECOND, 0)
        return tempCal.timeInMillis
    }

    private fun saveReservations() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val reservationSet = reservations.map { "${it.dateTimeMillis};${it.seat}" }.toSet()
        editor.putStringSet(RESERVATIONS_KEY, reservationSet)
        editor.apply()
    }

    private fun loadReservations() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val reservationSet = prefs.getStringSet(RESERVATIONS_KEY, null) ?: return
        val loadedReservations = reservationSet.mapNotNull {
            val parts = it.split(';')
            if (parts.size == 2) {
                parts[0].toLongOrNull()?.let { millis ->
                    Reservation(millis, parts[1])
                }
            } else {
                null
            }
        }
        reservations.clear()
        reservations.addAll(loadedReservations)
    }
}

