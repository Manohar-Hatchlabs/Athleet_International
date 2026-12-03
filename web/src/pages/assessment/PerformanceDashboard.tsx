import { useState } from 'react';
import { Alert, Box, Button, Grid2 as Grid, LinearProgress, MenuItem, Stack, TextField, Typography } from '@mui/material';
import AssignmentTurnedInOutlinedIcon from '@mui/icons-material/AssignmentTurnedInOutlined';
import GroupsIcon from '@mui/icons-material/Groups';
import DonutLargeIcon from '@mui/icons-material/DonutLarge';
import EmojiEventsOutlinedIcon from '@mui/icons-material/EmojiEventsOutlined';
import { keepPreviousData, useQuery } from '@tanstack/react-query';
import { Link as RouterLink } from 'react-router-dom';
import { api, errorMessage } from '../../api/client';
import type { LeaderboardRow, PerformanceDashboardData } from '../../api/types';
import { useOrg } from '../../org/OrgContext';
import { EmptyState, SectionCard } from '../../components/common';
import { BarChart } from '../../components/charts';
import { KpiCard } from '../DashboardPage';
import { plural } from '../ClassesPage';
import { Loading } from '../../App';
import { BRAND } from '../../theme';
import { Rank } from './grades';

const PERIODS = [
  { value: '30', label: 'Last 30 days', days: 30 },
  { value: '90', label: 'Last 3 months', days: 91 },
  { value: '365', label: 'Last 12 months', days: 365 },
  { value: 'ALL', label: 'All time', days: 0 },
];

