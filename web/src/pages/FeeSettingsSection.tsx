import { useEffect, useState } from 'react';
import {
  Alert, Box, Button, Chip, FormControlLabel, Grid2 as Grid, Stack, Switch, TextField,
} from '@mui/material';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api, errorMessage, fieldErrors } from '../api/client';
import type { FeeSettings } from '../api/types';
import { Loading } from '../App';

export function FeeSettingsSection({ orgId, manage }: { orgId: string; manage: boolean }) {
  const qc = useQueryClient();
  const q = useQuery({
    queryKey: ['fee-settings', orgId],
    queryFn: () => api.get<FeeSettings>(`/orgs/${orgId}/settings/fees`),
  });
  const [v, setV] = useState<FeeSettings | null>(null);
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [msg, setMsg] = useState<{ ok: boolean; text: string } | null>(null);

  useEffect(() => {
    if (q.data) setV(q.data);
  }, [q.data]);

  const save = useMutation({
    mutationFn: () => api.put<FeeSettings>(`/orgs/${orgId}/settings/fees`, v),
    onSuccess: (res) => {
      qc.setQueryData(['fee-settings', orgId], res);
      setErrors({});
      setMsg({ ok: true, text: 'Fee settings saved.' });
    },
    onError: (e) => {
      setErrors(fieldErrors(e));
      setMsg({ ok: false, text: errorMessage(e) });
    },
  });

  if (q.isLoading) return <Loading />;
  if (!v) return <Alert severity="error">{errorMessage(q.error)}</Alert>;

  return (
    <Stack spacing={2.5}>
      <Alert severity="info" action={<Chip size="small" label={`Gateway: ${v.paymentProvider}`} />}>
        Online payments use the configured gateway (`PAYMENT_PROVIDER=placeholder` locally; set `razorpay` and API keys when ready).
      </Alert>
      {msg && <Alert severity={msg.ok ? 'success' : 'error'} onClose={() => setMsg(null)}>{msg.text}</Alert>}

      <Stack spacing={1}>
        <FormControlLabel
          label="Enable Online Payments of Fees"
          control={
            <Switch
              checked={v.onlinePaymentsEnabled}
              disabled={!manage}
              onChange={(e) => setV({ ...v, onlinePaymentsEnabled: e.target.checked })}
            />
          }
        />
        <FormControlLabel
          label="Allow Partial Payments"
          control={
            <Switch
              checked={v.partialPaymentsAllowed}
              disabled={!manage}
              onChange={(e) => setV({ ...v, partialPaymentsAllowed: e.target.checked })}
            />
          }
        />
        <FormControlLabel
          label="Enable Tax (GST / VAT)"
          control={
            <Switch
              checked={v.taxEnabled}
              disabled={!manage}
              onChange={(e) => setV({ ...v, taxEnabled: e.target.checked })}
            />
          }
        />
        {v.taxEnabled && (
          <FormControlLabel
            label="Tax Inclusive Pricing (fee amounts already include tax)"
            control={
              <Switch
                checked={v.taxInclusive}
                disabled={!manage}
                onChange={(e) => setV({ ...v, taxInclusive: e.target.checked })}
              />
            }
          />
        )}
      </Stack>

      <Grid container spacing={2}>
        <Grid size={{ xs: 12, sm: 4 }}>
          <TextField
            label="Tax Name"
            fullWidth
            value={v.taxName}
            disabled={!manage || !v.taxEnabled}
            error={!!errors.taxName}
            helperText={errors.taxName}
            onChange={(e) => setV({ ...v, taxName: e.target.value })}
          />
        </Grid>
        <Grid size={{ xs: 12, sm: 4 }}>
          <TextField
            label="Tax %"
            type="number"
            fullWidth
            value={v.taxPercent}
            disabled={!manage || !v.taxEnabled}
            error={!!errors.taxPercent}
            helperText={errors.taxPercent}
            inputProps={{ min: 0, max: 100, step: '0.01' }}
            onChange={(e) => setV({ ...v, taxPercent: parseFloat(e.target.value) || 0 })}
          />
        </Grid>
        <Grid size={{ xs: 12, sm: 4 }}>
          <TextField
            label="GSTIN / Tax ID"
            fullWidth
            value={v.gstin ?? ''}
            disabled={!manage}
            error={!!errors.gstin}
            helperText={errors.gstin}
            onChange={(e) => setV({ ...v, gstin: e.target.value })}
          />
        </Grid>
        <Grid size={{ xs: 12, sm: 4 }}>
          <TextField
            label="Invoice Prefix"
            fullWidth
            value={v.invoicePrefix}
            disabled={!manage}
            error={!!errors.invoicePrefix}
            helperText={errors.invoicePrefix}
            onChange={(e) => setV({ ...v, invoicePrefix: e.target.value.toUpperCase() })}
          />
        </Grid>
        <Grid size={{ xs: 12, sm: 4 }}>
          <TextField
            label="Receipt Prefix"
            fullWidth
            value={v.receiptPrefix}
            disabled={!manage}
            error={!!errors.receiptPrefix}
            helperText={errors.receiptPrefix}
            onChange={(e) => setV({ ...v, receiptPrefix: e.target.value.toUpperCase() })}
          />
        </Grid>
        <Grid size={{ xs: 12, sm: 4 }}>
          <TextField
            label="Revenue Share %"
            type="number"
            fullWidth
            value={v.revenueSharePercent}
            disabled={!manage}
            error={!!errors.revenueSharePercent}
            helperText={errors.revenueSharePercent}
            inputProps={{ min: 0, max: 100, step: '0.01' }}
            onChange={(e) => setV({ ...v, revenueSharePercent: parseFloat(e.target.value) || 0 })}
          />
        </Grid>
      </Grid>

      {manage && (
        <Box>
          <Button variant="contained" disabled={save.isPending} onClick={() => save.mutate()}>
            Save Fee Settings
          </Button>
        </Box>
      )}
    </Stack>
  );
}
