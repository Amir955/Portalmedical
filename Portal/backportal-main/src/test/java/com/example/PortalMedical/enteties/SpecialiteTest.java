package com.example.PortalMedical.enteties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.example.PortalMedical.DTO.UserDTO;
import com.fasterxml.jackson.databind.ObjectMapper;

class SpecialiteTest {

	@Test
	void slugsAreUniqueAndUrlSafe() {
		Set<String> slugs = new HashSet<>();
		for (Specialite s : Specialite.values()) {
			assertTrue(s.getSlug().matches("[a-z]+(-[a-z]+)*"), s.getSlug());
			assertTrue(slugs.add(s.getSlug()), "duplicate " + s.getSlug());
		}
	}

	@Test
	void generalPracticeFirstThenAlphabetical() {
		Specialite[] all = Specialite.values();
		assertEquals(Specialite.GENERALISTE, all[0]);
		java.text.Collator fr = java.text.Collator.getInstance(java.util.Locale.FRENCH);
		fr.setStrength(java.text.Collator.PRIMARY);
		for (int i = 2; i < all.length; i++) {
			assertTrue(fr.compare(all[i - 1].getLabel(), all[i].getLabel()) < 0,
					all[i - 1].getLabel() + " should come before " + all[i].getLabel());
		}
	}

	@Test
	void readsSlugOrConstantName() {
		assertEquals(Specialite.CARDIOLOGUE, Specialite.fromSlug("cardiologue"));
		assertEquals(Specialite.ORL, Specialite.fromSlug("ORL"));
		assertNull(Specialite.fromSlug(" "));
		assertThrows(IllegalArgumentException.class, () -> Specialite.fromSlug("astrologue"));
	}

	@Test
	void jsonUsesTheSlug() throws Exception {
		ObjectMapper mapper = new ObjectMapper();
		UserDTO user = mapper.readValue("{\"nom\":\"X\",\"specialite\":\"gynecologue-obstetricien\"}", UserDTO.class);
		assertEquals(Specialite.GYNECOLOGUE_OBSTETRICIEN, user.getSpecialite());
		assertTrue(mapper.writeValueAsString(user).contains("\"specialite\":\"gynecologue-obstetricien\""));
	}
}
