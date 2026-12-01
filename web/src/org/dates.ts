/** Date formats an academy can choose in Settings > Branding (validated by the backend: d/m/Y, m/d/Y or Y-m-d). */
export type DateFormat = 'd/m/Y' | 'm/d/Y' | 'Y-m-d';

const pad = (n: number) => String(n).padStart(2, '0');

/** A calendar date ("2026-11-30") is read as that day; anything else as an instant shown in local time. */
function toDate(value: string): Date | null {
  const day = /^(\d{4})-(\d{2})-(\d{2})$/.exec(value);
  if (day) return new Date(Number(day[1]), Number(day[2]) - 1, Number(day[3]));
  const d = new Date(value);
  return Number.isNaN(d.getTime()) ? null : d;
}

export function formatDate(value: string | null | undefined, fmt: string): string {
  if (!value) return '';
  const d = toDate(value);
  if (!d) return value;
  const y = d.getFullYear(), m = pad(d.getMonth() + 1), day = pad(d.getDate());
  if (fmt === 'm/d/Y') return `${m}/${day}/${y}`;
  if (fmt === 'Y-m-d') return `${y}-${m}-${day}`;
  return `${day}/${m}/${y}`;
}

/** Date in the academy's format plus the local time, e.g. "30/11/2026, 06:50 pm". */
export function formatDateTime(value: string | null | undefined, fmt: string): string {
  if (!value) return '';
  const d = toDate(value);
  if (!d) return value;
  return `${formatDate(value, fmt)}, ${d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`;
}
