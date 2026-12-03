import { useState } from 'react';
import { Alert, Box, Button, ButtonBase, Dialog, DialogActions, DialogContent, Grid2 as Grid, Stack, Typography } from '@mui/material';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import EditOutlinedIcon from '@mui/icons-material/EditOutlined';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import PlayCircleOutlineIcon from '@mui/icons-material/PlayCircleOutline';
import { useMutation, useQuery } from '@tanstack/react-query';
import { Link as RouterLink, useNavigate, useParams } from 'react-router-dom';
import { api, errorMessage } from '../../api/client';
import type { DrillDetail } from '../../api/types';
import { useOrg } from '../../org/OrgContext';
import { ConfirmDialog, HeaderButton, KeyValueList, PageHeader, SectionCard, StatusPill } from '../../components/common';
import { Loading } from '../../App';
import { BRAND } from '../../theme';
import { DrillDialog } from './DrillDialog';
import { useCanEditDrills, useRefreshDrills } from './shared';

function TextBlock({ title, text }: { title: string; text?: string }) {
  return (
    <Box>
      <Typography sx={{ fontSize: 14, fontWeight: 700, color: BRAND.primary, mb: 0.5 }}>{title}</Typography>
      <Typography sx={{ fontSize: 14, whiteSpace: 'pre-wrap', wordBreak: 'break-word' }}>{text || '-'}</Typography>
    </Box>
  );
}

export function DrillDetailPage() {
  const { drillId } = useParams();
  const { orgId, fmtDateTime } = useOrg();
  const navigate = useNavigate();
  const canEdit = useCanEditDrills();
  const refresh = useRefreshDrills();
  const [editing, setEditing] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [zoom, setZoom] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);
  const base = `/org/${orgId}/coaching-drills`;

  const drill = useQuery({
    queryKey: ['drill', orgId, drillId],
    queryFn: () => api.get<DrillDetail>(`/orgs/${orgId}/coaching-drills/${drillId}`),
  });
  const remove = useMutation({
    mutationFn: () => api.del(`/orgs/${orgId}/coaching-drills/${drillId}`),
    onSuccess: () => { navigate(base); refresh(); },
    onError: (e) => { setError(errorMessage(e)); setDeleting(false); },
  });

  const back = <Button component={RouterLink} to={base} startIcon={<ArrowBackIcon />} sx={{ mb: 2 }}>Coaching Drills</Button>;
  if (drill.isLoading) return <Loading />;
  const d = drill.data;
  if (!d) return <>{back}<Alert severity="error">{errorMessage(drill.error)}</Alert></>;

  return (
    <>
      {back}
      <PageHeader title={d.name} subtitle={d.category ?? 'No category'}
        actions={canEdit ? (
          <>
            <HeaderButton icon={<EditOutlinedIcon />} onClick={() => setEditing(true)}>Edit</HeaderButton>
            <HeaderButton icon={<DeleteOutlineIcon sx={{ color: BRAND.red }} />} onClick={() => setDeleting(true)}>Delete</HeaderButton>
          </>
        ) : undefined} />
      {error && <Alert severity="error" sx={{ mb: 2 }} onClose={() => setError(null)}>{error}</Alert>}
      <Grid container spacing={3}>
        <Grid size={{ xs: 12, md: 7 }}>
          <SectionCard title="Drill">
            <Stack spacing={2.5}>
              <TextBlock title="Objective" text={d.objective} />
              <TextBlock title="Setup" text={d.setup} />
              <TextBlock title="Instructions / Description" text={d.instructions} />
              <TextBlock title="Coaching Points" text={d.coachingPoints} />
            </Stack>
          </SectionCard>
        </Grid>
        <Grid size={{ xs: 12, md: 5 }}>
          <Stack spacing={3}>
            <SectionCard title="Pictures & Video" sx={{ height: 'auto' }}>
              {d.media.length ? (
                <Box sx={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: 1.5 }}>
                  {d.media.map((m, i) => (
                    <ButtonBase key={m.fileId} aria-label={`Open picture ${i + 1}`} onClick={() => setZoom(i)}
                      sx={{ aspectRatio: '4 / 3', borderRadius: 1, overflow: 'hidden', border: `1px solid ${BRAND.border}` }}>
                      <Box component="img" src={m.url} alt={`${d.name}, picture ${i + 1}`} sx={{ width: '100%', height: '100%', objectFit: 'cover' }} />
                    </ButtonBase>
                  ))}
                </Box>
              ) : <Typography variant="body2" color="text.secondary">No pictures.</Typography>}
              {d.videoUrl && (
                <Button variant="outlined" startIcon={<PlayCircleOutlineIcon />} sx={{ mt: 2 }}
                  href={d.videoUrl} target="_blank" rel="noopener noreferrer">Watch video</Button>
              )}
              {d.videoUrl && (
                <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mt: 0.5, wordBreak: 'break-all' }}>{d.videoUrl}</Typography>
              )}
            </SectionCard>
            <SectionCard title="Details" sx={{ height: 'auto' }}>
              <KeyValueList rows={[
                { label: 'Category', value: d.category },
                { label: 'Status', value: <StatusPill label={d.status === 'ACTIVE' ? 'Active' : 'Inactive'} tone={d.status === 'ACTIVE' ? 'green' : 'grey'} /> },
                { label: 'Last updated', value: fmtDateTime(d.updatedAt) },
              ]} />
            </SectionCard>
          </Stack>
        </Grid>
      </Grid>
      <Dialog open={zoom !== null} onClose={() => setZoom(null)} maxWidth="md" fullWidth>
        <DialogContent>
          {zoom !== null && d.media[zoom] && (
            <Box component="img" src={d.media[zoom].url} alt={`${d.name}, picture ${zoom + 1}`}
              sx={{ display: 'block', maxWidth: '100%', maxHeight: '70vh', mx: 'auto' }} />
          )}
        </DialogContent>
        <DialogActions><Button onClick={() => setZoom(null)}>Close</Button></DialogActions>
      </Dialog>
      {editing && <DrillDialog drill={d} onClose={() => setEditing(false)} />}
      <ConfirmDialog open={deleting} title="Delete drill" danger confirmLabel="Delete" text={`Delete the drill "${d.name}"?`}
        onClose={() => setDeleting(false)} onConfirm={() => remove.mutate()} />
    </>
  );
}
