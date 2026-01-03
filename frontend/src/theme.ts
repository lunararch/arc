import {createTheme, type PaletteMode} from '@mui/material/styles';

export const glassStyles = {
    card: {
        background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.08) 0%, rgba(255, 135, 192, 0.06) 100%)',
        backdropFilter: 'blur(12px)',
        backgroundColor: 'rgba(30, 20, 50, 0.6)',
        border: '1px solid rgba(192, 132, 252, 0.2)',
        boxShadow: '0 8px 32px 0 rgba(31, 38, 135, 0.2)',
    },
    cardHover: {
        background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.12) 0%, rgba(255, 135, 192, 0.10) 100%)',
        borderColor: 'rgba(192, 132, 252, 0.4)',
        boxShadow: '0 8px 32px 0 rgba(192, 132, 252, 0.25)',
        transform: 'translateY(-4px)',
    },
    cardSecondary: {
        background: 'linear-gradient(135deg, rgba(255, 135, 192, 0.08) 0%, rgba(192, 132, 252, 0.06) 100%)',
        backdropFilter: 'blur(12px)',
        backgroundColor: 'rgba(30, 20, 50, 0.6)',
        border: '1px solid rgba(255, 135, 192, 0.2)',
        boxShadow: '0 8px 32px 0 rgba(31, 38, 135, 0.2)',
    },
    cardSuccess: {
        background: 'linear-gradient(135deg, rgba(40, 167, 69, 0.08) 0%, rgba(192, 132, 252, 0.06) 100%)',
        backdropFilter: 'blur(12px)',
        backgroundColor: 'rgba(30, 20, 50, 0.6)',
        border: '1px solid rgba(40, 167, 69, 0.2)',
        boxShadow: '0 8px 32px 0 rgba(31, 38, 135, 0.2)',
    },
    cardWarning: {
        background: 'linear-gradient(135deg, rgba(255, 176, 32, 0.08) 0%, rgba(192, 132, 252, 0.06) 100%)',
        backdropFilter: 'blur(12px)',
        backgroundColor: 'rgba(30, 20, 50, 0.6)',
        border: '1px solid rgba(255, 176, 32, 0.2)',
        boxShadow: '0 8px 32px 0 rgba(31, 38, 135, 0.2)',
    },
    paper: {
        background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.05) 0%, rgba(255, 135, 192, 0.03) 100%)',
        backdropFilter: 'blur(16px)',
        backgroundColor: 'rgba(35, 25, 55, 0.7)',
        border: '1px solid rgba(192, 132, 252, 0.15)',
    },
    appBar: {
        background: 'linear-gradient(90deg, rgba(45, 30, 70, 0.85) 0%, rgba(35, 25, 60, 0.85) 100%)',
        backdropFilter: 'blur(20px)',
        borderBottom: '1px solid rgba(192, 132, 252, 0.2)',
    },
    input: {
        backgroundColor: 'rgba(192, 132, 252, 0.08)',
        border: '1px solid rgba(192, 132, 252, 0.2)',
        '&:hover': {
            borderColor: 'rgba(192, 132, 252, 0.4)',
        },
        '&:focus': {
            borderColor: '#C084FC',
            boxShadow: '0 0 0 3px rgba(192, 132, 252, 0.15)',
        },
    },
    button: {
        background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.15) 0%, rgba(255, 135, 192, 0.15) 100%)',
        backdropFilter: 'blur(8px)',
        border: '1px solid rgba(192, 132, 252, 0.3)',
        '&:hover': {
            background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.25) 0%, rgba(255, 135, 192, 0.25) 100%)',
            borderColor: 'rgba(192, 132, 252, 0.5)',
        },
    },
    gradientText: {
        background: 'linear-gradient(135deg, #C084FC 0%, #FF87C0 100%)',
        backgroundClip: 'text',
        WebkitBackgroundClip: 'text',
        WebkitTextFillColor: 'transparent',
    },
};

