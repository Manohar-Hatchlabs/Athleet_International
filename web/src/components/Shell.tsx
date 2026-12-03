import { useState, type FormEvent, type MouseEvent, type ReactElement } from 'react';
import {
  Alert, AppBar, Avatar, Badge, Box, Button, ButtonBase, Chip, Divider, Drawer, IconButton, InputAdornment, ListItemIcon,
  Menu, MenuItem, Popover, Stack, TextField, Toolbar, Tooltip, Typography, useMediaQuery, useTheme,
} from '@mui/material';
import { alpha } from '@mui/material/styles';
import MenuIcon from '@mui/icons-material/Menu';
import SearchIcon from '@mui/icons-material/Search';
import SettingsOutlinedIcon from '@mui/icons-material/SettingsOutlined';
import NotificationsNoneOutlinedIcon from '@mui/icons-material/NotificationsNoneOutlined';
import HomeOutlinedIcon from '@mui/icons-material/HomeOutlined';
import PeopleAltOutlinedIcon from '@mui/icons-material/PeopleAltOutlined';
import EventAvailableOutlinedIcon from '@mui/icons-material/EventAvailableOutlined';
import SchoolOutlinedIcon from '@mui/icons-material/SchoolOutlined';
import PersonOutlineIcon from '@mui/icons-material/PersonOutline';
import GroupsOutlinedIcon from '@mui/icons-material/GroupsOutlined';
import DescriptionOutlinedIcon from '@mui/icons-material/DescriptionOutlined';
import HandshakeOutlinedIcon from '@mui/icons-material/HandshakeOutlined';
import AccountBalanceWalletOutlinedIcon from '@mui/icons-material/AccountBalanceWalletOutlined';
import ChatBubbleOutlineIcon from '@mui/icons-material/ChatBubbleOutline';
import ArticleOutlinedIcon from '@mui/icons-material/ArticleOutlined';
import AssignmentTurnedInOutlinedIcon from '@mui/icons-material/AssignmentTurnedInOutlined';
import SportsOutlinedIcon from '@mui/icons-material/SportsOutlined';
import LogoutIcon from '@mui/icons-material/Logout';
import AccessTimeIcon from '@mui/icons-material/AccessTime';
import StorefrontOutlinedIcon from '@mui/icons-material/StorefrontOutlined';
import SwapHorizIcon from '@mui/icons-material/SwapHoriz';
import { useQuery } from '@tanstack/react-query';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { api } from '../api/client';
import { useAuth } from '../auth/AuthContext';
import { OrgProvider, useMyAccess, useOrgIdParam } from '../org/OrgContext';
import type { AppModule, MyAccess } from '../api/types';
import { BRAND } from '../theme';
import { Loading } from '../App';
import { MyAttendanceDialog } from './MyAttendanceDialog';
import { Logo } from './Logo';
import { EmptyState, Underline } from './common';

const DRAWER = 210;
const TOPBAR = 72;

interface NavItem {
  module: AppModule;
  label: string;
  path: string;
  icon: ReactElement;
  /** Built modules need the role's permission; not-built ones always show and open the Coming soon page. */
  built: boolean;
}

