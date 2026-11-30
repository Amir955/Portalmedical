package com.example.PortalMedical.enteties;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Specialties a doctor or dentist can practise, as Tunisian patients meet them on Med.tn (data from
 * the Ordre des Médecins and the Ordre des Médecins Dentistes), including the sub-specialty titles
 * doctors use (Proctologue, Sénologue...).
 *
 * Left out on purpose: labs and imaging centres; professions that are not doctors or dentists
 * (kiné, psychologue, sage-femme, orthophoniste...); non-clinical or hospital-only fields
 * (biologie, épidémiologie, urgences, médecine légale, santé publique...); practices that are not
 * recognised specialties (homéopathie, médecine douce, anti-âge...); exact duplicates
 * (Cancérologue = Oncologue, Diabétologue / Endocrinologue = Endocrinologue Diabétologue).
 * "Médecin de famille" is a CNAM scheme, not a specialty: it is a keyword of Médecin généraliste.
 *
 * The database stores the constant name - never rename a constant. The API uses
 * {@link #getSlug()} (e.g. "cardiologue"), also used in search links (?specialite=cardiologue).
 * Order = display order: general practice first, then alphabetical by label.
 */
public enum Specialite {
	GENERALISTE("generaliste", "Médecin généraliste", null, "médecin de famille médecine générale"),
	ADDICTOLOGUE("addictologue", "Addictologue", "Addictions", "tabac alcool drogue sevrage"),
	ALGOLOGUE("algologue", "Algologue", "Douleur", "douleur chronique"),
	ALLERGOLOGUE("allergologue", "Allergologue", "Allergies", "allergie asthme"),
	ANDROLOGUE("andrologue", "Andrologue", "Santé masculine", "fertilité homme"),
	ANESTHESISTE_REANIMATEUR("anesthesiste-reanimateur", "Anesthésiste-Réanimateur", null, "anesthésie réanimation"),
	ANGIOLOGUE("angiologue", "Angiologue", "Vaisseaux", "varices veines doppler"),
	CARDIOLOGUE("cardiologue", "Cardiologue", "Cœur", "tension hypertension échographie cardiaque"),
	CARDIOLOGUE_PEDIATRIQUE("cardiologue-pediatrique", "Cardiologue Pédiatrique", "Cœur de l'enfant", "enfant bébé"),
	CHIRURGIEN_ARTHROSCOPIQUE("chirurgien-arthroscopique-sport", "Chirurgien Arthroscopique et du Sport", "Genou, épaule", "arthroscopie ligament ménisque sport"),
	CHIRURGIEN_BUCCAL("chirurgien-buccal", "Chirurgien Buccal", "Bouche, dents", "dentaire dent de sagesse extraction implant"),
	CHIRURGIEN_CANCEROLOGUE("chirurgien-cancerologue", "Chirurgien Cancérologue", "Cancer", "oncologue chirurgie carcinologique"),
	CHIRURGIEN_CAPILLAIRE("chirurgien-capillaire", "Chirurgien Capillaire", "Cheveux", "greffe de cheveux calvitie"),
	CHIRURGIEN_CARDIO_VASCULAIRE_THORACIQUE("chirurgien-cardio-vasculaire-thoracique", "Chirurgien Cardio-Vasculaire Thoracique", "Cœur, vaisseaux", "chirurgie cardiaque"),
	CHIRURGIEN_OBESITE("chirurgien-obesite", "Chirurgien de l'Obésité", "Obésité", "bariatrique sleeve bypass anneau poids"),
	CHIRURGIEN_GENERALISTE("chirurgien-generaliste", "Chirurgien Généraliste", null, "chirurgie"),
	CHIRURGIEN_MAXILLO_FACIAL("chirurgien-maxillo-facial-stomatologue", "Chirurgien Maxillo-Facial Stomatologue", "Visage, mâchoire", "stomatologie dent de sagesse"),
	CHIRURGIEN_ORTHOPEDISTE_PEDIATRIQUE("chirurgien-orthopediste-pediatrique", "Chirurgien Orthopédiste Pédiatrique", "Os de l'enfant", "enfant orthopédie"),
	CHIRURGIEN_ORTHOPEDISTE_TRAUMATOLOGUE("chirurgien-orthopediste-traumatologue", "Chirurgien Orthopédiste Traumatologue", "Os et articulations", "orthopédie fracture genou épaule hanche"),
	CHIRURGIEN_PEDIATRIQUE("chirurgien-pediatrique", "Chirurgien Pédiatrique", "Enfant", "chirurgie infantile"),
	CHIRURGIEN_PLASTICIEN("chirurgien-plasticien-esthetique", "Chirurgien Plasticien et Esthétique", "Esthétique, reconstruction", "chirurgie esthétique plastique réparatrice"),
	CHIRURGIEN_THORACIQUE("chirurgien-thoracique", "Chirurgien Thoracique", "Poumons, thorax", "chirurgie thoracique"),
	CHIRURGIEN_VASCULAIRE("chirurgien-vasculaire", "Chirurgien Vasculaire", "Artères, veines", "varices"),
	CHIRURGIEN_VISCERAL("chirurgien-visceral-digestif", "Chirurgien Viscéral et Digestif", "Appareil digestif", "hernie vésicule appendicite obésité"),
	DERMATOLOGUE("dermatologue", "Dermatologue", "Peau", "cheveux ongles acné vénérologue"),
	ENDOCRINOLOGUE_DIABETOLOGUE("endocrinologue-diabetologue", "Endocrinologue Diabétologue", "Diabète, thyroïde", "hormones diabétologue endocrinologue"),
	ENDODONTISTE("endodontiste", "Endodontiste", "Racines des dents", "dentaire dentiste dévitalisation canal"),
	GASTRO_ENTEROLOGUE("gastro-enterologue", "Gastro-entérologue", "Appareil digestif", "foie estomac côlon endoscopie coloscopie"),
	GENETICIEN("geneticien", "Généticien", "Maladies héréditaires", "génétique"),
	GERIATRE("geriatre", "Gériatre", "Personnes âgées", "vieillissement"),
	GYNECOLOGUE_OBSTETRICIEN("gynecologue-obstetricien", "Gynécologue Obstétricien", "Femme, grossesse", "gynécologue gynécologie obstétrique accouchement fertilité"),
	HEMATOLOGUE("hematologue", "Hématologue", "Sang", "anémie"),
	HEPATOLOGUE("hepatologue", "Hépatologue", "Foie", "hépatite cirrhose"),
	IMMUNOLOGISTE("immunologiste", "Immunologiste", "Immunité", "maladies auto-immunes"),
	IMPLANTOLOGUE("implantologue", "Implantologue", "Implants dentaires", "dentaire dentiste implant"),
	INFECTIOLOGUE("infectiologue", "Infectiologue", "Maladies infectieuses", "infection"),
	INTERNISTE("interniste", "Interniste", null, "médecine interne hypertension"),
	MEDECIN_DENTISTE("medecin-dentiste", "Médecin Dentiste", "Dents", "dentaire dentiste chirurgien-dentiste soins carie détartrage"),
	MEDECIN_DU_SOMMEIL("medecin-du-sommeil", "Médecin du Sommeil", "Sommeil", "apnée insomnie ronflement"),
	MEDECIN_DU_SPORT("medecin-du-sport", "Médecin du Sport", null, "sport"),
	MEDECIN_DU_TRAVAIL("medecin-du-travail", "Médecin du Travail", null, "travail"),
	MEDECIN_ESTHETIQUE("medecin-esthetique", "Médecin Esthétique", null, "botox laser injections"),
	MEDECIN_HEMODIALYSEUR("medecin-hemodialyseur", "Médecin Hémodialyseur", "Dialyse", "hémodialyse reins"),
	MEDECIN_NUCLEAIRE("medecin-nucleaire", "Médecin Nucléaire", "Scintigraphie", "médecine nucléaire"),
	NUTRITIONNISTE("nutritionniste", "Médecin Nutritionniste", "Nutrition", "régime poids obésité diététique"),
	MEDECIN_PHYSIQUE_READAPTATION("medecin-physique-readaptateur", "Médecin Physique Réadaptateur", "Rééducation", "réadaptation"),
	NEONATOLOGISTE("neonatologiste", "Néonatologiste", "Nouveau-né", "bébé prématuré"),
	NEPHROLOGUE("nephrologue", "Néphrologue", "Reins", "dialyse"),
	NEUROCHIRURGIEN("neurochirurgien", "Neurochirurgien", "Cerveau, colonne", "dos hernie discale rachis"),
	NEUROLOGUE("neurologue", "Neurologue", "Cerveau et nerfs", "épilepsie migraine"),
	NEUROPEDIATRE("neuropediatre", "Neuropédiatre", "Cerveau de l'enfant", "enfant épilepsie"),
	NEUROPHYSIOLOGISTE("neurophysiologiste", "Neurophysiologiste", "Examens des nerfs", "emg eeg électromyogramme électroencéphalogramme"),
	NEUROPSYCHIATRE("neuropsychiatre", "Neuropsychiatre", "Cerveau, troubles mentaux", "psychiatre neurologue"),
	ONCOLOGUE("oncologue", "Oncologue", "Cancer", "cancérologue chimiothérapie"),
	OPHTALMOLOGISTE("ophtalmologiste", "Ophtalmologiste", "Yeux", "ophtalmologue vue"),
	ORTHODONTISTE("orthodontiste", "Orthodontiste", "Alignement des dents", "dentaire dentiste appareil dentaire bagues"),
	ORL("oto-rhino-laryngologiste-orl", "Oto-Rhino-Laryngologiste (ORL)", "Oreille, nez, gorge", "audition sinus cervico-facial"),
	PARODONTISTE("parodontiste", "Parodontiste", "Gencives", "dentaire dentiste implant"),
	PEDIATRE("pediatre", "Pédiatre", "Enfant", "bébé nourrisson"),
	PEDODONTISTE("pedodontiste", "Pédodontiste", "Dents de l'enfant", "dentaire dentiste enfant"),
	PEDOPSYCHIATRE("pedopsychiatre", "Pédopsychiatre", "Enfant et adolescent", "psychiatre enfant"),
	PHLEBOLOGUE("phlebologue", "Phlébologue", "Veines", "varices"),
	PNEUMOLOGUE("pneumologue", "Pneumologue", "Poumons", "asthme apnée tabac"),
	PROCTOLOGUE("proctologue", "Proctologue", "Anus, rectum", "hémorroïdes fissure"),
	PSYCHIATRE("psychiatre", "Psychiatre", "Troubles mentaux", "dépression anxiété"),
	RADIOLOGUE("radiologue", "Radiologue", "Imagerie", "radiologie échographie scanner irm mammographie"),
	RADIOTHERAPEUTE("radiotherapeute", "Radiothérapeute", "Cancer", "radiothérapie oncologue"),
	RHUMATOLOGUE("rhumatologue", "Rhumatologue", "Articulations", "dos arthrose ostéoporose"),
	RYTHMOLOGUE("rythmologue-interventionnel", "Rythmologue Interventionnel", "Rythme cardiaque", "cœur arythmie pacemaker"),
	SENOLOGUE("senologue", "Sénologue", "Sein", "mammographie"),
	SEXOLOGUE("sexologue", "Sexologue", "Sexualité", "sexologie"),
	UROLOGUE("urologue", "Urologue", "Voies urinaires", "prostate reins calculs");

	private final String slug;
	private final String label;
	private final String hint;
	private final String keywords;

	Specialite(String slug, String label, String hint, String keywords) {
		this.slug = slug;
		this.label = label;
		this.hint = hint;
		this.keywords = keywords;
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

	/** Extra words the search also matches (synonyms, common procedures); never displayed. */
	public String getKeywords() {
		return keywords;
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
