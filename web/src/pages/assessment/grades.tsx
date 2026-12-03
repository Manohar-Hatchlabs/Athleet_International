import { Box, Tooltip } from '@mui/material';
import { alpha } from '@mui/material/styles';
import type { Gender } from '../../api/types';
import { BRAND } from '../../theme';

const GRADE_COLORS: Record<number, string> = {
  1: BRAND.red, 2: BRAND.orange, 3: '#CA8A04', 4: BRAND.primary, 5: '#15803D',
};

/** A grade from 1 to 5 as a small coloured number; a dash where there is no norm. */
export function GradeBadge({ grade }: { grade?: number }) {
  if (grade == null) return <Box component="span" sx={{ color: BRAND.muted }}>-</Box>;
  const c = GRADE_COLORS[grade] ?? BRAND.primary;
  return (
    <Tooltip title={`Grade ${grade} of 5`}>
      <Box component="span" aria-label={`Grade ${grade}`} sx={{
        display: 'inline-grid', placeItems: 'center', minWidth: 24, height: 24, borderRadius: '6px', fontSize: 13,
        fontWeight: 700, color: c, bgcolor: alpha(c, 0.13),
      }}>
        {grade}
      </Box>
    </Tooltip>
  );
}

const MEDALS: Record<number, { fill: string; name: string }> = {
  1: { fill: '#F5B301', name: 'Gold' },
  2: { fill: '#9CA3AF', name: 'Silver' },
  3: { fill: '#C27C48', name: 'Bronze' },
};

/** A place on a leaderboard, in a medal colour for the first three. */
export function Rank({ rank }: { rank: number }) {
  const medal = MEDALS[rank];
  return (
    <Box component="span" aria-label={medal ? `Rank ${rank}, ${medal.name}` : `Rank ${rank}`} sx={{
      display: 'inline-grid', placeItems: 'center', width: 32, height: 32, borderRadius: '50%', fontSize: 14,
      fontWeight: 700, color: medal ? '#fff' : BRAND.text, bgcolor: medal ? medal.fill : '#EEF2F7',
    }}>
      {rank}
    </Box>
  );
}

export const GENDER_LABEL: Record<Gender, string> = { MALE: 'Male', FEMALE: 'Female', OTHER: 'Other' };

export function reading(value: number | undefined, option: string | undefined, unit?: string) {
  if (option) return option;
  if (value == null) return '-';
  return unit ? `${value} ${unit}` : String(value);
}