export const createAppTheme = (mode: PaletteMode) => createTheme({
    palette: {
        mode,
        primary: mode === 'dark'
            ? {
                main: '#C084FC',
                light: '#E9D5FF',
                dark: '#9333EA',
                contrastText: '#ffffff',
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
                dark: '#E91E8C',
                contrastText: '#ffffff',
            }
            : {
                main: '#FF4081',
                light: '#FFD6E7',
                dark: '#C2185B',
                contrastText: '#ffffff',
            },
        success: {
            main: '#10B981',
            light: '#34D399',
            dark: '#059669',
            contrastText: '#ffffff',
        },
        error: {
            main: '#EF4444',
            light: '#F87171',
            dark: '#DC2626',
            contrastText: '#ffffff',
        },
        warning: {
            main: '#F59E0B',
            light: '#FBBF24',
            dark: '#D97706',
            contrastText: '#1a1a1a',
        },
        info: {
            main: '#38BDF8',
            light: '#7DD3FC',
            dark: '#0EA5E9',
            contrastText: '#1a1a1a',
        },
        background: mode === 'dark'
            ? {
                default: '#1a1225',
                paper: '#241832',
            }
            : {
                default: '#FFF8FF',
                paper: '#FFFFFF',
            },
        text: mode === 'dark'
            ? {
                primary: '#F8FAFC',
                secondary: '#CBD5E1',
                disabled: '#64748B',
            }
            : {
                primary: '#1a1a1a',
                secondary: '#666666',
                disabled: '#9e9e9e',
            },
        divider: mode === 'dark' ? 'rgba(192, 132, 252, 0.15)' : '#F5E8F8',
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
        MuiCssBaseline: {
            styleOverrides: mode === 'dark' ? {
                body: {
                    background: 'linear-gradient(135deg, #1a1225 0%, #2d1b3d 50%, #1a1225 100%)',
                    backgroundAttachment: 'fixed',
                    minHeight: '100vh',
                },
            } : {},
        },
        MuiButton: {
            styleOverrides: {
                root: {
                    textTransform: 'none',
                    fontWeight: 600,
                    borderRadius: 12,
                    transition: 'all 0.2s ease',
                },
                contained: mode === 'dark' ? {
                    background: 'linear-gradient(135deg, #C084FC 0%, #9333EA 100%)',
                    boxShadow: '0 4px 15px rgba(192, 132, 252, 0.3)',
                    '&:hover': {
                        background: 'linear-gradient(135deg, #9333EA 0%, #7C3AED 100%)',
                        boxShadow: '0 6px 20px rgba(192, 132, 252, 0.4)',
                        transform: 'translateY(-2px)',
                    },
                } : {},
                outlined: mode === 'dark' ? {
                    borderColor: 'rgba(192, 132, 252, 0.5)',
                    backgroundColor: 'rgba(192, 132, 252, 0.08)',
                    '&:hover': {
                        borderColor: '#C084FC',
                        backgroundColor: 'rgba(192, 132, 252, 0.15)',
                    },
                } : {},
            },
        },
        MuiCard: {
            styleOverrides: {
                root: mode === 'dark' ? {
                    backgroundImage: 'none',
                    background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.08) 0%, rgba(255, 135, 192, 0.06) 100%)',
                    backdropFilter: 'blur(12px)',
                    backgroundColor: 'rgba(30, 20, 50, 0.6)',
                    border: '1px solid rgba(192, 132, 252, 0.2)',
                    boxShadow: '0 8px 32px 0 rgba(31, 38, 135, 0.2)',
                    borderRadius: 16,
                    transition: 'all 0.3s ease',
                    '&:hover': {
                        borderColor: 'rgba(192, 132, 252, 0.35)',
                        boxShadow: '0 12px 40px 0 rgba(192, 132, 252, 0.2)',
                    },
                } : {
                    backgroundImage: 'none',
                },
            },
        },
        MuiPaper: {
            styleOverrides: {
                root: mode === 'dark' ? {
                    backgroundImage: 'none',
                    background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.05) 0%, rgba(255, 135, 192, 0.03) 100%)',
                    backdropFilter: 'blur(16px)',
                    backgroundColor: 'rgba(35, 25, 55, 0.7)',
                    border: '1px solid rgba(192, 132, 252, 0.15)',
                    borderRadius: 12,
                } : {
                    backgroundImage: 'none',
                },
            },
        },
        MuiTextField: {
            styleOverrides: {
                root: mode === 'dark' ? {
                    '& .MuiOutlinedInput-root': {
                        backgroundColor: 'rgba(192, 132, 252, 0.06)',
                        borderRadius: 12,
                        '& fieldset': {
                            borderColor: 'rgba(192, 132, 252, 0.2)',
                        },
                        '&:hover fieldset': {
                            borderColor: 'rgba(192, 132, 252, 0.4)',
                        },
                        '&.Mui-focused fieldset': {
                            borderColor: '#C084FC',
                            boxShadow: '0 0 0 3px rgba(192, 132, 252, 0.15)',
                        },
                    },
                } : {},
            },
        },
        MuiChip: {
            styleOverrides: {
                root: {
                    fontWeight: 600,
                    borderRadius: 8,
                },
                filled: mode === 'dark' ? {
                    backgroundColor: 'rgba(192, 132, 252, 0.2)',
                    color: '#E9D5FF',
                } : {},
                outlined: mode === 'dark' ? {
                    borderColor: 'rgba(192, 132, 252, 0.4)',
                } : {},
            },
        },
        MuiTab: {
            styleOverrides: {
                root: mode === 'dark' ? {
                    textTransform: 'none',
                    fontWeight: 500,
                    borderRadius: 8,
                    margin: '0 4px',
                    '&.Mui-selected': {
                        backgroundColor: 'rgba(192, 132, 252, 0.15)',
                    },
                } : {},
            },
        },
        MuiTabs: {
            styleOverrides: {
                indicator: mode === 'dark' ? {
                    background: 'linear-gradient(90deg, #C084FC 0%, #FF87C0 100%)',
                    height: 3,
                    borderRadius: 3,
                } : {},
            },
        },
        MuiDialog: {
            styleOverrides: {
                paper: mode === 'dark' ? {
                    background: 'linear-gradient(135deg, rgba(45, 30, 70, 0.95) 0%, rgba(35, 25, 60, 0.95) 100%)',
                    backdropFilter: 'blur(20px)',
                    border: '1px solid rgba(192, 132, 252, 0.2)',
                    borderRadius: 16,
                } : {},
            },
        },
        MuiMenu: {
            styleOverrides: {
                paper: mode === 'dark' ? {
                    background: 'linear-gradient(135deg, rgba(45, 30, 70, 0.95) 0%, rgba(35, 25, 60, 0.95) 100%)',
                    backdropFilter: 'blur(20px)',
                    border: '1px solid rgba(192, 132, 252, 0.2)',
                    borderRadius: 12,
                } : {},
            },
        },
        MuiMenuItem: {
            styleOverrides: {
                root: mode === 'dark' ? {
                    borderRadius: 8,
                    margin: '2px 8px',
                    '&:hover': {
                        backgroundColor: 'rgba(192, 132, 252, 0.15)',
                    },
                    '&.Mui-selected': {
                        backgroundColor: 'rgba(192, 132, 252, 0.2)',
                        '&:hover': {
                            backgroundColor: 'rgba(192, 132, 252, 0.25)',
                        },
                    },
                } : {},
            },
        },
        MuiAlert: {
            styleOverrides: {
                root: mode === 'dark' ? {
                    borderRadius: 12,
                    backdropFilter: 'blur(8px)',
                } : {},
                standardSuccess: mode === 'dark' ? {
                    backgroundColor: 'rgba(16, 185, 129, 0.15)',
                    border: '1px solid rgba(16, 185, 129, 0.3)',
                } : {},
                standardError: mode === 'dark' ? {
                    backgroundColor: 'rgba(239, 68, 68, 0.15)',
                    border: '1px solid rgba(239, 68, 68, 0.3)',
                } : {},
                standardWarning: mode === 'dark' ? {
                    backgroundColor: 'rgba(245, 158, 11, 0.15)',
                    border: '1px solid rgba(245, 158, 11, 0.3)',
                } : {},
                standardInfo: mode === 'dark' ? {
                    backgroundColor: 'rgba(56, 189, 248, 0.15)',
                    border: '1px solid rgba(56, 189, 248, 0.3)',
                } : {},
            },
        },
        MuiTableContainer: {
            styleOverrides: {
                root: mode === 'dark' ? {
                    background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.05) 0%, rgba(255, 135, 192, 0.03) 100%)',
                    backdropFilter: 'blur(12px)',
                    border: '1px solid rgba(192, 132, 252, 0.15)',
                    borderRadius: 12,
                } : {},
            },
        },
        MuiTableHead: {
            styleOverrides: {
                root: mode === 'dark' ? {
                    backgroundColor: 'rgba(192, 132, 252, 0.1)',
                    '& .MuiTableCell-head': {
                        fontWeight: 700,
                        color: '#E9D5FF',
                    },
                } : {},
            },
        },
        MuiTableCell: {
            styleOverrides: {
                root: mode === 'dark' ? {
                    borderColor: 'rgba(192, 132, 252, 0.1)',
                } : {},
            },
        },
        MuiListItemButton: {
            styleOverrides: {
                root: mode === 'dark' ? {
                    borderRadius: 8,
                    '&:hover': {
                        backgroundColor: 'rgba(192, 132, 252, 0.1)',
                    },
                    '&.Mui-selected': {
                        backgroundColor: 'rgba(192, 132, 252, 0.15)',
                        '&:hover': {
                            backgroundColor: 'rgba(192, 132, 252, 0.2)',
                        },
                    },
                } : {},
            },
        },
        MuiAppBar: {
            styleOverrides: {
                root: mode === 'dark' ? {
                    background: 'linear-gradient(90deg, rgba(45, 30, 70, 0.85) 0%, rgba(35, 25, 60, 0.85) 100%)',
                    backdropFilter: 'blur(20px)',
                    borderBottom: '1px solid rgba(192, 132, 252, 0.2)',
                    boxShadow: '0 4px 30px rgba(0, 0, 0, 0.3)',
                } : {},
            },
        },
        MuiTooltip: {
            styleOverrides: {
                tooltip: mode === 'dark' ? {
                    backgroundColor: 'rgba(45, 30, 70, 0.95)',
                    backdropFilter: 'blur(8px)',
                    border: '1px solid rgba(192, 132, 252, 0.2)',
                    borderRadius: 8,
                } : {},
            },
        },
        MuiSkeleton: {
            styleOverrides: {
                root: mode === 'dark' ? {
                    backgroundColor: 'rgba(192, 132, 252, 0.1)',
                } : {},
            },
        },
    },
});