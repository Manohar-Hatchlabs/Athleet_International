import { Box, Link, Paper, Stack, Typography } from '@mui/material';
import type { ReactNode } from 'react';
import { Logo } from './Logo';
import { Underline } from './common';
import { BRAND } from '../theme';

/** Split screen: brand panel on the left (hidden on small screens), form card on the right. */
export function AuthLayout({ title, children }: { title: string; children: ReactNode }) {
  return (
    <Box sx={{ minHeight: '100vh', display: 'grid', gridTemplateColumns: { xs: '1fr', md: '1fr 1fr' }, bgcolor: BRAND.bg }}>
      <Box sx={{
        display: { xs: 'none', md: 'flex' }, position: 'relative', overflow: 'hidden', flexDirection: 'column', justifyContent: 'space-between',
        p: 6, color: '#fff', background: `linear-gradient(135deg, ${BRAND.primary} 0%, #1F4E85 100%)`,
      }}>
        <Box component="svg" viewBox="0 0 400 400" aria-hidden
          sx={{ position: 'absolute', right: -120, bottom: -120, width: 520, height: 520, pointerEvents: 'none' }}>
          <circle cx="260" cy="260" r="240" fill="#ffffff" opacity="0.06" />
          <circle cx="260" cy="260" r="170" fill="#ffffff" opacity="0.08" />
          <circle cx="260" cy="260" r="100" fill="#ffffff" opacity="0.1" />
        </Box>
        <Box sx={{ bgcolor: '#fff', borderRadius: 3, p: 2, alignSelf: 'flex-start', zIndex: 1 }}>
          <Logo size={56} />
        </Box>
        <Box sx={{ zIndex: 1, maxWidth: 440 }}>
          <Typography sx={{ fontSize: 36, fontWeight: 700, lineHeight: 1.2 }}>Run your academy in one place.</Typography>
          <Underline width={56} sx={{ mt: 2, mb: 2 }} />
          <Typography sx={{ opacity: 0.85, fontSize: 16 }}>
            Students, classes, staff and attendance for every center you manage.
          </Typography>
        </Box>
        <Typography variant="body2" sx={{ opacity: 0.6, zIndex: 1 }}>© {new Date().getFullYear()} Athleet</Typography>
      </Box>

      <Stack alignItems="center" justifyContent="center" sx={{ p: { xs: 2, sm: 4 } }}>
        <Box sx={{ display: { xs: 'block', md: 'none' }, mb: 3 }}><Logo size={56} /></Box>
        <Paper variant="outlined" sx={{ width: '100%', maxWidth: 420, p: { xs: 3, sm: 5 }, borderRadius: 3 }}>
          <Typography component="h1" sx={{ fontSize: 26, fontWeight: 700, color: '#111' }}>{title}</Typography>
          <Underline sx={{ mt: 1, mb: 3.5 }} />
          {children}
          <Typography variant="caption" color="text.secondary" component="p" sx={{ mt: 3 }}>
            By continuing, you agree to our <Link href="#" underline="hover">Terms of Use</Link>
          </Typography>
        </Paper>
      </Stack>
    </Box>
  );
}
