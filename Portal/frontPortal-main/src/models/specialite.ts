/** A doctor's specialty as served by GET /specialites (slug = value sent to and from the API). */
export interface Specialite {
  slug: string;
  label: string;
  /** Plain-language area for patients (e.g. "Cœur"), or null. */
  hint: string | null;
}
