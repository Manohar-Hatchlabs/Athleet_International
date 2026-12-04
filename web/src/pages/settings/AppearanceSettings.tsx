import { useEffect, useState } from 'react';
import {
  Alert, Box, Button, Grid2 as Grid, IconButton, MenuItem, Stack, Tab, Tabs, TextField, Tooltip, Typography, useTheme,
} from '@mui/material';
import { getContrastRatio, ThemeProvider } from '@mui/material/styles';
import RestartAltIcon from '@mui/icons-material/RestartAlt';
import { api } from '../../api/client';
import type { BrandTheme, FontFamily } from '../../api/types';
import { useOrg } from '../../org/OrgContext';
import { ConfirmDialog, SectionCard, Segmented, Underline } from '../../components/common';
import { BRAND, buildTheme, DEFAULT_COLOURS, FONTS, type ColourKey } from '../../theme';
import { useCanChangeSettings, useSaveSetting } from './shared';

const HEX = /^#[0-9a-f]{6}$/i;

const GROUPS: { title: string; hint?: string; fields: { key: ColourKey; label: string }[] }[] = [
  { title: 'Main page', fields: [{ key: 'pageBackground', label: 'Page background' }, { key: 'pageText', label: 'Page text' }] },
  { title: 'Page header', fields: [{ key: 'headerBackground', label: 'Header background' }, { key: 'headerText', label: 'Header text' }] },
  { title: 'Card header', fields: [{ key: 'cardHeaderBackground', label: 'Card header background' }, { key: 'cardHeaderText', label: 'Card header text' }] },
  {
    title: 'Buttons and tabs',
    fields: [{ key: 'buttonBackground', label: 'Button background' }, { key: 'buttonText', label: 'Button text' },
      { key: 'tabUnderline', label: 'Selected-tab underline' }],
  },
  {
    title: 'Top bar and side navigation',
    fields: [{ key: 'navHeaderBackground', label: 'Top bar background' }, { key: 'navHeaderText', label: 'Top bar text' },
      { key: 'navHeaderMenu', label: 'Top bar menu icons' }, { key: 'navBackground', label: 'Side navigation background' }],
  },
  {
    title: 'Registration page', hint: 'Saved for the self-registration page, which is not available yet.',
    fields: [{ key: 'registrationBackground', label: 'Registration background' }, { key: 'registrationText', label: 'Registration text' },
      { key: 'registrationHint', label: 'Registration hint text' }],
  },
];

/** Text and background pairs that must stay readable. */
const PAIRS: { text: ColourKey; on: ColourKey | 'white'; label: string }[] = [
  { text: 'pageText', on: 'pageBackground', label: 'page text' },
  { text: 'headerText', on: 'headerBackground', label: 'header text' },
  { text: 'cardHeaderText', on: 'cardHeaderBackground', label: 'card header text' },
  { text: 'buttonText', on: 'buttonBackground', label: 'button text' },
  { text: 'buttonBackground', on: 'white', label: 'links in the button colour on white cards' },
  { text: 'navHeaderText', on: 'navHeaderBackground', label: 'top bar text' },
  { text: 'navHeaderMenu', on: 'navHeaderBackground', label: 'top bar icons' },
  { text: 'registrationText', on: 'registrationBackground', label: 'registration text' },
];

