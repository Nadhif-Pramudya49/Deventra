package com.deventra.core.navigation

import com.deventra.data.model.UserAccount

private val routesWithoutSession = setOf(
    DeventraRoute.Splash.route,
    DeventraRoute.Login.route,
    DeventraRoute.Register.route,
    DeventraRoute.LupaPassword.route,
    DeventraRoute.PanduanLogin.route,
    // Dibaca dari database Room, tidak butuh sesi.
    DeventraRoute.TiketOffline.route
)

/**
 * Android bisa mematikan aplikasi di latar belakang lalu memulihkan layar terakhir tanpa data
 * (sesi dan data server hanya di memori). Layar yang butuh akun dialihkan ke Splash agar data
 * dimuat ulang, bukan menampilkan layar kosong atau crash.
 */
fun shouldRedirectToSplash(route: String?, currentUser: UserAccount?): Boolean =
    route != null && currentUser == null && route !in routesWithoutSession

/** Notifikasi yang diketuk baru dibuka setelah pengguna berada di layar utama (bukan Splash/Login). */
fun shouldOpenPendingTicket(route: String): Boolean = route !in routesWithoutSession
