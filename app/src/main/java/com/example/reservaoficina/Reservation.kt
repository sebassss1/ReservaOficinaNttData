package com.example.reservaoficina

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Reservation(
    val dateTimeMillis: Long,
    val seat: String
) : Parcelable