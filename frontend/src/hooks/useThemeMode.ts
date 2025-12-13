import {useContext} from 'react';
import {ThemeContext} from '../context/ThemeContext.context';

export function useThemeMode() {
    const context = useContext(ThemeContext);

    if (!context) {
        throw new Error('useThemeMode must be used within a ThemeProvider');
    }

    return context;
}
