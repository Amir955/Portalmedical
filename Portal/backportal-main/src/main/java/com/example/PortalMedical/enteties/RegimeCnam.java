package com.example.PortalMedical.enteties;

/**
 * The patient's CNAM scheme (the three filières of the Tunisian health insurance), or no CNAM cover.
 * Stored by constant name; the API uses the constant name too.
 */
public enum RegimeCnam {
	FILIERE_PUBLIQUE("Filière publique"),
	FILIERE_PRIVEE("Filière privée (médecin de famille)"),
	REMBOURSEMENT("Remboursement des frais"),
	NON_ASSURE("Non assuré CNAM");

	private final String label;

	RegimeCnam(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}
}
