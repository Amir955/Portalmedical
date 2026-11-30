package com.example.PortalMedical.Services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.PortalMedical.DTO.UserDTO;
import com.example.PortalMedical.Repositories.UserRepository;
import com.example.PortalMedical.enteties.Role;
import com.example.PortalMedical.enteties.Specialite;
import com.example.PortalMedical.enteties.UserEntity;

/** A doctor's profile update keeps the letterhead fields and sends them back; others never get them. */
class UserServiceLetterheadTest {

	private UserServiceImpl serviceWith(UserEntity existing) {
		UserRepository repository = mock(UserRepository.class);
		when(repository.findById(existing.getId())).thenReturn(Optional.of(existing));
		when(repository.save(any(UserEntity.class))).thenAnswer(call -> call.getArgument(0));
		UserServiceImpl service = new UserServiceImpl();
		ReflectionTestUtils.setField(service, "userRepository", repository);
		return service;
	}

	private UserEntity account(Role role) {
		UserEntity user = new UserEntity();
		user.setId(1);
		user.setRole(role);
		user.setSpecialite(role == Role.Medecin ? Specialite.CARDIOLOGUE : null);
		return user;
	}

	private UserDTO update() {
		UserDTO dto = new UserDTO();
		dto.setId(1);
		dto.setNom("Gafsi");
		dto.setAdresseCabinet("  Avenue Habib Bourguiba  ");
		dto.setCodeCnam("12/34567");
		dto.setNumeroOrdre("98765");
		dto.setTitres("Ancien interne des hôpitaux");
		return dto;
	}

	@Test
	void doctorKeepsLetterhead() {
		UserDTO saved = serviceWith(account(Role.Medecin)).updateUser(update());
		assertEquals("Avenue Habib Bourguiba", saved.getAdresseCabinet());
		assertEquals("12/34567", saved.getCodeCnam());
		assertEquals("98765", saved.getNumeroOrdre());
		assertEquals("Ancien interne des hôpitaux", saved.getTitres());
		assertEquals(Specialite.CARDIOLOGUE, saved.getSpecialite());
	}

	@Test
	void secretaryNeverGetsLetterhead() {
		UserDTO saved = serviceWith(account(Role.Secretaire)).updateUser(update());
		assertNull(saved.getAdresseCabinet());
		assertNull(saved.getCodeCnam());
	}
}
