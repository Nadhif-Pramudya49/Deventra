package com.deventra.data

import com.deventra.R
import com.deventra.data.model.DemoEventRepository
import com.deventra.data.model.DrawableNames
import com.deventra.data.model.UiiVenueGalleryCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RealUiiAssetsAndGalleryTest {

    @Test
    fun noAiGeneratedPosterUrlsRemainInSeedEvents() {
        DemoEventRepository.allOrganizerSeedEvents.forEach { event ->
            assertFalse(
                "Event ${event.id} masih memakai URL gambar AI",
                event.posterUrl?.contains("aida-public", ignoreCase = true) == true
            )
            assertNotNull(
                "Drawable ${event.id} harus terdaftar di DrawableNames",
                DrawableNames.nameOf(event.localImageRes)
            )
            assertTrue(
                "Event ${event.id} harus memiliki galeri foto gedung UII",
                UiiVenueGalleryCatalog.photosFor(event).isNotEmpty()
            )
        }
    }

    @Test
    fun catalogContainsProfessionalUiiEventsWithDedicatedBuildingGalleries() {
        assertTrue(DemoEventRepository.allActiveEvents.size >= 10)

        val cyberSecurity = DemoEventRepository.findById("evt-popular-01")
        assertNotNull(cyberSecurity)
        assertTrue(cyberSecurity!!.title.contains("Cyber Security", ignoreCase = true))
        assertTrue(cyberSecurity.location.contains("Auditorium FTI Lantai 2", ignoreCase = true))
        val ftiPhotos = UiiVenueGalleryCatalog.photosFor(cyberSecurity)
        assertEquals(3, ftiPhotos.size)
        assertTrue(ftiPhotos.any { it.imageRes == R.drawable.uii_fti_depan })

        val futsal = DemoEventRepository.findById("evt-explore-05")
        assertNotNull(futsal)
        assertTrue(futsal!!.title.contains("Futsal", ignoreCase = true))
        assertTrue(futsal.location.contains("GOR Ki Bagoes Hadikoesoemo", ignoreCase = true))
        val gorPhotos = UiiVenueGalleryCatalog.photosFor(futsal)
        assertEquals(5, gorPhotos.size)
        assertTrue(gorPhotos.any { it.imageRes == R.drawable.uii_gor_dalam_2 })

        val fkSeminar = DemoEventRepository.findById("evt-explore-06")
        assertNotNull(fkSeminar)
        assertTrue(fkSeminar!!.description.length >= 100)

        val fhSeminar = DemoEventRepository.findById("evt-explore-07")
        assertNotNull(fhSeminar)
        assertTrue(fhSeminar!!.description.length >= 100)
    }
}
