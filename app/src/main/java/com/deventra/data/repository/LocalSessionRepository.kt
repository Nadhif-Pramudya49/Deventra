package com.deventra.data.repository

import com.deventra.R
import com.deventra.core.auth.AuthSessionToken
import com.deventra.core.auth.DemoAccounts
import com.deventra.core.auth.InMemorySessionTokenStore
import com.deventra.core.auth.SessionTokenStore
import com.deventra.core.time.DeventraDates
import com.deventra.data.model.DemoTicketCodes
import com.deventra.data.model.FaqItem
import com.deventra.data.model.NotificationCategories
import com.deventra.data.model.NotificationItem
import com.deventra.data.model.NotificationPreferences
import com.deventra.data.model.OrganizerVerificationRequest
import com.deventra.data.model.OrganizerVerificationStatus
import com.deventra.data.model.PrivacyPreferences
import com.deventra.data.model.UserAccount
import com.deventra.data.model.UserAccountStatus
import com.deventra.data.model.UserRole
import com.deventra.data.model.allows
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

sealed interface AuthResult {
    data class Success(val account: UserAccount) : AuthResult
    data class Error(val message: String) : AuthResult
}

private data class LocalCredentialRecord(
    val account: UserAccount,
    val password: String
)

/**
 * Repository lokal untuk simulasi sesi autentikasi, profil, notifikasi, pengaturan,
 * dan pengajuan verifikasi panitia sebelum integrasi backend produksi.
 */
object LocalSessionRepository : SessionRepository {

    val tokenStore: SessionTokenStore = InMemorySessionTokenStore()
    override val currentToken: StateFlow<AuthSessionToken?> = tokenStore.currentToken

    const val AVATAR_STITCH_URL =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuCoY30cEsp76sYyKKFPER67RCzlYm_O0Q5TGK7_rOoiGYSHKfoo1sf1FDI6POZGSTWTt5nfXpdTlTsmBRqJFQfJQ_twmCBedNe-6O5YgoThHowlHFL9BP7asQWusJ-BIKYBFMQpPvErLYIwPZzl12IWvkGD27Mkq3pXfsxQn79nTsMg62TF3-s7mP1ZAdE1zkwQ57usZXhLfoilqSkZYW1W5lnnKLrhmyBggj8yZsW6"

