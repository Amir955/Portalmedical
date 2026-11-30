/** A doctor's specialty as served by GET /specialites (slug = value sent to and from the API). */
export interface Specialite {
  slug: string;
  label: string;
  /** Plain-language area for patients (e.g. "Cœur"), or null. */
  hint: string | null;
  /** Extra words the search also matches (synonyms, procedures); never displayed. */
  keywords?: string | null;
}

/** Lower case, no accents, "œ" as "oe": "Cœur" and "coeur" match. */
export function normalizeSearch(value: string | null | undefined): string {
  return (value || '').toLowerCase().replace(/œ/g, 'oe').normalize('NFD').replace(/[̀-ͯ]/g, '').trim();
}

/**
 * Specialties whose label, patient hint or keywords contain the query (accents ignored), best first:
 * a word of the name starting with the query ("dent" -> Médecin Dentiste), then the name containing
 * it, then hint / keyword matches; alphabetical within each group.
 * `keepSlug` (the current value) always stays in the list so a select keeps showing it.
 */
export function searchSpecialites(list: Specialite[], query: string, keepSlug?: string | null): Specialite[] {
  const q = normalizeSearch(query);
  if (!q) {
    return list;
  }
  const rank = (s: Specialite): number => {
    const label = normalizeSearch(s.label);
    if (label.split(/[\s\-'()]+/).some((word) => word.indexOf(q) === 0)) {
      return 0;
    }
    if (label.indexOf(q) !== -1) {
      return 1;
    }
    if (normalizeSearch(s.hint).indexOf(q) !== -1 || normalizeSearch(s.keywords).indexOf(q) !== -1) {
      return 2;
    }
    return s.slug === keepSlug ? 3 : -1;
  };
  return list
    .map((s, index) => ({ s, index, rank: rank(s) }))
    .filter((item) => item.rank !== -1)
    .sort((x, y) => x.rank - y.rank || x.index - y.index)
    .map((item) => item.s);
}

/** Label of a slug, for a select's trigger text. */
export function specialiteLabel(list: Specialite[], slug: string | null | undefined): string {
  const found = list.find((s) => s.slug === slug);
  return found ? found.label : '';
}

/** Slug for a typed text that is exactly a slug or a label (accents and case ignored), else null. */
export function resolveSpecialite(list: Specialite[], text: string | null | undefined): string | null {
  const t = normalizeSearch(text);
  if (!t) {
    return null;
  }
  const found = list.find((s) => s.slug === t || normalizeSearch(s.label) === t);
  return found ? found.slug : null;
}
