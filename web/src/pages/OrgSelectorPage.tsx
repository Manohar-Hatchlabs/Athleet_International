import { useMemo, useState } from 'react';
import {
  AppBar, Box, Button, ButtonBase, Container, Dialog, DialogContent, DialogTitle, Grid2 as Grid, Stack, Toolbar,
  Typography,
} from '@mui/material';
import { alpha } from '@mui/material/styles';
import LogoutIcon from '@mui/icons-material/Logout';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import ChevronRightIcon from '@mui/icons-material/ChevronRight';
import ApartmentOutlinedIcon from '@mui/icons-material/ApartmentOutlined';
import AdminPanelSettingsOutlinedIcon from '@mui/icons-material/AdminPanelSettingsOutlined';
import { useQuery } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { api } from '../api/client';
import type { AccessibleOrganization } from '../api/types';
import { useAuth } from '../auth/AuthContext';
import { Loading } from '../App';
import { Logo } from '../components/Logo';
import { EmptyState, PageHeader, Panel, SearchBox, TypeChip } from '../components/common';
import { BRAND } from '../theme';

function initials(name: string) {
  return name.split(/\s+/).filter(Boolean).slice(0, 2).map((w) => w[0]!.toUpperCase()).join('');
}

function OrgCard({ org, onClick, badge }: { org: AccessibleOrganization; onClick: () => void; badge?: string }) {
  const affiliates = org.affiliates?.length ?? 0;
  return (
    <ButtonBase onClick={onClick} sx={{ width: '100%', height: '100%', borderRadius: 2, textAlign: 'left', display: 'block' }}>
      <Panel sx={{ height: '100%', p: 2.5, transition: 'box-shadow .15s', '&:hover': { boxShadow: '0 8px 24px rgba(16,24,40,0.12)' } }}>
        <Stack direction="row" spacing={2} alignItems="center">
          <Box sx={{
            width: 56, height: 56, borderRadius: 2, flexShrink: 0, display: 'grid', placeItems: 'center',
            bgcolor: alpha(BRAND.primary, 0.08), color: BRAND.primary, fontWeight: 700, fontSize: 18,
          }}>
            {initials(org.name)}
          </Box>
          <Box sx={{ minWidth: 0, flexGrow: 1 }}>
            <Typography fontWeight={700} noWrap title={org.name}>{org.name}</Typography>
            <Typography variant="body2" color="text.secondary" noWrap>
              {[org.city, org.country].filter(Boolean).join(', ') || 'Location not set'}
            </Typography>
          </Box>
          <ChevronRightIcon sx={{ color: BRAND.muted }} />
        </Stack>
        {(badge || affiliates > 0) && (
          <Stack direction="row" spacing={1} sx={{ mt: 2 }}>
            {badge && <TypeChip label={badge} tone="blue" />}
            {affiliates > 0 && <TypeChip label={`${affiliates} affiliate${affiliates === 1 ? '' : 's'}`} tone="green" />}
          </Stack>
        )}
      </Panel>
    </ButtonBase>
  );
}

function ModeOption({ icon, title, text, onClick }: { icon: React.ReactNode; title: string; text: string; onClick: () => void }) {
  return (
    <ButtonBase onClick={onClick} sx={{
      width: '100%', p: 2, borderRadius: 2, border: `1px solid ${BRAND.border}`, justifyContent: 'flex-start', textAlign: 'left', gap: 2,
      '&:hover': { borderColor: BRAND.primary, bgcolor: alpha(BRAND.primary, 0.04) },
    }}>
      <Box sx={{ width: 44, height: 44, borderRadius: '50%', bgcolor: alpha(BRAND.primary, 0.1), color: BRAND.primary, display: 'grid', placeItems: 'center' }}>
        {icon}
      </Box>
      <Box>
        <Typography fontWeight={700}>{title}</Typography>
        <Typography variant="body2" color="text.secondary">{text}</Typography>
      </Box>
    </ButtonBase>
  );
}