    private val defaultAccounts = listOf(
        LocalCredentialRecord(
            account = DemoAccounts.peserta.copy(
                avatarUrl = AVATAR_STITCH_URL,
                localAvatarRes = R.drawable.avatar_ahmad_fauzan
            ),
            password = "deventra123"
        ),
        LocalCredentialRecord(
            account = DemoAccounts.panitiaTerverifikasi.copy(
                avatarUrl = AVATAR_STITCH_URL,
                localAvatarRes = R.drawable.avatar_ahmad_fauzan
            ),
            password = "panitia123"
        ),
        LocalCredentialRecord(
            account = DemoAccounts.admin.copy(
                localAvatarRes = R.drawable.avatar_ahmad_fauzan
            ),
            password = "admin123"
        ),
        LocalCredentialRecord(
            account = UserAccount(
                id = "usr-mhs-02",
                name = "Siti Nurhaliza",
                nim = "21523042",
                email = "21523042@students.uii.ac.id",
                faculty = "Fakultas Teknologi Industri",
                role = UserRole.PANITIA,
                organizerStatus = OrganizerVerificationStatus.TERVERIFIKASI,
                organizationName = "HMTI UII",
                phoneNumber = "0813-2840-1122",
                bio = "Ketua Divisi Akademik HMTI Universitas Islam Indonesia.",
                studyProgram = "Teknik Industri",
                localAvatarRes = R.drawable.avatar_ahmad_fauzan,
                accountStatus = UserAccountStatus.AKTIF
            ),
            password = "deventra123"
        ),
        LocalCredentialRecord(
            account = UserAccount(
                id = "usr-mhs-03",
                name = "Muhammad Rizky",
                nim = "22523018",
                email = "22523018@students.uii.ac.id",
                faculty = "Fakultas Teknologi Industri",
                role = UserRole.PESERTA,
                organizerStatus = OrganizerVerificationStatus.MENUNGGU,
                organizationName = "HMIF UII",
                phoneNumber = "0857-2910-4455",
                bio = "Koordinator Divisi Workshop HMIF Universitas Islam Indonesia.",
                studyProgram = "Informatika",
                localAvatarRes = R.drawable.avatar_ahmad_fauzan,
                accountStatus = UserAccountStatus.AKTIF
            ),
            password = "deventra123"
        ),
        LocalCredentialRecord(
            account = UserAccount(
                id = "usr-mhs-04",
                name = "Aulia Rahmawati",
                nim = "21523089",
                email = "21523089@students.uii.ac.id",
                faculty = "Fakultas Teknik Desain Inovasi",
                role = UserRole.PESERTA,
                organizerStatus = OrganizerVerificationStatus.MENUNGGU,
                organizationName = "UKM Penalaran & Riset UII",
                phoneNumber = "0821-3880-7761",
                bio = "Sekretaris Umum UKM Penalaran & Riset UII.",
                studyProgram = "Teknik Sipil",
                localAvatarRes = R.drawable.avatar_ahmad_fauzan,
                accountStatus = UserAccountStatus.AKTIF
            ),
            password = "deventra123"
        ),
        LocalCredentialRecord(
            account = UserAccount(
                id = "usr-mhs-05",
                name = "Dimas Pratama",
                nim = "23523011",
                email = "23523011@students.uii.ac.id",
                faculty = "Fakultas Bisnis dan Ekonomika",
                role = UserRole.PESERTA,
                organizerStatus = OrganizerVerificationStatus.BELUM_MENGAJUKAN,
                phoneNumber = "0852-9012-3344",
                bio = "Mahasiswa Manajemen FBE UII yang aktif mengikuti seminar kewirausahaan.",
                studyProgram = "Manajemen",
                localAvatarRes = R.drawable.avatar_ahmad_fauzan,
                accountStatus = UserAccountStatus.AKTIF
            ),
            password = "deventra123"
        ),
        LocalCredentialRecord(
            account = UserAccount(
                id = "usr-mhs-06",
                name = "Zahra Amalia",
                nim = "23511072",
                email = "23511072@students.uii.ac.id",
                faculty = "Fakultas Teknik Desain Inovasi",
                role = UserRole.PESERTA,
                organizerStatus = OrganizerVerificationStatus.BELUM_MENGAJUKAN,
                phoneNumber = "0819-4402-9811",
                bio = "Mahasiswi Arsitektur FTDI UII.",
                studyProgram = "Arsitektur",
                localAvatarRes = R.drawable.avatar_ahmad_fauzan,
                accountStatus = UserAccountStatus.NONAKTIF
            ),
            password = "deventra123"
        )
    )

    private val registeredCredentials = defaultAccounts.toMutableList()

    // Seluruh notifikasi awal memang ditujukan kepada akun peserta demo; akun lain mulai tanpa notifikasi.
    private val initialNotifications = listOf(
        NotificationItem(
            id = "notif-1",
            recipientId = DemoAccounts.peserta.id,
            title = "Pengingat Acara Hari Ini",
            message = "Seminar Nasional Teknologi dan Inovasi dimulai pukul 08:30 WIB di Auditorium Kahar Muzakir UII.",
            timeAgo = "15 menit lalu",
            category = "Jadwal Acara",
            isRead = false
        ),
        NotificationItem(
            id = "notif-2",
            recipientId = DemoAccounts.peserta.id,
            title = "Tiket Digital Terbit",
            message = "Tiket #${DemoTicketCodes.code(88421)} untuk Seminar Nasional Teknologi dan Inovasi telah siap digunakan saat presensi.",
            timeAgo = "1 jam lalu",
            category = "Pendaftaran",
            isRead = false
        ),
        NotificationItem(
            id = "notif-3",
            recipientId = DemoAccounts.peserta.id,
            title = "Rekomendasi Cyber Security & AI",
            message = "Pendaftaran Seminar & Workshop Cyber Security dan AI di Auditorium FTI Lantai 2 masih terbuka dengan sisa 34 kursi.",
            timeAgo = "3 jam lalu",
            category = "Rekomendasi",
            isRead = false
        ),
        NotificationItem(
            id = "notif-4",
            recipientId = DemoAccounts.peserta.id,
            title = "E-Sertifikat Tersedia",
            message = "Sertifikat keikutsertaan Anda pada Talkshow Karier Digital sudah dapat diunduh melalui menu Sertifikat Saya.",
            timeAgo = "Kemarin",
            category = "Sertifikat",
            isRead = true
        ),
        NotificationItem(
            id = "notif-5",
            recipientId = DemoAccounts.peserta.id,
            title = "Pembaruan Kebijakan Kampus",
            message = "Pastikan menggunakan email resmi @students.uii.ac.id saat mendaftar kegiatan ber-SKPI UII.",
            timeAgo = "3 hari lalu",
            category = "Informasi UII",
            isRead = true
        )
    )