function ColourField({ label, value, fallback, disabled, onChange }: {
  label: string; value?: string; fallback: string; disabled: boolean; onChange: (v?: string) => void;
}) {
  const valid = !value || HEX.test(value);
  return (
    <Stack direction="row" spacing={1} alignItems="flex-start">
      <Box component="input" type="color" aria-label={`${label} picker`} disabled={disabled}
        value={(value && HEX.test(value) ? value : fallback).toLowerCase()}
        onChange={(e: { target: { value: string } }) => onChange(e.target.value.toUpperCase())}
        sx={{ width: 40, height: 40, p: 0.25, border: `1px solid ${BRAND.border}`, borderRadius: 1, bgcolor: '#fff', cursor: disabled ? 'default' : 'pointer', flexShrink: 0 }} />
      <TextField label={label} value={value ?? ''} disabled={disabled} placeholder={`Default ${fallback}`}
        InputLabelProps={{ shrink: true }} inputProps={{ maxLength: 7 }} error={!valid}
        helperText={valid ? undefined : 'Use a colour such as #2A6CB3'}
        onChange={(e) => onChange(e.target.value.trim() || undefined)} />
      {!disabled && (
        <Tooltip title="Use the default">
          <span>
            <IconButton aria-label={`Use the default ${label.toLowerCase()}`} disabled={!value} onClick={() => onChange(undefined)}>
              <RestartAltIcon fontSize="small" />
            </IconButton>
          </span>
        </Tooltip>
      )}
    </Stack>
  );
}

/** A miniature of the admin wearing the colours that are being edited. */
function PreviewBody() {
  const { surfaces } = useTheme();
  return (
    <Box sx={{ display: 'flex', bgcolor: 'background.default', fontFamily: (t) => t.typography.fontFamily, borderRadius: 2, overflow: 'hidden', border: `1px solid ${BRAND.border}` }}>
      <Stack spacing={1} sx={{ width: 120, flexShrink: 0, p: 1.25, bgcolor: surfaces.sideBg, color: surfaces.sideText, display: { xs: 'none', sm: 'flex' } }}>
        <Typography sx={{ fontSize: 12, fontWeight: 800, letterSpacing: 1.5 }}>ATHLEET</Typography>
        <Box sx={{ px: 1, py: 0.75, borderRadius: 1, bgcolor: 'primary.main', color: 'primary.contrastText', fontSize: 12 }}>Dashboard</Box>
        <Box sx={{ px: 1, fontSize: 12 }}>Student</Box>
        <Box sx={{ px: 1, fontSize: 12 }}>Attendance</Box>
      </Stack>
      <Box sx={{ flexGrow: 1, minWidth: 0 }}>
        <Stack direction="row" justifyContent="space-between" alignItems="center" sx={{ px: 2, py: 1.25, bgcolor: surfaces.topBarBg }}>
          <Typography noWrap sx={{ fontSize: 14, fontWeight: 700, color: surfaces.topBarText }}>Your Academy</Typography>
          <Stack direction="row" spacing={1}>
            {[0, 1, 2].map((i) => <Box key={i} sx={{ width: 14, height: 14, borderRadius: '50%', bgcolor: surfaces.topBarIcon }} />)}
          </Stack>
        </Stack>
        <Box sx={{ p: 2, color: surfaces.pageText }}>
          <Box sx={{ mb: 1.5, ...(surfaces.pageHeaderBg && { bgcolor: surfaces.pageHeaderBg, borderRadius: 2, px: 1.5, py: 1 }) }}>
            <Typography sx={{ fontSize: 18, fontWeight: 700, color: surfaces.pageHeaderText ?? surfaces.pageText ?? '#111' }}>Page header</Typography>
            <Underline width={28} sx={{ mt: 0.5 }} />
          </Box>
          <Typography sx={{ fontSize: 13, mb: 1.5 }}>Text on the main page.</Typography>
          <SectionCard title="Card header" sx={{ height: 'auto' }}>
            <Tabs value={0} sx={{ minHeight: 36, mb: 1.5 }}>
              <Tab label="Selected" sx={{ minHeight: 36 }} />
              <Tab label="Other" sx={{ minHeight: 36 }} />
            </Tabs>
            <Stack direction="row" spacing={1} alignItems="center" flexWrap="wrap" useFlexGap>
              <Button variant="contained" size="small" tabIndex={-1}>Button</Button>
              <Segmented value="a" onChange={() => undefined} options={[{ value: 'a', label: 'On' }, { value: 'b', label: 'Off' }]} />
            </Stack>
          </SectionCard>
        </Box>
      </Box>
    </Box>
  );
}