/** Side navigation in the design's order (Attendance sits after Student). */
function navItems(centerLabel: string): NavItem[] {
  return [
    { module: 'DASHBOARD', label: 'Dashboard', path: 'dashboard', icon: <HomeOutlinedIcon />, built: true },
    { module: 'STUDENT', label: 'Student', path: 'students', icon: <PeopleAltOutlinedIcon />, built: true },
    { module: 'ATTENDANCE', label: 'Attendance', path: 'attendance', icon: <EventAvailableOutlinedIcon />, built: true },
    { module: 'CENTER', label: centerLabel, path: 'classes', icon: <SchoolOutlinedIcon />, built: true },
    { module: 'ROLE', label: 'Roles', path: 'roles', icon: <PersonOutlineIcon />, built: true },
    { module: 'STAFF', label: 'Staff', path: 'staff', icon: <GroupsOutlinedIcon />, built: true },
    { module: 'REPORTS', label: 'Reports', path: 'reports', icon: <DescriptionOutlinedIcon />, built: false },
    { module: 'REQUEST', label: 'Request', path: 'request', icon: <HandshakeOutlinedIcon />, built: true },
    { module: 'EXPENSE', label: 'Expense', path: 'expense', icon: <AccountBalanceWalletOutlinedIcon />, built: true },
    { module: 'MESSAGING', label: 'Messaging', path: 'messaging', icon: <ChatBubbleOutlineIcon />, built: true },
    { module: 'POSTS', label: 'Posts', path: 'posts', icon: <ArticleOutlinedIcon />, built: true },
    { module: 'ASSESSMENT', label: 'Assessment', path: 'assessment', icon: <AssignmentTurnedInOutlinedIcon />, built: true },
    { module: 'COACHING_DRILLS', label: 'Coaching Drills', path: 'coaching-drills', icon: <SportsOutlinedIcon />, built: true },
    { module: 'FEES', label: 'Fees', path: 'fees', icon: <AccountBalanceWalletOutlinedIcon />, built: true },
  ];
}

export function isPrimaryView(access: MyAccess) {
  return !access.organization.parentId && sessionStorage.getItem('athleet.view') === 'primary';
}

const navItemSx = {
  display: 'flex', alignItems: 'center', gap: 1.5, width: '100%', justifyContent: 'flex-start',
  px: 2, py: 1.1, borderRadius: '6px', color: BRAND.text, fontSize: 14, textDecoration: 'none',
  '& svg': { fontSize: 20, color: BRAND.text },
  '&:hover': { bgcolor: alpha(BRAND.primary, 0.06) },
  '&.active': {
    bgcolor: BRAND.primary, color: '#fff', boxShadow: '0 4px 10px rgba(43,108,176,0.3)',
    '& svg': { color: '#fff' },
  },
} as const;

function Sidebar({ items, onNavigate, onLogout }: { items: NavItem[]; onNavigate: () => void; onLogout: () => void }) {
  return (
    <Box sx={{ bgcolor: '#fff', height: '100%', display: 'flex', flexDirection: 'column', px: 1.5 }}>
      <Box sx={{ display: 'flex', justifyContent: 'center', pt: 3, pb: 3 }}>
        <Logo size={60} />
      </Box>
      <Stack component="nav" aria-label="Main" spacing={0.75} sx={{ flexGrow: 1, overflowY: 'auto', pb: 2 }}>
        {items.map((i) => (
          <ButtonBase key={i.path} component={NavLink} to={i.path} onClick={onNavigate} sx={navItemSx}>
            {i.icon}
            <span>{i.label}</span>
          </ButtonBase>
        ))}
      </Stack>
      <Box sx={{ py: 2.5 }}>
        <ButtonBase onClick={onLogout} sx={{ ...navItemSx, '&.active': undefined }}>
          <LogoutIcon />
          <span>Logout</span>
        </ButtonBase>
      </Box>
    </Box>
  );
}

function TopIcon({ title, onClick, children, badge }: { title: string; onClick: (e: MouseEvent<HTMLElement>) => void; children: ReactElement; badge?: number }) {
  return (
    <Tooltip title={title}>
      <IconButton aria-label={title} onClick={onClick} sx={{ color: BRAND.navy, '& svg': { fontSize: 26 } }}>
        <Badge badgeContent={badge || null} color="error">{children}</Badge>
      </IconButton>
    </Tooltip>
  );
}

