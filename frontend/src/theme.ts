import {createTheme, type PaletteMode} from '@mui/material/styles';

export const createAppTheme = (mode: PaletteMode) => createTheme({
    palette: {
        mode,
        primary: mode === 'dark'
            ? {
                main: '#C084FC',
                light: '#E9D5FF',
                dark: '#7C3AED',
                contrastText: '#0b0320',
            }
            : {
                main: '#7C3AED',
                light: '#ede9fe',
                dark: '#4c1d95',
                contrastText: '#ffffff',
            },
        secondary: mode === 'dark'
            ? {
                main: '#FF87C0',
                light: '#FFD6E8',
                dark: '#D63384',
                contrastText: '#0b0320',
            }
            : {
                main: '#FF4081',
                light: '#FFD6E7',
                dark: '#C2185B',
                contrastText: '#ffffff',
            },
        success: {
            main: '#28a745',
            light: '#48c774',
            dark: '#208838',
            contrastText: '#ffffff',
        },
        error: {
            main: '#dc3545',
            light: '#e35d6a',
            dark: '#c82333',
            contrastText: '#ffffff',
        },
        warning: {
            main: '#FFB020',
            light: '#FFD39A',
            dark: '#C18600',
            contrastText: '#0b0320',
        },
        info: {
            main: '#B794F4',
            light: '#E9D5FF',
            dark: '#7C3AED',
            contrastText: '#0b0320',
        },
        background: mode === 'dark'
            ? {
                default: '#0b0212',
                paper: '#12031a',
            }
            : {
                default: '#FFF8FF',
                paper: '#FFFFFF',
            },
        text: mode === 'dark'
            ? {
                primary: '#ffffff',
                secondary: '#a0a0a0',
                disabled: '#6b7280',
            }
            : {
                primary: '#1a1a1a',
                secondary: '#666666',
                disabled: '#9e9e9e',
            },
        divider: mode === 'dark' ? '#2b1236' : '#F5E8F8',
    },
    typography: {
        fontFamily: "'Inter', 'Segoe UI', system-ui, -apple-system, sans-serif",
        h1: {
            fontSize: '2.5rem',
            lineHeight: 1.2,
            fontWeight: 700,
        },
        h2: {
            fontSize: '2rem',
            lineHeight: 1.3,
            fontWeight: 600,
        },
        h3: {
            fontSize: '1.5rem',
            lineHeight: 1.4,
            fontWeight: 600,
        },
        h4: {
            fontSize: '1.25rem',
            lineHeight: 1.4,
            fontWeight: 600,
        },
        h5: {
            fontSize: '1.125rem',
            lineHeight: 1.4,
            fontWeight: 600,
        },
        h6: {
            fontSize: '1rem',
            lineHeight: 1.4,
            fontWeight: 600,
        },
        body1: {
            fontSize: '1rem',
            lineHeight: 1.5,
        },
        body2: {
            fontSize: '0.875rem',
            lineHeight: 1.43,
        },
    },
    shape: {
        borderRadius: 8,
    },
    spacing: 8,
    shadows: mode === 'dark'
        ? [
            'none',
            '0 1px 2px 0 rgba(0, 0, 0, 0.3)',
            '0 1px 3px 0 rgba(0, 0, 0, 0.4)',
            '0 4px 6px -1px rgba(0, 0, 0, 0.4)',
            '0 6px 10px -1px rgba(0, 0, 0, 0.4)',
            '0 10px 15px -3px rgba(0, 0, 0, 0.5)',
            '0 12px 18px -3px rgba(0, 0, 0, 0.5)',
            '0 14px 20px -3px rgba(0, 0, 0, 0.5)',
            '0 16px 24px -4px rgba(0, 0, 0, 0.5)',
            '0 20px 25px -5px rgba(0, 0, 0, 0.5)',
            '0 24px 30px -5px rgba(0, 0, 0, 0.5)',
            '0 28px 35px -6px rgba(0, 0, 0, 0.5)',
            '0 32px 40px -6px rgba(0, 0, 0, 0.5)',
            '0 36px 45px -7px rgba(0, 0, 0, 0.5)',
            '0 40px 50px -7px rgba(0, 0, 0, 0.5)',
            '0 44px 55px -8px rgba(0, 0, 0, 0.5)',
            '0 48px 60px -8px rgba(0, 0, 0, 0.5)',
            '0 52px 65px -9px rgba(0, 0, 0, 0.5)',
            '0 56px 70px -9px rgba(0, 0, 0, 0.5)',
            '0 60px 75px -10px rgba(0, 0, 0, 0.5)',
            '0 64px 80px -10px rgba(0, 0, 0, 0.5)',
            '0 68px 85px -11px rgba(0, 0, 0, 0.5)',
            '0 72px 90px -11px rgba(0, 0, 0, 0.5)',
            '0 76px 95px -12px rgba(0, 0, 0, 0.5)',
            '0 80px 100px -12px rgba(0, 0, 0, 0.5)',
        ]
        : [
            'none',
            '0 1px 2px 0 rgba(0, 0, 0, 0.05)',
            '0 1px 3px 0 rgba(0, 0, 0, 0.1)',
            '0 4px 6px -1px rgba(0, 0, 0, 0.1)',
            '0 6px 10px -1px rgba(0, 0, 0, 0.1)',
            '0 10px 15px -3px rgba(0, 0, 0, 0.1)',
            '0 12px 18px -3px rgba(0, 0, 0, 0.1)',
            '0 14px 20px -3px rgba(0, 0, 0, 0.1)',
            '0 16px 24px -4px rgba(0, 0, 0, 0.1)',
            '0 20px 25px -5px rgba(0, 0, 0, 0.1)',
            '0 24px 30px -5px rgba(0, 0, 0, 0.1)',
            '0 28px 35px -6px rgba(0, 0, 0, 0.1)',
            '0 32px 40px -6px rgba(0, 0, 0, 0.1)',
            '0 36px 45px -7px rgba(0, 0, 0, 0.1)',
            '0 40px 50px -7px rgba(0, 0, 0, 0.1)',
            '0 44px 55px -8px rgba(0, 0, 0, 0.1)',
            '0 48px 60px -8px rgba(0, 0, 0, 0.1)',
            '0 52px 65px -9px rgba(0, 0, 0, 0.1)',
            '0 56px 70px -9px rgba(0, 0, 0, 0.1)',
            '0 60px 75px -10px rgba(0, 0, 0, 0.1)',
            '0 64px 80px -10px rgba(0, 0, 0, 0.1)',
            '0 68px 85px -11px rgba(0, 0, 0, 0.1)',
            '0 72px 90px -11px rgba(0, 0, 0, 0.1)',
            '0 76px 95px -12px rgba(0, 0, 0, 0.1)',
            '0 80px 100px -12px rgba(0, 0, 0, 0.1)',
        ],
    components: {
        MuiButton: {
            styleOverrides: {
                root: {
                    textTransform: 'none',
                    fontWeight: 500,
                },
            },
        },
        MuiCard: {
            styleOverrides: {
                root: {
                    backgroundImage: 'none',
                },
            },
        },
        MuiPaper: {
            styleOverrides: {
                root: {
                    backgroundImage: 'none',
                },
            },
        },
        MuiChip: {
            styleOverrides: {
                root: {
                    fontWeight: 500,
                },
            },
        },
    },
});
