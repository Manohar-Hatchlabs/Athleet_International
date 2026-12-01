import { useQuery } from '@tanstack/react-query';
import { api } from '../api/client';
import type { Option, Page, RoleSummary } from '../api/types';

export function useCenterOptions(orgId: string) {
  return useQuery({ queryKey: ['center-options', orgId], queryFn: () => api.get<Option[]>(`/orgs/${orgId}/centers/options`) });
}

export function useBatchOptions(orgId: string, centerId: string | undefined) {
  return useQuery({
    queryKey: ['batch-options', orgId, centerId],
    queryFn: () => api.get<Option[]>(`/orgs/${orgId}/centers/${centerId}/batches/options`),
    enabled: !!centerId,
  });
}

export function useAssignableRoles(orgId: string) {
  return useQuery({ queryKey: ['roles-assignable', orgId], queryFn: () => api.get<Page<RoleSummary>>(`/orgs/${orgId}/roles/assignable`), select: (p) => p.items });
}

export const COUNTRY_CODES = ['+91', '+971', '+966', '+974', '+965', '+968', '+973', '+44', '+1', '+61', '+65'];
/** The common codes plus the record's own code, so a code saved by import or the API never shows blank. */
export function countryCodes(current?: string | null) {
  return current && !COUNTRY_CODES.includes(current) ? [...COUNTRY_CODES, current] : COUNTRY_CODES;
}

const WEEK = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'];
/** Sorts schedule rows Monday to Sunday, then by start time. */
export function byWeekday<T extends { startTime: string }>(rows: T[], day: (r: T) => string): T[] {
  return [...rows].sort((a, b) => WEEK.indexOf(day(a)) - WEEK.indexOf(day(b)) || a.startTime.localeCompare(b.startTime));
}

export const BLOOD_GROUPS = ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'];