function Layout({ access }: { access: MyAccess }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const theme = useTheme();
  const desktop = useMediaQuery(theme.breakpoints.up('md'));
  const [mobileOpen, setMobileOpen] = useState(false);
  const [menuEl, setMenuEl] = useState<HTMLElement | null>(null);
  const [searchEl, setSearchEl] = useState<HTMLElement | null>(null);
  const [bellEl, setBellEl] = useState<HTMLElement | null>(null);
  const [query, setQuery] = useState('');
  const [myAttendance, setMyAttendance] = useState(false);
  const org = access.organization;
  const primary = isPrimaryView(access);
  const rank = { NONE: 0, VIEW: 1, MANAGE: 2 } as const;
  const allowed = (m: AppModule) => rank[access.permissions[m] ?? 'NONE'] >= 1;
  const items = navItems(org.centerLabel || 'Center').filter((i) => !i.built || allowed(i.module));
  const doLogout = () => logout().then(() => navigate('/login'));
  const unreadQuery = useQuery({
    queryKey: ['messaging-unread', org.id],
    queryFn: () => api.get<{ unreadCount: number }>(`/orgs/${org.id}/messaging/unread-count`),
    enabled: allowed('MESSAGING'),
  });

  // The only global search the backend offers is the student list search.
  const submitSearch = (e: FormEvent) => {
    e.preventDefault();
    const q = query.trim();
    setSearchEl(null);
    navigate(q ? `students?search=${encodeURIComponent(q)}` : 'students');
  };

  return (
    <Box sx={{ display: 'flex', minHeight: '100vh', bgcolor: 'background.default' }}>
      <AppBar position="fixed" elevation={0} color="inherit"
        sx={{ bgcolor: '#fff', width: { md: `calc(100% - ${DRAWER}px)` }, ml: { md: `${DRAWER}px` } }}>
        <Toolbar sx={{ minHeight: `${TOPBAR}px !important`, px: { xs: 2, md: 3 } }}>
          {!desktop && (
            <IconButton edge="start" onClick={() => setMobileOpen(true)} aria-label="Open menu" sx={{ mr: 1, color: BRAND.navy }}>
              <MenuIcon />
            </IconButton>
          )}
          <Stack direction="row" spacing={1.5} alignItems="center" sx={{ flexGrow: 1, minWidth: 0 }}>
            <Typography noWrap title={org.name} sx={{ fontSize: 20, fontWeight: 700, color: BRAND.navy }}>{org.name}</Typography>
            {primary && <Chip size="small" label="Primary view" color="primary" variant="outlined" />}
          </Stack>
          <Stack direction="row" spacing={{ xs: 0, sm: 1.5 }} alignItems="center">
            {allowed('STUDENT') && <TopIcon title="Search students" onClick={(e) => setSearchEl(e.currentTarget)}><SearchIcon /></TopIcon>}
            {allowed('SETTINGS') && <TopIcon title="Settings" onClick={() => navigate('settings')}><SettingsOutlinedIcon /></TopIcon>}
            <TopIcon title="Notifications" badge={unreadQuery.data?.unreadCount} onClick={(e) => setBellEl(e.currentTarget)}>
              <NotificationsNoneOutlinedIcon />
            </TopIcon>
            <IconButton onClick={(e) => setMenuEl(e.currentTarget)} aria-label="Account menu" sx={{ p: 0.5 }}>
              <Avatar sx={{ width: 40, height: 40, bgcolor: BRAND.primary, fontSize: 16, fontWeight: 700 }}>
                {(user?.firstName?.[0] ?? '?').toUpperCase()}
              </Avatar>
            </IconButton>
          </Stack>
        </Toolbar>
      </AppBar>

      <Popover open={!!searchEl} anchorEl={searchEl} onClose={() => setSearchEl(null)}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }} transformOrigin={{ vertical: 'top', horizontal: 'right' }}
        slotProps={{ paper: { sx: { mt: 1, p: 2, width: 340, borderRadius: 2 } } }}>
        <form onSubmit={submitSearch}>
          <TextField autoFocus placeholder="Search students by name or ID" value={query} onChange={(e) => setQuery(e.target.value)}
            inputProps={{ maxLength: 100, 'aria-label': 'Search students' }}
            InputProps={{ startAdornment: <InputAdornment position="start"><SearchIcon fontSize="small" /></InputAdornment> }} />
        </form>
      </Popover>

      <Popover open={!!bellEl} anchorEl={bellEl} onClose={() => setBellEl(null)}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }} transformOrigin={{ vertical: 'top', horizontal: 'right' }}
        slotProps={{ paper: { sx: { mt: 1, width: 320, borderRadius: 2 } } }}>
        <Box sx={{ px: 2.5, pt: 2 }}>
          <Typography fontWeight={700}>Notifications</Typography>
          <Underline width={28} sx={{ mt: 0.5 }} />
        </Box>
        {allowed('MESSAGING') ? (
          <Box sx={{ p: 2.5 }}>
            <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
              {unreadQuery.data?.unreadCount
                ? `You have ${unreadQuery.data.unreadCount} unread message(s).`
                : 'No unread notifications.'}
            </Typography>
            <Button variant="contained" size="small" fullWidth onClick={() => { setBellEl(null); navigate('messaging'); }}>
              Open Messaging Inbox
            </Button>
          </Box>
        ) : (
          <EmptyState text="No notifications available." icon={<NotificationsNoneOutlinedIcon />} />
        )}
      </Popover>

      <Menu anchorEl={menuEl} open={!!menuEl} onClose={() => setMenuEl(null)}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }} transformOrigin={{ vertical: 'top', horizontal: 'right' }}
        slotProps={{ paper: { sx: { mt: 1, minWidth: 240 } } }}>
        <Box sx={{ px: 2, py: 1.5 }}>
          <Typography fontWeight={700} noWrap>{user?.firstName} {user?.lastName ?? ''}</Typography>
          {user?.email && <Typography variant="body2" color="text.secondary" noWrap>{user.email}</Typography>}
        </Box>
        <Divider />
        <MenuItem onClick={() => { setMenuEl(null); navigate('profile'); }}>
          <ListItemIcon><StorefrontOutlinedIcon fontSize="small" /></ListItemIcon>Academy Profile
        </MenuItem>
        <MenuItem onClick={() => { setMenuEl(null); setMyAttendance(true); }}>
          <ListItemIcon><AccessTimeIcon fontSize="small" /></ListItemIcon>My attendance
        </MenuItem>
        <MenuItem onClick={() => { setMenuEl(null); navigate('/organizations'); }}>
          <ListItemIcon><SwapHorizIcon fontSize="small" /></ListItemIcon>
          Switch academy
          {access.affiliateCount > 0 && <Chip size="small" label={access.affiliateCount} sx={{ ml: 'auto', height: 20 }} />}
        </MenuItem>
        <Divider />
        <MenuItem onClick={() => { setMenuEl(null); doLogout(); }} sx={{ color: 'error.main' }}>
          <ListItemIcon><LogoutIcon fontSize="small" color="error" /></ListItemIcon>Logout
        </MenuItem>
      </Menu>

      <MyAttendanceDialog open={myAttendance} onClose={() => setMyAttendance(false)} />

      <Box component="aside" sx={{ width: { md: DRAWER }, flexShrink: { md: 0 } }}>
        <Drawer
          variant={desktop ? 'permanent' : 'temporary'}
          open={desktop || mobileOpen}
          onClose={() => setMobileOpen(false)}
          ModalProps={{ keepMounted: true }}
          sx={{ '& .MuiDrawer-paper': { width: DRAWER, border: 0, boxShadow: desktop ? 'none' : undefined } }}
        >
          <Sidebar items={items} onNavigate={() => setMobileOpen(false)} onLogout={doLogout} />
        </Drawer>
      </Box>
      <Box component="main" sx={{ flexGrow: 1, minWidth: 0, px: { xs: 2, md: 3, lg: 4 }, pb: 4, pt: { xs: 3, md: 4 }, mt: `${TOPBAR}px` }}>
        <Outlet />
      </Box>
    </Box>
  );
}

export function Shell() {
  const orgId = useOrgIdParam();
  const { data, isLoading, isError } = useMyAccess(orgId);
  if (isLoading) return <Loading />;
  if (isError || !data) {
    return (
      <Box sx={{ p: 4 }}>
        <Alert severity="error" action={<Button href="/organizations">Choose academy</Button>}>
          This academy was not found or you do not have access to it.
        </Alert>
      </Box>
    );
  }
  return (
    <OrgProvider access={data}>
      <Layout access={data} />
    </OrgProvider>
  );
}
