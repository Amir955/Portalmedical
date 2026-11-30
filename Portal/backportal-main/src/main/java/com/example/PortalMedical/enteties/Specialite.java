package com.example.PortalMedical.enteties;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Medical specialties a doctor can practise. Labels follow the wording Tunisian patients already
 * meet on Med.tn (data from the Conseil National de l'Ordre des Médecins); the list keeps only
 * doctors' specialties that see patients by appointment in private practice.
 *
 * The database stores the constant name; the API uses {@link #getSlug()} (e.g. "cardiologue"),
 * which is also the value of the public search link (?specialite=cardiologue).
 * Order = display order: general practice first, then alphabetical.
 */
public enum Specialite {
	GENERALISTE("generaliste", "Médecin généraliste", null),
	ALLERGOLOGUE("allergologue", "Allergologue", null),
	ANESTHESISTE_REANIMATEUR("anesthesiste-reanimateur", "Anesthésiste-Réanimateur", null),
	ANGIOLOGUE("angiologue", "Angiologue", "Vaisseaux"),
	CARDIOLOGUE("cardiologue", "Cardiologue", "Cœur"),
	CHIRURGIEN_CARDIO_VASCULAIRE_THORACIQUE("chirurgien-cardio-vasculaire-thoracique", "Chirurgien Cardio-Vasculaire Thoracique", null),
	CHIRURGIEN_GENERALISTE("chirurgien-generaliste", "Chirurgien Généraliste", null),
	CHIRURGIEN_MAXILLO_FACIAL("chirurgien-maxillo-facial-stomatologue", "Chirurgien Maxillo-Facial Stomatologue", null),
	CHIRURGIEN_ORTHOPEDISTE_TRAUMATOLOGUE("chirurgien-orthopediste-traumatologue", "Chirurgien Orthopédiste Traumatologue", "Os et articulations"),
	CHIRURGIEN_PEDIATRIQUE("chirurgien-pediatrique", "Chirurgien Pédiatrique", null),
	CHIRURGIEN_PLASTICIEN("chirurgien-plasticien-esthetique", "Chirurgien Plasticien et Esthétique", null),
	CHIRURGIEN_VASCULAIRE("chirurgien-vasculaire", "Chirurgien Vasculaire", null),
	CHIRURGIEN_VISCERAL("chirurgien-visceral-digestif", "Chirurgien Viscéral et Digestif", null),
	DERMATOLOGUE("dermatologue", "Dermatologue", "Peau"),
	ENDOCRINOLOGUE_DIABETOLOGUE("endocrinologue-diabetologue", "Endocrinologue Diabétologue", "Diabète, thyroïde"),
	GASTRO_ENTEROLOGUE("gastro-enterologue", "Gastro-entérologue", "Appareil digestif"),
	GERIATRE("geriatre", "Gériatre", "Personnes âgées"),
	GYNECOLOGUE_OBSTETRICIEN("gynecologue-obstetricien", "Gynécologue Obstétricien", "Femme, grossesse"),
	HEMATOLOGUE("hematologue", "Hématologue", "Sang"),
	INFECTIOLOGUE("infectiologue", "Infectiologue", "Maladies infectieuses"),
	INTERNISTE("interniste", "Interniste", null),
	MEDECIN_ESTHETIQUE("medecin-esthetique", "Médecin Esthétique", null),
	MEDECIN_PHYSIQUE_READAPTATION("medecin-physique-readaptateur", "Médecin Physique Réadaptateur", "Rééducation"),
	MEDECIN_DU_SPORT("medecin-du-sport", "Médecin du Sport", null),
	MEDECIN_DU_TRAVAIL("medecin-du-travail", "Médecin du Travail", null),
	NEPHROLOGUE("nephrologue", "Néphrologue", "Reins"),
	NEUROCHIRURGIEN("neurochirurgien", "Neurochirurgien", null),
	NEUROLOGUE("neurologue", "Neurologue", "Cerveau et nerfs"),
	NUTRITIONNISTE("nutritionniste", "Médecin Nutritionniste", "Nutrition"),
	ONCOLOGUE("oncologue", "Oncologue", "Cancer"),
	OPHTALMOLOGISTE("ophtalmologiste", "Ophtalmologiste", "Yeux"),
	ORL("oto-rhino-laryngologiste-orl", "Oto-Rhino-Laryngologiste (ORL)", "Oreille, nez, gorge"),
	PEDIATRE("pediatre", "Pédiatre", "Enfant"),
	PEDOPSYCHIATRE("pedopsychiatre", "Pédopsychiatre", "Enfant et adolescent"),
	PNEUMOLOGUE("pneumologue", "Pneumologue", "Poumons"),
	PSYCHIATRE("psychiatre", "Psychiatre", "Troubles mentaux"),
	RADIOLOGUE("radiologue", "Radiologue", "Imagerie"),
	RADIOTHERAPEUTE("radiotherapeute", "Radiothérapeute", null),
	RHUMATOLOGUE("rhumatologue", "Rhumatologue", "Articulations"),
	UROLOGUE("urologue", "Urologue", "Voies urinaires");

	private final String slug;
	private final String label;
	private final String hint;

	Specialite(String slug, String label, String hint) {
		this.slug = slug;
		this.label = label;
		this.hint = hint;
	}

	@JsonValue
	public String getSlug() {
		return slug;
	}

	public String getLabel() {
		return label;
	}

	/** Plain-language area for patients (e.g. "Cœur"), or null. */
	public String getHint() {
		return hint;
	}

	/** Reads the API value; also accepts the constant name. Unknown values are rejected. */
	@JsonCreator
	public static Specialite fromSlug(String value) {
		if (value == null || value.trim().isEmpty()) {
			return null;
		}
		String cleaned = value.trim();
		for (Specialite specialite : values()) {
			if (specialite.slug.equalsIgnoreCase(cleaned) || specialite.name().equalsIgnoreCase(cleaned)) {
				return specialite;
			}
		}
		throw new IllegalArgumentException("Unknown specialty: " + value);
	}
}