    val faqItems = listOf(
        FaqItem(
            id = "faq-1",
            question = "Bagaimana cara mendaftar acara kampus di Deventra?",
            answer = "Pilih acara dari Beranda atau Jelajahi, buka halaman Detail Acara, lalu tekan tombol Daftar Sekarang untuk mendapatkan tiket digital berisi kode QR."
        ),
        FaqItem(
            id = "faq-2",
            question = "Bagaimana cara mengaktifkan Mode Panitia?",
            answer = "Buka menu Profil lalu pilih Mode Panitia. Akun yang belum berstatus terverifikasi akan diarahkan untuk mengisi formulir Pengajuan Verifikasi Panitia dengan melampirkan SK organisasi/kepanitiaan."
        ),
        FaqItem(
            id = "faq-3",
            question = "Kapan e-sertifikat dapat diunduh setelah acara?",
            answer = "E-sertifikat diterbitkan otomatis oleh panitia penyelenggara setelah status presensi Anda tercatat hadir dan acara dinyatakan selesai."
        ),
        FaqItem(
            id = "faq-4",
            question = "Apa yang harus dilakukan jika lupa kata sandi akun UII?",
            answer = "Gunakan fitur Lupa Kata Sandi pada halaman Masuk dengan memasukkan email resmi @students.uii.ac.id atau @uii.ac.id untuk menerima tautan pemulihan."
        )
    )

    private val _currentUser = MutableStateFlow<UserAccount?>(null)
    override val currentUser: StateFlow<UserAccount?> = _currentUser.asStateFlow()

    /**
     * Memancarkan ID akun setiap kali akun aktif berganti (null saat logout). Dipakai ViewModel
     * bercakupan Activity untuk membuang state layar milik akun sebelumnya.
     */
    override val accountChanges: Flow<String?> = _currentUser
        .map { it?.id }
        .distinctUntilChanged()
        .drop(1)

    private val _allUsers = MutableStateFlow(registeredCredentials.map { it.account })
    override val allUsers: StateFlow<List<UserAccount>> = _allUsers.asStateFlow()

    private val _notifications = MutableStateFlow(initialNotifications)
    override val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _notificationPrefs = MutableStateFlow(NotificationPreferences())
    override val notificationPrefs: StateFlow<NotificationPreferences> = _notificationPrefs.asStateFlow()

    private val _privacyPrefs = MutableStateFlow(PrivacyPreferences())
    override val privacyPrefs: StateFlow<PrivacyPreferences> = _privacyPrefs.asStateFlow()

    // Preferensi tersimpan per akun; kedua StateFlow di atas selalu mencerminkan akun aktif.
    private val notificationPrefsByUser = MutableStateFlow<Map<String, NotificationPreferences>>(emptyMap())
    private val privacyPrefsByUser = MutableStateFlow<Map<String, PrivacyPreferences>>(emptyMap())

