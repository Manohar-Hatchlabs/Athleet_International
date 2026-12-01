import { alpha, createTheme } from '@mui/material/styles';

/** Design tokens from the Athleet admin mock-ups. */
export const BRAND = {
  primary: '#2B6CB0',
  navy: '#1E3A5F',
  orange: '#F57C00',
  red: '#EF4444',
  pink: '#FF3D7F',
  green: '#22C55E',
  bg: '#F3F6FB',
  tableHead: '#F5F8FC',
  border: '#E6EBF2',
  text: '#1F2937',
  muted: '#6B7280',
  cardShadow: '0 2px 6px rgba(16, 24, 40, 0.08)',
} as const;

export const theme = createTheme({
  palette: {
    primary: { main: BRAND.primary },
    secondary: { main: BRAND.orange, contrastText: '#fff' },
    error: { main: BRAND.red },
    success: { main: BRAND.green, contrastText: '#fff' },
    background: { default: BRAND.bg, paper: '#ffffff' },
    text: { primary: BRAND.text, secondary: BRAND.muted },
    divider: BRAND.border,
  },
  typography: {
    fontFamily: 'Roboto, "Helvetica Neue", Arial, sans-serif',
    button: { textTransform: 'none', fontWeight: 500 },
    h4: { fontWeight: 700 },
    h5: { fontWeight: 700 },
    h6: { fontWeight: 700 },
  },
  shape: { borderRadius: 8 },
  components: {
    MuiCssBaseline: { styleOverrides: { body: { backgroundColor: BRAND.bg } } },
    MuiTextField: { defaultProps: { size: 'small', fullWidth: true } },
    MuiFormControl: { defaultProps: { size: 'small', fullWidth: true } },
    MuiButton: {
      defaultProps: { disableElevation: true },
      styleOverrides: { root: { borderRadius: 6, paddingInline: 16 } },
    },
    MuiPaper: {
      styleOverrides: {
        rounded: { borderRadius: 8 },
        outlined: { borderColor: 'transparent', boxShadow: BRAND.cardShadow },
      },
    },
    MuiCard: { defaultProps: { variant: 'outlined' } },
    MuiTableCell: {
      styleOverrides: {
        root: { borderBottomColor: BRAND.border, paddingTop: 14, paddingBottom: 14 },
        head: { fontWeight: 500, color: BRAND.text, backgroundColor: BRAND.tableHead, borderBottom: 0, whiteSpace: 'nowrap' },
        sizeSmall: { paddingTop: 12, paddingBottom: 12 },
      },
    },
    MuiTableRow: {
      styleOverrides: { hover: { '&:hover': { backgroundColor: alpha(BRAND.primary, 0.03) } } },
    },
    MuiChip: { styleOverrides: { root: { fontWeight: 500 } } },
    MuiTabs: {
      styleOverrides: { indicator: { backgroundColor: BRAND.orange, height: 3, borderRadius: 2 } },
    },
    MuiTab: {
      styleOverrides: { root: { textTransform: 'none', fontWeight: 500, '&.Mui-selected': { color: BRAND.text } } },
    },
    MuiDialog: { styleOverrides: { paper: { borderRadius: 12 } } },
    MuiDialogTitle: {
      styleOverrides: {
        root: {
          fontWeight: 700,
          fontSize: 20,
          paddingBottom: 20,
          position: 'relative',
          '&::after': {
            content: '""', position: 'absolute', left: 24, bottom: 10, width: 36, height: 3,
            borderRadius: 2, backgroundColor: BRAND.orange,
          },
        },
      },
    },
    MuiDialogActions: { styleOverrides: { root: { padding: '12px 24px 20px' } } },
    MuiMenu: { styleOverrides: { paper: { boxShadow: '0 6px 24px rgba(16,24,40,0.12)', borderRadius: 8 } } },
    MuiAlert: { styleOverrides: { root: { borderRadius: 8 } } },
  },
});
