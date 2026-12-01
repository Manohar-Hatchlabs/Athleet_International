import { Avatar, Box, Button, Dialog, DialogActions, DialogContent, DialogTitle, Stack, Typography } from '@mui/material';
import PrintIcon from '@mui/icons-material/Print';
import type { Student } from '../api/types';
import { useOrg } from '../org/OrgContext';
import { Logo } from '../components/Logo';
import { BRAND } from '../theme';

// Printing hides everything except the card, so the browser prints just the card.
const PRINT_CSS = `@media print {
  body * { visibility: hidden !important; }
  #student-id-card, #student-id-card * { visibility: visible !important; }
  #student-id-card { position: fixed; left: 0; top: 0; box-shadow: none !important; -webkit-print-color-adjust: exact; print-color-adjust: exact; }
}`;

function Row({ label, value }: { label: string; value?: string | number }) {
  return (
    <Stack direction="row" justifyContent="space-between" spacing={2} sx={{ py: 0.75, borderBottom: `1px solid ${BRAND.border}` }}>
      <Typography variant="body2" sx={{ color: BRAND.text }}>{label}</Typography>
      <Typography variant="body2" sx={{ textAlign: 'right', wordBreak: 'break-word', color: BRAND.primary, fontWeight: 500 }}>{value || '-'}</Typography>
    </Stack>
  );
}

/** A printable student ID card built from the profile data (no photo yet: initials are shown). */
export function IdCardDialog({ student, onClose }: { student: Student | null; onClose: () => void }) {
  const { access, fmtDate } = useOrg();
  const s = student;
  const first = s?.contacts?.[0];
  const emergency = first
    ? `${first.name}${first.relationship ? ` (${first.relationship})` : ''} ${first.countryCode ?? ''} ${first.mobile}`.replace(/\s+/g, ' ').trim()
    : s?.mobile ? `${s.countryCode ?? ''} ${s.mobile}`.trim() : undefined;
  return (
    <Dialog open={!!s} onClose={onClose} maxWidth="xs" fullWidth>
      <style>{PRINT_CSS}</style>
      <DialogTitle>ID Card</DialogTitle>
      <DialogContent>
        {s && (
          <Box id="student-id-card" sx={{ borderRadius: 3, overflow: 'hidden', bgcolor: '#fff', boxShadow: '0 6px 20px rgba(16,24,40,0.12)', border: `1px solid ${BRAND.border}` }}>
            <Box sx={{ position: 'relative', px: 2.5, pt: 2, pb: 5, color: '#fff', background: `linear-gradient(135deg, ${BRAND.primary} 0%, #1F4E85 100%)`, overflow: 'hidden' }}>
              <Box component="svg" viewBox="0 0 200 100" aria-hidden sx={{ position: 'absolute', right: -20, top: -10, width: 180, height: 120 }}>
                <circle cx="170" cy="20" r="70" fill="#fff" opacity="0.08" />
                <circle cx="170" cy="20" r="40" fill={BRAND.orange} opacity="0.3" />
              </Box>
              <Stack direction="row" spacing={1.5} alignItems="center" sx={{ position: 'relative' }}>
                <Box sx={{ bgcolor: '#fff', borderRadius: 1.5, p: 0.5, display: 'flex' }}><Logo size={30} withWordmark={false} /></Box>
                <Box sx={{ minWidth: 0 }}>
                  <Typography fontWeight={700} noWrap>{access.organization.name}</Typography>
                  <Typography variant="caption" sx={{ opacity: 0.85 }}>Student Identity Card</Typography>
                </Box>
              </Stack>
            </Box>
            <Stack alignItems="center" sx={{ mt: -4, px: 2.5 }}>
              <Avatar sx={{ width: 76, height: 76, fontSize: 30, fontWeight: 700, bgcolor: BRAND.orange, border: '4px solid #fff' }}>
                {s.firstName[0]}{s.lastName?.[0] ?? ''}
              </Avatar>
              <Typography sx={{ mt: 1, fontSize: 20, fontWeight: 700, textAlign: 'center' }}>{s.firstName} {s.lastName ?? ''}</Typography>
              <Typography variant="body2" sx={{ color: BRAND.primary }}>Student ID {s.studentNo}</Typography>
            </Stack>
            <Box sx={{ px: 2.5, py: 2 }}>
              <Row label="Unique ID" value={s.uniqueId} />
              <Row label={access.organization.centerLabel || 'Class'} value={s.center.name} />
              <Row label="Batch" value={s.batches.map((b) => b.name).join(', ')} />
              <Row label="Date of Birth" value={fmtDate(s.dateOfBirth)} />
              <Row label="Blood Group" value={s.bloodGroup} />
              <Row label="Emergency Contact" value={emergency} />
            </Box>
            <Box sx={{ height: 8, bgcolor: BRAND.orange }} />
          </Box>
        )}
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose}>Close</Button>
        <Button variant="contained" startIcon={<PrintIcon />} onClick={() => window.print()}>Print</Button>
      </DialogActions>
    </Dialog>
  );
}