/** A date some days back, as yyyy-mm-dd in the browser's own time zone. */
function daysAgo(days: number) {
  const d = new Date();
  d.setDate(d.getDate() - days);
  const two = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${two(d.getMonth() + 1)}-${two(d.getDate())}`;
}

function TopList({ rows }: { rows: LeaderboardRow[] }) {
  const { orgId } = useOrg();
  if (!rows.length) return <EmptyState text="No ranked results yet." icon={<EmojiEventsOutlinedIcon />} />;
  return (
    <Box>
      {rows.map((r, i) => (
        <Stack key={r.studentId} direction="row" spacing={2} alignItems="center"
          sx={{ py: 1.5, borderBottom: i < rows.length - 1 ? `1px solid ${BRAND.border}` : 0 }}>
          <Rank rank={r.rank} />
          <Box sx={{ flexGrow: 1, minWidth: 0 }}>
            <Typography noWrap component={RouterLink} to={`/org/${orgId}/students/${r.studentId}`}
              sx={{ display: 'block', color: 'inherit', textDecoration: 'none', '&:hover': { color: BRAND.primary } }}>
              {r.name}
            </Typography>
            <Typography variant="caption" color="text.secondary">{r.centerName} · {r.batchName}</Typography>
          </Box>
          <Typography sx={{ fontWeight: 700 }}>{r.score}</Typography>
        </Stack>
      ))}
    </Box>
  );
}

/** The dashboard's Performance tab: how far assessments have reached, grades by area, and leaderboards. */
export function PerformanceDashboard() {
  const { orgId, centerLabel } = useOrg();
  const [period, setPeriod] = useState('365');
  const days = PERIODS.find((p) => p.value === period)?.days;
  const from = days ? daysAgo(days) : undefined;
  const q = useQuery({
    queryKey: ['performance', orgId, from],
    queryFn: () => api.get<PerformanceDashboardData>(`/orgs/${orgId}/dashboard/performance`, { from }),
    placeholderData: keepPreviousData,
  });

  if (q.isLoading) return <Loading />;
  if (!q.data) return <Alert severity="error">{errorMessage(q.error)}</Alert>;
  const d = q.data;
  const reports = `/org/${orgId}/reports/assessments`;

  return (
    <>
      <Stack direction="row" justifyContent="flex-end" sx={{ mb: 2 }}>
        <TextField select size="small" label="Period" value={period} onChange={(e) => setPeriod(e.target.value)}
          sx={{ width: 190, bgcolor: '#fff' }}>
          {PERIODS.map((p) => <MenuItem key={p.value} value={p.value}>{p.label}</MenuItem>)}
        </TextField>
      </Stack>
      <Grid container spacing={3}>
        <Grid size={{ xs: 12, md: 4 }}>
          <KpiCard tone="blue" icon={<AssignmentTurnedInOutlinedIcon fontSize="large" />}
            value={d.assessmentsCompleted.toLocaleString()} label="Assessments completed"
            sub={`${d.sheetsCompleted.toLocaleString()} batch score ${d.sheetsCompleted === 1 ? 'sheet' : 'sheets'} completed`} />
        </Grid>
        <Grid size={{ xs: 12, md: 4 }}>
          <KpiCard tone="orange" icon={<GroupsIcon fontSize="large" />} value={d.studentsAssessed.toLocaleString()}
            label="Students assessed" sub="With a result on a completed sheet" />
        </Grid>
        <Grid size={{ xs: 12, md: 4 }}>
          <KpiCard tone="blue" icon={<DonutLargeIcon fontSize="large" />} value={`${d.coverage}%`} label="Coverage"
            sub={`${d.activeAssessed.toLocaleString()} of ${d.activeStudents.toLocaleString()} active students`} />
        </Grid>

        <Grid size={{ xs: 12, md: 6 }}>
          <SectionCard title="Average grade by area" info="Grades 1 to 5, for results that have a norm">
            {d.areas.length
              ? <BarChart data={d.areas.map((a) => ({ label: a.area, value: a.averageGrade }))} />
              : <EmptyState text="No graded results in this period. Set norms from Reports / Leaderboards." />}
          </SectionCard>
        </Grid>
        <Grid size={{ xs: 12, md: 6 }}>
          <SectionCard title="Top 5 students" info="Overall score: the average of a student's percentiles in this period"
            bodySx={{ pt: 1 }}>
            <TopList rows={d.top} />
          </SectionCard>
        </Grid>

        <Grid size={12}>
          <SectionCard title={`Completion by ${centerLabel.toLowerCase()}`} info="Active students with a result in this period" bodySx={{ pt: 1 }}>
            {!d.classes.length ? <EmptyState text={`No active students in any ${centerLabel.toLowerCase()}.`} /> : (
              <Box sx={{ maxHeight: 320, overflowY: 'auto', pr: 1 }}>
                {d.classes.map((c) => (
                  <Box key={c.id} sx={{ py: 1.5 }}>
                    <Stack direction="row" justifyContent="space-between" sx={{ mb: 0.75 }}>
                      <Typography noWrap sx={{ pr: 2 }}>{c.name}</Typography>
                      <Typography variant="body2" color="text.secondary" sx={{ whiteSpace: 'nowrap' }}>
                        {c.assessed} of {c.active} · {c.coverage}%
                      </Typography>
                    </Stack>
                    <LinearProgress variant="determinate" value={Math.min(100, c.coverage)} aria-label={`${c.name} coverage`}
                      sx={{ height: 8, borderRadius: 4, bgcolor: '#EEF2F7', '& .MuiLinearProgress-bar': { borderRadius: 4 } }} />
                  </Box>
                ))}
              </Box>
            )}
          </SectionCard>
        </Grid>

        {d.home.map((h) => (
          <Grid key={h.assessmentId} size={{ xs: 12, md: 6 }}>
            <SectionCard title={h.name} info="Leaderboard added to the home page; not affected by the period" bodySx={{ pt: 1 }}
              action={<Button component={RouterLink} to={`${reports}/${h.assessmentId}?view=leaderboard`}>View all</Button>}>
              <TopList rows={h.top} />
            </SectionCard>
          </Grid>
        ))}
        {!d.home.length && (
          <Grid size={12}>
            <Typography variant="body2" color="text.secondary">
              To show an assessment’s leaderboard here, tick “Add Leaderboard to Home Page” in{' '}
              <Box component={RouterLink} to={reports} sx={{ color: BRAND.primary }}>Reports / Leaderboards</Box>
              {' '}({plural(centerLabel).toLowerCase()} see only their own students).
            </Typography>
          </Grid>
        )}
      </Grid>
    </>
  );
}