    /** Preferensi notifikasi seluruh akun (ID akun → preferensi), untuk disinkronkan ke server. */
    val notificationPrefsByUserState: StateFlow<Map<String, NotificationPreferences>> =
        notificationPrefsByUser.asStateFlow()

    /** Preferensi privasi seluruh akun (ID akun → preferensi), untuk disinkronkan ke server. */
    val privacyPrefsByUserState: StateFlow<Map<String, PrivacyPreferences>> = privacyPrefsByUser.asStateFlow()

    private val _verificationRequests =
        MutableStateFlow<Map<String, OrganizerVerificationRequest>>(emptyMap())

    /** Pengajuan verifikasi terakhir, dipetakan berdasarkan ID akun pemohon. */
    override val verificationRequests: StateFlow<Map<String, OrganizerVerificationRequest>> =
        _verificationRequests.asStateFlow()

    /** Satu-satunya jalur pergantian akun aktif agar preferensi dan token selalu ikut berganti. */
    private fun activateAccount(account: UserAccount?) {
        _notificationPrefs.value =
            account?.let { notificationPrefsByUser.value[it.id] } ?: NotificationPreferences()
        _privacyPrefs.value =
            account?.let { privacyPrefsByUser.value[it.id] } ?: PrivacyPreferences()
        if (account == null) {
            tokenStore.clear()
        } else {
            tokenStore.issueLocalToken(userId = account.id, role = account.role)
        }
        _currentUser.value = account
    }

    override fun login(email: String, password: String): AuthResult {
        val normalizedEmail = email.trim().lowercase()
        val matched = registeredCredentials.firstOrNull {
            it.account.email.lowercase() == normalizedEmail && it.password.isNotEmpty() && it.password == password
        } ?: return AuthResult.Error("Email UII atau kata sandi tidak sesuai.")

        if (matched.account.accountStatus == UserAccountStatus.NONAKTIF) {
            return AuthResult.Error("Akun Anda sedang dinonaktifkan oleh Administrator. Hubungi Direktorat Kemahasiswaan UII.")
        }

        activateAccount(matched.account)
        return AuthResult.Success(matched.account)
    }

    override fun register(
        name: String,
        nim: String,
        email: String,
        password: String,
        faculty: String,
        studyProgram: String,
        phoneNumber: String
    ): AuthResult {
        val normalizedEmail = email.trim().lowercase()
        if (registeredCredentials.any { it.account.email.lowercase() == normalizedEmail }) {
            return AuthResult.Error("Email UII tersebut sudah terdaftar. Silakan masuk.")
        }

        val newAccount = UserAccount(
            id = "usr-${registeredCredentials.size + 1}",
            name = name.trim(),
            nim = nim.trim(),
            email = normalizedEmail,
            faculty = faculty.trim(),
            studyProgram = studyProgram.trim(),
            phoneNumber = phoneNumber.trim(),
            role = UserRole.PESERTA,
            organizerStatus = OrganizerVerificationStatus.BELUM_MENGAJUKAN,
            avatarUrl = AVATAR_STITCH_URL,
            localAvatarRes = R.drawable.avatar_ahmad_fauzan
        )
        registeredCredentials.add(LocalCredentialRecord(newAccount, password))
        _allUsers.value = registeredCredentials.map { it.account }
        activateAccount(newAccount)
        return AuthResult.Success(newAccount)
    }

    override fun requestPasswordReset(email: String): Boolean {
        val normalized = email.trim().lowercase()
        return normalized.endsWith("@students.uii.ac.id") || normalized.endsWith("@uii.ac.id")
    }

    override fun updateProfile(
        name: String,
        faculty: String,
        studyProgram: String,
        phoneNumber: String,
        bio: String,
        avatarUrl: String?,
        updateAvatar: Boolean
    ): UserAccount? {
        val existing = _currentUser.value ?: return null
        val updated = existing.copy(
            name = name.trim(),
            faculty = faculty.trim(),
            studyProgram = studyProgram.trim(),
            phoneNumber = phoneNumber.trim(),
            bio = bio.trim(),
            avatarUrl = if (updateAvatar) avatarUrl else existing.avatarUrl,
            localAvatarRes = existing.localAvatarRes.takeIf { it != 0 } ?: R.drawable.avatar_ahmad_fauzan
        )
        updateStoredAccount(updated)
        _currentUser.value = updated
        return updated
    }

