import { Box, ButtonBase, Stack, Typography } from '@mui/material';
import { alpha } from '@mui/material/styles';
import { Link as RouterLink } from 'react-router-dom';
import FactCheckOutlinedIcon from '@mui/icons-material/FactCheckOutlined';
import LeaderboardOutlinedIcon from '@mui/icons-material/LeaderboardOutlined';
import ChevronRightIcon from '@mui/icons-material/ChevronRight';
import type { ReactNode } from 'react';
import { useOrg } from '../../org/OrgContext';
import { PageHeader, Panel, Underline } from '../../components/common';
import { BRAND } from '../../theme';
import { AssessmentList } from './AssessmentList';

function ChoiceCard({ title, text, icon, color, to }: {
  title: string; text: string; icon: ReactNode; color: string; to: string;
}) {
  const body = (
    <Stack direction="row" spacing={2.5} alignItems="center" sx={{ p: 3, width: '100%', minHeight: 140 }}>
      <Box sx={{ width: 60, height: 60, borderRadius: 2, flexShrink: 0, display: 'grid', placeItems: 'center',
        bgcolor: alpha(color, 0.12), color, '& svg': { fontSize: 32 } }}>
        {icon}
      </Box>
      <Box sx={{ flexGrow: 1, textAlign: 'left' }}>
        <Typography sx={{ fontSize: 20, fontWeight: 700, color: '#111' }}>{title}</Typography>
        <Underline width={42} sx={{ mt: 0.75, mb: 1 }} />
        <Typography variant="body2" color="text.secondary">{text}</Typography>
      </Box>
      <ChevronRightIcon sx={{ color: BRAND.muted }} />
    </Stack>
  );
  return (
    <Panel>
      <ButtonBase component={RouterLink} to={to}
        sx={{ display: 'block', width: '100%', color: 'inherit', '&:hover': { bgcolor: alpha(BRAND.primary, 0.03) } }}>
        {body}
      </ButtonBase>
    </Panel>
  );
}

export function AssessmentPage() {
  const { orgId } = useOrg();
  return (
    <>
      <PageHeader title="Assessment" subtitle="Measure and track student performance" />
      <Box sx={{ display: 'grid', gap: 3, gridTemplateColumns: { xs: '1fr', md: '1fr 1fr' } }}>
        <ChoiceCard title="Create/View Test" text="Create your tests and group them into a test bank"
          icon={<FactCheckOutlinedIcon />} color={BRAND.primary} to={`/org/${orgId}/assessment/tests`} />
        <ChoiceCard title="Reports / Leaderboards" text="Generate reports of students based on overall performance"
          icon={<LeaderboardOutlinedIcon />} color={BRAND.orange} to={`/org/${orgId}/reports/assessments`} />
      </Box>
      <AssessmentList />
    </>
  );
}