export function AppearanceSettings() {
  const { orgId, access } = useOrg();
  const canChange = useCanChangeSettings();
  const saved = access.settings.theme;
  const [draft, setDraft] = useState<BrandTheme>(saved);
  const [confirmReset, setConfirmReset] = useState(false);
  const savedKey = JSON.stringify(saved);
  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => setDraft(saved), [savedKey]);
  const { save, msg, setMsg } = useSaveSetting<'save' | 'reset'>((what) => (what === 'reset'
    ? api.del(`/orgs/${orgId}/settings/theme`)
    : api.put(`/orgs/${orgId}/settings/theme`, draft)));

  const set = (key: ColourKey) => (v?: string) => setDraft((d) => ({ ...d, [key]: v }));
  const invalid = GROUPS.some((g) => g.fields.some((f) => draft[f.key] && !HEX.test(draft[f.key]!)));
  const effective = (key: ColourKey | 'white') => {
    if (key === 'white') return '#FFFFFF';
    const v = draft[key];
    return v && HEX.test(v) ? v : DEFAULT_COLOURS[key];
  };
  const hardToRead = PAIRS.filter((p) => (draft[p.text] || (p.on !== 'white' && draft[p.on]))
    && getContrastRatio(effective(p.text), effective(p.on)) < 3).map((p) => p.label);

  return (
    <Stack spacing={2.5}>
      {msg && <Alert severity={msg.ok ? 'success' : 'error'} onClose={() => setMsg(null)}>{msg.text}</Alert>}
      <TextField select label="Font family" value={draft.fontFamily ?? 'ROBOTO'} disabled={!canChange} sx={{ maxWidth: 280 }}
        onChange={(e) => setDraft((d) => ({ ...d, fontFamily: e.target.value === 'ROBOTO' ? undefined : (e.target.value as FontFamily) }))}>
        {(Object.keys(FONTS) as FontFamily[]).map((f) => <MenuItem key={f} value={f}>{FONTS[f].label}</MenuItem>)}
      </TextField>

      {GROUPS.map((g) => (
        <Box key={g.title}>
          <Typography sx={{ fontWeight: 700, fontSize: 15 }}>{g.title}</Typography>
          <Underline width={28} sx={{ mt: 0.5, mb: g.hint ? 1 : 2 }} />
          {g.hint && <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>{g.hint}</Typography>}
          <Grid container spacing={2}>
            {g.fields.map((f) => (
              <Grid key={f.key} size={{ xs: 12, sm: 6, xl: 4 }}>
                <ColourField label={f.label} value={draft[f.key]} fallback={DEFAULT_COLOURS[f.key]} disabled={!canChange} onChange={set(f.key)} />
              </Grid>
            ))}
          </Grid>
        </Box>
      ))}

      <Box aria-label="Preview" role="group">
        <Typography sx={{ fontWeight: 700, fontSize: 15 }}>Preview</Typography>
        <Underline width={28} sx={{ mt: 0.5, mb: 2 }} />
        <ThemeProvider theme={buildTheme(draft)}>
          <PreviewBody />
        </ThemeProvider>
      </Box>

      {hardToRead.length > 0 && <Alert severity="warning">Hard to read with these colours: {hardToRead.join(', ')}.</Alert>}
      {canChange && (
        <Stack direction="row" spacing={1} flexWrap="wrap" useFlexGap>
          <Button variant="contained" disabled={invalid || save.isPending || JSON.stringify(draft) === savedKey} onClick={() => save.mutate('save')}>
            Save colours and font
          </Button>
          <Button disabled={save.isPending} onClick={() => setConfirmReset(true)}>Reset to default</Button>
        </Stack>
      )}
      <ConfirmDialog open={confirmReset} title="Reset to default" confirmLabel="Reset"
        text="All colours and the font go back to the Athleet design for everyone in this academy."
        onClose={() => setConfirmReset(false)}
        onConfirm={() => { setConfirmReset(false); setDraft({}); save.mutate('reset'); }} />
    </Stack>
  );
}