    override fun changePassword(oldPassword: String, newPassword: String): AuthResult {
        val existing = _currentUser.value
            ?: return AuthResult.Error("Sesi pengguna tidak ditemukan.")
        val index = registeredCredentials.indexOfFirst { it.account.id == existing.id }
        if (index == -1 || registeredCredentials[index].password != oldPassword) {
            return AuthResult.Error("Kata sandi saat ini tidak sesuai.")
        }
        registeredCredentials[index] = registeredCredentials[index].copy(password = newPassword)
        return AuthResult.Success(existing)
    }

    override fun submitOrganizerVerification(
        organizationName: String,
        position: String,
        facultyUnit: String,
        documentFileName: String,
        notes: String
    ): UserAccount? {
        val existing = _currentUser.value ?: return null
        val request = OrganizerVerificationRequest(
            organizationName = organizationName.trim(),
            position = position.trim(),
            facultyUnit = facultyUnit.trim(),
            documentFileName = documentFileName.trim(),
            notes = notes.trim(),
            submittedAt = DeventraDates.nowShortDateTime()
        )
        _verificationRequests.update { it + (existing.id to request) }

        val updated = existing.copy(
            organizerStatus = OrganizerVerificationStatus.MENUNGGU,
            organizationName = organizationName.trim()
        )
        updateStoredAccount(updated)
        _currentUser.value = updated
        LocalAdminRepository.syncSubmittedVerificationApplication(updated, request)
        return updated
    }

    override fun findUserById(userId: String): UserAccount? {
        return registeredCredentials.firstOrNull { it.account.id == userId }?.account
    }

    fun adminUpdateUserAccount(
        userId: String,
        transform: (UserAccount) -> UserAccount
    ): UserAccount? {
        val existing = findUserById(userId) ?: return null
        val updated = transform(existing)
        updateStoredAccount(updated)
        if (_currentUser.value?.id == userId) {
            _currentUser.value = updated
        }
        return updated
    }

    /** Hanya notifikasi milik akun aktif yang dapat ditandai dibaca. */
    override fun markNotificationRead(id: String) {
        markOwnNotificationsRead { it.id == id }
    }

    override fun markAllNotificationsRead() {
        markOwnNotificationsRead { true }
    }

    private fun markOwnNotificationsRead(matches: (NotificationItem) -> Boolean) {
        val activeId = _currentUser.value?.id ?: return
        _notifications.update { list ->
            list.map { item ->
                if (item.recipientId == activeId && matches(item)) item.copy(isRead = true) else item
            }
        }
    }

    /**
     * Menambahkan notifikasi, kecuali penerima telah mematikan kategorinya di Pengaturan Notifikasi.
     * @return `true` bila notifikasi benar-benar ditambahkan.
     */
    fun addNotification(item: NotificationItem): Boolean {
        val recipientPrefs = notificationPrefsByUser.value[item.recipientId] ?: NotificationPreferences()
        if (!recipientPrefs.allows(item.category)) return false
        _notifications.update { list ->
            listOf(item) + list
        }
        return true
    }

    /**
     * Meneruskan pesan Bantuan & Dukungan dari pengguna aktif ke seluruh Administrator sebagai notifikasi.
     * @return `false` bila tidak ada sesi aktif atau tidak ada Administrator penerima.
     */
    fun submitHelpRequest(subject: String, message: String): Boolean {
        val sender = _currentUser.value ?: return false
        val admins = _allUsers.value.filter { it.role == UserRole.ADMIN && it.id != sender.id }
        if (admins.isEmpty()) return false
        val senderLabel = buildString {
            append(sender.name)
            if (sender.nim.isNotBlank() && sender.nim != "-") append(" (${sender.nim})")
        }
        admins.forEach { admin ->
            addNotification(
                NotificationItem(
                    id = DeventraIds.next("notif-help-"),
                    recipientId = admin.id,
                    audienceRole = UserRole.ADMIN,
                    title = "Bantuan: ${subject.trim()}",
                    message = "$senderLabel • ${sender.email}: ${message.trim()}",
                    timeAgo = DeventraDates.nowShortDateTime(),
                    category = NotificationCategories.BANTUAN,
                    isRead = false
                )
            )
        }
        return true
    }

