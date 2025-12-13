import type {ReactNode} from 'react';
import {useEffect, useState} from 'react';
import {ThemeProvider as MuiThemeProvider} from '@mui/material/styles';
import CssBaseline from '@mui/material/CssBaseline';
import type {PaletteMode} from '@mui/material';
import {useSystemTheme} from '../hooks/useSystemTheme';
import {ThemeContext, type ThemeMode} from './ThemeContext.context';
import {createAppTheme} from '../theme';

type Props = {
    children: ReactNode;
};

function hexToRgb(hex: string) {
    const h = hex.replace('#', '').trim();
    const full = h.length === 3 ? h.split('').map(c => c + c).join('') : h;
    const bigint = parseInt(full, 16);
    const r = (bigint >> 16) & 255;
    const g = (bigint >> 8) & 255;
    const b = bigint & 255;
    return `${r}, ${g}, ${b}`;
}

export function ThemeProvider({children}: Props) {
    const [themeMode, setThemeModeState] = useState<ThemeMode>(() => {
        const saved = localStorage.getItem('themeMode');
        return (saved as ThemeMode) || 'dark';
    });

    const systemTheme = useSystemTheme();

    const actualMode: PaletteMode = themeMode === 'system' ? systemTheme : themeMode;

    const setThemeMode = (mode: ThemeMode) => {
        setThemeModeState(mode);
        localStorage.setItem('themeMode', mode);
    };

    const theme = createAppTheme(actualMode);

    useEffect(() => {
        const root = document.documentElement;

        const bgDefault = String(theme.palette.background.default || '#000000');
        const bgPaper = String(theme.palette.background.paper || '#111111');
        const primary = String(theme.palette.primary.main || '#000000');
        const divider = String(theme.palette.divider || 'rgba(0,0,0,0.12)');
        const textPrimary = String(theme.palette.text?.primary || '#ffffff');
        const textSecondary = String(theme.palette.text?.secondary || 'rgba(255,255,255,0.7)');

        const bgDefaultRgb = hexToRgb(bgDefault);
        const bgPaperRgb = hexToRgb(bgPaper);
        const primaryRgb = hexToRgb(primary);

        root.style.setProperty('--overlay-backdrop', actualMode === 'dark' ? 'rgba(0,0,0,0.85)' : 'rgba(0,0,0,0.6)');
        root.style.setProperty('--overlay-surface', bgPaper);
        root.style.setProperty('--overlay-surface-rgb', bgPaperRgb);
        root.style.setProperty('--overlay-surface-strong', `rgba(${bgDefaultRgb}, 0.98)`);
        root.style.setProperty('--overlay-topbar-gradient', `linear-gradient(180deg, rgba(${bgPaperRgb}, 0.95) 0%, rgba(${bgPaperRgb}, 0.7) 100%)`);
        root.style.setProperty('--overlay-topbar-border', `rgba(${primaryRgb}, 0.18)`);
        root.style.setProperty('--overlay-accent', primary);
        root.style.setProperty('--overlay-accent-rgb', primaryRgb);
        root.style.setProperty('--overlay-accent-shadow', `rgba(${primaryRgb}, 0.3)`);
        root.style.setProperty('--overlay-text-main', textPrimary);
        root.style.setProperty('--overlay-text-muted', textSecondary);
        root.style.setProperty('--overlay-border', divider);
        root.style.setProperty('--overlay-scrollbar-track', actualMode === 'dark' ? `rgba(${bgPaperRgb}, 0.35)` : '#f0f0f0');
        root.style.setProperty('--overlay-scrollbar-thumb', `rgba(${primaryRgb}, 0.4)`);
        root.style.setProperty('--overlay-close-btn-bg', `linear-gradient(135deg, rgba(${primaryRgb}, 0.95) 0%, rgba(${primaryRgb}, 0.78) 100%)`);
        root.style.setProperty('--overlay-close-btn-hover-bg', `linear-gradient(135deg, rgba(${primaryRgb}, 0.78) 0%, rgba(${primaryRgb}, 0.6) 100%)`);
        root.style.setProperty('--overlay-close-hover-bg', `rgba(${primaryRgb}, 0.8)`);
        root.style.setProperty('--overlay-close-hover-border', `rgba(${primaryRgb}, 0.6)`);

        root.style.setProperty('--overlay-btn-bg', `rgba(${bgPaperRgb}, 0.6)`);
        root.style.setProperty('--overlay-btn-border', `rgba(${primaryRgb}, 0.18)`);
        root.style.setProperty('--overlay-btn-hover-bg', `rgba(${bgPaperRgb}, 0.75)`);
        root.style.setProperty('--overlay-btn-text', theme.palette.text?.primary || '#fff');
        root.style.setProperty('--overlay-accent-border-hover', `rgba(${primaryRgb}, 0.4)`);
        root.style.setProperty('--overlay-accent-border-active', `rgba(${primaryRgb}, 0.6)`);
        root.style.setProperty('--overlay-btn-active-bg', `linear-gradient(135deg, rgba(${primaryRgb}, 0.32) 0%, rgba(${primaryRgb}, 0.2) 100%)`);
        root.style.setProperty('--overlay-ctrl-text', theme.palette.primary.contrastText || (theme.palette.text?.primary || '#fff'));
        root.style.setProperty('--overlay-ctrl-text-active', theme.palette.primary.contrastText || (theme.palette.text?.primary || '#fff'));

        root.style.setProperty('--overlay-window-bg', `linear-gradient(180deg, rgba(${bgPaperRgb}, 0.98) 0%, rgba(${bgDefaultRgb}, 0.98) 100%)`);
        root.style.setProperty('--overlay-window-header-bg', `linear-gradient(135deg, rgba(${bgPaperRgb}, 0.9) 0%, rgba(${bgPaperRgb}, 0.8) 100%)`);

        root.style.setProperty('--overlay-pin-bg', `rgba(${primaryRgb}, 0.32)`);
        root.style.setProperty('--overlay-pin-border', `rgba(${primaryRgb}, 0.5)`);

        root.style.setProperty('--overlay-resize-bg', `linear-gradient(135deg, transparent 0%, transparent 50%, rgba(${primaryRgb}, 0.3) 50%, rgba(${primaryRgb}, 0.3) 100%)`);
        root.style.setProperty('--overlay-resize-hover-bg', `linear-gradient(135deg, transparent 0%, transparent 50%, rgba(${primaryRgb}, 0.5) 50%, rgba(${primaryRgb}, 0.5) 100%)`);
    }, [theme, actualMode]);

    return (
        <ThemeContext.Provider value={{themeMode, setThemeMode, actualMode}}>
            <MuiThemeProvider theme={theme}>
                <CssBaseline/>
                {children}
            </MuiThemeProvider>
        </ThemeContext.Provider>
    );
}
