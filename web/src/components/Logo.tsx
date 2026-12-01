import { Box, Typography } from '@mui/material';
import { BRAND } from '../theme';

/** Placeholder Athleet mark: a bold "A" with a blue bolt. Swap for the real logo file when it arrives. */
export function Logo({ size = 64, withWordmark = true, light = false }: { size?: number; withWordmark?: boolean; light?: boolean }) {
  const ink = light ? '#ffffff' : '#111111';
  return (
    <Box sx={{ display: 'inline-flex', flexDirection: 'column', alignItems: 'center', lineHeight: 1 }} aria-label="Athleet">
      <svg width={size} height={size} viewBox="0 0 64 64" role="img" aria-hidden="true">
        {/* the "A" */}
        <path d="M24 4h16l20 54H47l-4.2-12H21.2L17 58H4L24 4Zm8 13-7.2 19h14.4L32 17Z" fill={ink} />
        {/* the bolt */}
        <path d="M14 40h9l-6 9h6L9 63l4-11H8l6-12Z" fill={BRAND.primary} />
      </svg>
      {withWordmark && (
        <Typography component="span" sx={{ mt: 0.5, fontSize: size * 0.16, fontWeight: 800, letterSpacing: 1.5, color: ink }}>
          ATHLEET
        </Typography>
      )}
    </Box>
  );
}
