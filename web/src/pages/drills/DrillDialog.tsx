import { useEffect, useRef, useState } from 'react';
import {
  Alert, Box, Button, Dialog, DialogActions, DialogContent, DialogTitle, IconButton, MenuItem, Stack, TextField,
  Tooltip, Typography,
} from '@mui/material';
import CloseIcon from '@mui/icons-material/Close';
import AddPhotoAlternateOutlinedIcon from '@mui/icons-material/AddPhotoAlternateOutlined';
import { useMutation } from '@tanstack/react-query';
import { api, errorMessage, fieldErrors } from '../../api/client';
import type { DrillDetail, DrillStatus, FileUploadResponse } from '../../api/types';
import { useOrg } from '../../org/OrgContext';
import { Segmented, clean, useForm } from '../../components/common';
import { BRAND } from '../../theme';
import { MAX_PICTURES, isUsable, useCategories, useRefreshDrills } from './shared';

interface Picture {
  fileId: string;
  url: string;
}

/** "Add Drills" and "Edit Drill". Mount it only while open, so each opening starts fresh. */
export function DrillDialog({ drill, categoryId, onClose, onSaved }: {
  drill?: DrillDetail;
  /** Pre-selected category for a new drill. */
  categoryId?: string;
  onClose: () => void;
  onSaved?: (saved: DrillDetail) => void;
}) {
  const { orgId } = useOrg();
  const refresh = useRefreshDrills();
  const categories = useCategories();
  const form = useForm({
    name: drill?.name ?? '',
    objective: drill?.objective ?? '',
    setup: drill?.setup ?? '',
    videoUrl: drill?.videoUrl ?? '',
    instructions: drill?.instructions ?? '',
    coachingPoints: drill?.coachingPoints ?? '',
    categoryId: drill?.categoryId ?? categoryId ?? '',
    status: (drill?.status ?? 'ACTIVE') as DrillStatus,
  });
  const [pictures, setPictures] = useState<Picture[]>(drill?.media ?? []);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const previews = useRef<string[]>([]);
  useEffect(() => () => previews.current.forEach((u) => URL.revokeObjectURL(u)), []);

  const addPictures = async (files: File[]) => {
    const room = MAX_PICTURES - pictures.length;
    setError(files.length > room ? `A drill can have up to ${MAX_PICTURES} pictures.` : null);
    setUploading(true);
    try {
      for (const file of files.slice(0, room)) {
        const data = new FormData();
        data.append('file', file);
        const saved = await api.upload<FileUploadResponse>(`/orgs/${orgId}/files`, data, { purpose: 'DRILL_MEDIA' });
        const url = URL.createObjectURL(file);
        previews.current.push(url);
        setPictures((p) => [...p, { fileId: saved.id, url }]);
      }
    } catch (e) {
      setError(errorMessage(e));
    } finally {
      setUploading(false);
    }
  };

  const save = useMutation({
    mutationFn: () => {
      const body = { ...clean(form.values), mediaFileIds: pictures.map((p) => p.fileId) };
      return drill
        ? api.put<DrillDetail>(`/orgs/${orgId}/coaching-drills/${drill.id}`, body)
        : api.post<DrillDetail>(`/orgs/${orgId}/coaching-drills`, body);
    },
    onSuccess: (saved) => { refresh(); onClose(); onSaved?.(saved); },
    onError: (e) => { form.setErrors(fieldErrors(e)); setError(errorMessage(e)); },
  });

  const all = categories.data ?? [];
  const text = (key: 'objective' | 'setup' | 'instructions' | 'coachingPoints', label: string, max: number, rows: number) => (
    <TextField label={label} multiline minRows={rows} {...form.field(key)} inputProps={{ maxLength: max }} />
  );

  return (
    <Dialog open onClose={onClose} maxWidth="sm" fullWidth>
      <DialogTitle>{drill ? 'Edit Drill' : 'Add Drills'}</DialogTitle>
      <DialogContent>
        {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
        <Stack spacing={2.5} sx={{ pt: 1 }}>
          <TextField label="Name" required {...form.field('name')} inputProps={{ maxLength: 120 }} />
          {text('objective', 'Objective', 1000, 2)}
          {text('setup', 'Setup', 2000, 2)}
          <Box>
            <Typography variant="body2" fontWeight={500} sx={{ mb: 1 }}>Pictures ({pictures.length}/{MAX_PICTURES})</Typography>
            <Stack direction="row" spacing={1.5} flexWrap="wrap" useFlexGap>
              {pictures.map((p, i) => (
                <Box key={p.fileId} sx={{ position: 'relative', width: 96, height: 72 }}>
                  <Box component="img" src={p.url} alt={`Picture ${i + 1}`}
                    sx={{ width: '100%', height: '100%', objectFit: 'cover', borderRadius: 1, border: `1px solid ${BRAND.border}` }} />
                  <Tooltip title="Remove">
                    <IconButton size="small" aria-label={`Remove picture ${i + 1}`}
                      onClick={() => setPictures((all) => all.filter((x) => x.fileId !== p.fileId))}
                      sx={{ position: 'absolute', top: -8, right: -8, bgcolor: '#fff', boxShadow: BRAND.cardShadow, p: 0.25, '&:hover': { bgcolor: '#fff' } }}>
                      <CloseIcon sx={{ fontSize: 16, color: BRAND.red }} />
                    </IconButton>
                  </Tooltip>
                </Box>
              ))}
              {pictures.length < MAX_PICTURES && (
                <Button component="label" variant="outlined" disabled={uploading} startIcon={<AddPhotoAlternateOutlinedIcon />}
                  sx={{ height: 72, borderStyle: 'dashed' }}>
                  {uploading ? 'Uploading…' : 'Add pictures'}
                  <input type="file" hidden multiple accept="image/jpeg,image/png"
                    onChange={(e) => { const files = Array.from(e.target.files ?? []); e.target.value = ''; if (files.length) void addPictures(files); }} />
                </Button>
              )}
            </Stack>
            <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mt: 1 }}>JPEG or PNG, up to 5 MB each.</Typography>
          </Box>
          <TextField label="Video link" placeholder="https://" {...form.field('videoUrl')} inputProps={{ maxLength: 500 }}
            helperText={form.errors.videoUrl ?? 'Paste an https link. Videos are not uploaded.'} />
          {text('instructions', 'Instructions / Description', 4000, 4)}
          {text('coachingPoints', 'Coaching Points', 2000, 3)}
          <TextField select label="Category" {...form.field('categoryId')}
            helperText={form.errors.categoryId ?? (!categories.isLoading && !all.length ? 'No categories yet. Add them under Settings → Activity Categories.' : undefined)}
            SelectProps={{ displayEmpty: true }} InputLabelProps={{ shrink: true }}>
            <MenuItem value="">No category</MenuItem>
            {all.map((c) => {
              const usable = isUsable(all, c.id) || c.id === drill?.categoryId;
              return (
                <MenuItem key={c.id} value={c.id} disabled={!usable} sx={{ pl: 2 + (c.level - 1) * 2 }}>
                  {c.name}{usable ? '' : ' (inactive)'}
                </MenuItem>
              );
            })}
          </TextField>
          <Box>
            <Typography variant="body2" fontWeight={500} sx={{ mb: 1 }}>Status</Typography>
            <Segmented<DrillStatus> value={form.values.status} onChange={form.set('status')}
              options={[{ value: 'ACTIVE', label: 'Active' }, { value: 'INACTIVE', label: 'Inactive' }]} />
          </Box>
        </Stack>
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose}>Cancel</Button>
        <Button variant="contained" disabled={!form.values.name.trim() || uploading || save.isPending || categories.isLoading}
          onClick={() => save.mutate()}>Save</Button>
      </DialogActions>
    </Dialog>
  );
}