/** Pick an academy; a primary organization with affiliates opens its affiliate list first. */
export function OrgSelectorPage() {
  const { logout } = useAuth();
  const navigate = useNavigate();
  const { data, isLoading } = useQuery({
    queryKey: ['organizations'],
    queryFn: () => api.get<AccessibleOrganization[]>('/organizations'),
  });
  const [selected, setSelected] = useState<AccessibleOrganization | null>(null);
  const [search, setSearch] = useState('');
  const [modeFor, setModeFor] = useState<AccessibleOrganization | null>(null);

  const match = (o: AccessibleOrganization) => {
    const q = search.trim().toLowerCase();
    return !q || o.name.toLowerCase().includes(q) || !!o.city?.toLowerCase().includes(q);
  };
  const orgs = useMemo(() => (data ?? []).filter(match), [data, search]); // eslint-disable-line react-hooks/exhaustive-deps
  const affiliates = useMemo(() => (selected?.affiliates ?? []).filter(match), [selected, search]); // eslint-disable-line react-hooks/exhaustive-deps

  const open = (org: AccessibleOrganization, view: 'primary' | 'academy' = 'academy') => {
    sessionStorage.setItem('athleet.view', view);
    navigate(`/org/${org.id}/dashboard`);
  };
  const pick = (o: AccessibleOrganization) => {
    if (o.primary && (o.affiliates?.length ?? 0) > 0) { setSelected(o); setSearch(''); } else open(o);
  };

  return (
    <Box sx={{ minHeight: '100vh', bgcolor: 'background.default' }}>
      <AppBar position="static" elevation={0} color="inherit" sx={{ bgcolor: '#fff' }}>
        <Toolbar sx={{ minHeight: '72px !important' }}>
          <Box sx={{ flexGrow: 1, display: 'flex', alignItems: 'center' }}><Logo size={40} withWordmark={false} /></Box>
          <Button startIcon={<LogoutIcon />} onClick={() => logout().then(() => navigate('/login'))} sx={{ color: BRAND.navy }}>
            Logout
          </Button>
        </Toolbar>
      </AppBar>
      <Container maxWidth="lg" sx={{ py: 5 }}>
        {isLoading ? <Loading /> : !selected ? (
          <>
            <PageHeader title="Select Academy" subtitle="Choose the academy you want to manage"
              actions={(data?.length ?? 0) > 6 ? <SearchBox value={search} onChange={setSearch} /> : undefined} />
            {!data?.length ? (
              <Panel><EmptyState text="You do not have access to any academy yet." /></Panel>
            ) : !orgs.length ? (
              <Panel><EmptyState text="No academy matches your search." /></Panel>
            ) : (
              <Grid container spacing={3}>
                {orgs.map((o) => (
                  <Grid key={o.id} size={{ xs: 12, sm: 6, md: 4 }}>
                    <OrgCard org={o} badge={o.primary && (o.affiliates?.length ?? 0) > 0 ? 'Primary' : undefined} onClick={() => pick(o)} />
                  </Grid>
                ))}
              </Grid>
            )}
          </>
        ) : (
          <>
            <Button startIcon={<ArrowBackIcon />} onClick={() => { setSelected(null); setSearch(''); }} sx={{ mb: 2 }}>All academies</Button>
            <PageHeader title={selected.name} subtitle="Open the primary organization or one of its affiliated academies" />
            <Typography sx={{ fontWeight: 700, mb: 1.5 }}>Primary Organization</Typography>
            <Box sx={{ maxWidth: { md: 'calc(33.33% - 16px)' }, mb: 4 }}>
              <OrgCard org={{ ...selected, affiliates: [] }} badge="Primary" onClick={() => setModeFor(selected)} />
            </Box>
            <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" alignItems={{ sm: 'center' }} spacing={2} sx={{ mb: 2 }}>
              <Typography sx={{ fontWeight: 700 }}>Affiliated Academies ({selected.affiliates?.length ?? 0})</Typography>
              <SearchBox value={search} onChange={setSearch} />
            </Stack>
            {!affiliates.length ? <Panel><EmptyState text="No academy matches your search." /></Panel> : (
              <Grid container spacing={3}>
                {affiliates.map((a) => (
                  <Grid key={a.id} size={{ xs: 12, sm: 6, md: 4 }}>
                    <OrgCard org={a} onClick={() => open(a)} />
                  </Grid>
                ))}
              </Grid>
            )}
          </>
        )}
      </Container>

      <Dialog open={!!modeFor} onClose={() => setModeFor(null)} maxWidth="xs" fullWidth>
        <DialogTitle>{modeFor?.name}</DialogTitle>
        <DialogContent>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
            A primary organization can also run as a self-contained academy.
          </Typography>
          <Stack spacing={1.5}>
            <ModeOption icon={<ApartmentOutlinedIcon />} title="Primary Organization" text="See every affiliated academy together"
              onClick={() => modeFor && open(modeFor, 'primary')} />
            <ModeOption icon={<AdminPanelSettingsOutlinedIcon />} title="Academy Admin" text="Manage this academy on its own"
              onClick={() => modeFor && open(modeFor, 'academy')} />
          </Stack>
        </DialogContent>
      </Dialog>
    </Box>
  );
}
