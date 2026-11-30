/** A doctor's specialty as served by GET /specialites (slug = value sent to and from the API). */
export interface Specialite {
  slug: string;
  label: string;
  /** Plain-language area for patients (e.g. "Cœur"), or null. */
  hint: string | null;
}

/** Lower case, no accents, "œ" as "oe": "Cœur" and "coeur" match. */
function normalizeSearch(value: string | null | undefined): string {
  return (value || '').toLowerCase().replace(/œ/g, 'oe').normalize('NFD').replace(/[̀-ͯ]/g, '').trim();
}

/**
 * Specialties whose label or patient hint contains the query (accents ignored).
 * `keepSlug` (the current value) always stays in the list so a select keeps showing it.
 */
export function searchSpecialites(list: Specialite[], query: string, keepSlug?: string | null): Specialite[] {
  const q = normalizeSearch(query);
  if (!q) {
    return list;
  }
  return list.filter((s) => s.slug === keepSlug
    || normalizeSearch(s.label).indexOf(q) !== -1
    || normalizeSearch(s.hint).indexOf(q) !== -1);
}

/** Label of a slug, for a select's trigger text. */
export function specialiteLabel(list: Specialite[], slug: string | null | undefined): string {
  const found = list.find((s) => s.slug === slug);
  return found ? found.label : '';
}