    override fun updateNotificationPrefs(prefs: NotificationPreferences) {
        val activeId = _currentUser.value?.id ?: return
        notificationPrefsByUser.update { it + (activeId to prefs) }
        _notificationPrefs.value = prefs
    }

    override fun updatePrivacyPrefs(prefs: PrivacyPreferences) {
        val activeId = _currentUser.value?.id ?: return
        privacyPrefsByUser.update { it + (activeId to prefs) }
        _privacyPrefs.value = prefs
    }

    /** Mengakhiri sesi tanpa menghapus data akun mana pun. */
    override fun logout() {
        activateAccount(null)
    }

    /**
     * Ganti daftar akun dengan data server. Kata sandi lokal akun yang sudah dikenal dipertahankan
     * (untuk mode lokal); akun yang hanya ada di server tidak punya sandi lokal dan hanya bisa masuk
     * lewat Supabase Auth.
     */
    internal fun replaceUsers(users: List<UserAccount>) {
        val passwords = registeredCredentials.associate { it.account.id to it.password }
        registeredCredentials.clear()
        registeredCredentials.addAll(users.map { LocalCredentialRecord(it, passwords[it.id].orEmpty()) })
        _allUsers.value = registeredCredentials.map { it.account }
        val active = _currentUser.value ?: return
        users.firstOrNull { it.id == active.id }?.let { _currentUser.value = it }
    }

    internal fun replaceNotifications(items: List<NotificationItem>) {
        _notifications.value = items
    }

    internal fun replaceNotificationPrefs(prefsByUser: Map<String, NotificationPreferences>) {
        notificationPrefsByUser.value = prefsByUser
        _currentUser.value?.let { _notificationPrefs.value = prefsByUser[it.id] ?: NotificationPreferences() }
    }

    internal fun replacePrivacyPrefs(prefsByUser: Map<String, PrivacyPreferences>) {
        privacyPrefsByUser.value = prefsByUser
        _currentUser.value?.let { _privacyPrefs.value = prefsByUser[it.id] ?: PrivacyPreferences() }
    }

    internal fun replaceVerificationRequests(requests: Map<String, OrganizerVerificationRequest>) {
        _verificationRequests.value = requests
    }

    /** Tambahkan akun yang baru didaftarkan lewat Supabase Auth (tanpa sandi lokal). */
    internal fun addRemoteRegisteredAccount(account: UserAccount) {
        if (registeredCredentials.any { it.account.id == account.id }) return
        registeredCredentials.add(LocalCredentialRecord(account, ""))
        _allUsers.value = registeredCredentials.map { it.account }
    }

    /** Aktifkan akun yang sudah diautentikasi Supabase; sandi sudah diperiksa di server. */
    internal fun activateRemoteAccount(account: UserAccount) {
        addRemoteRegisteredAccount(account)
        activateAccount(account)
    }

    fun resetToSeed() {
        registeredCredentials.clear()
        registeredCredentials.addAll(defaultAccounts)
        _allUsers.value = registeredCredentials.map { it.account }
        notificationPrefsByUser.value = emptyMap()
        privacyPrefsByUser.value = emptyMap()
        activateAccount(null)
        _notifications.value = initialNotifications
        _verificationRequests.value = emptyMap()
    }

    private fun updateStoredAccount(updated: UserAccount) {
        val idx = registeredCredentials.indexOfFirst { it.account.id == updated.id }
        if (idx >= 0) {
            registeredCredentials[idx] = registeredCredentials[idx].copy(account = updated)
        }
        _allUsers.value = registeredCredentials.map { it.account }
    }
}
