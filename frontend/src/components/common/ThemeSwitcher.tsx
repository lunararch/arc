import {IconButton, ListItemIcon, ListItemText, Menu, MenuItem, Tooltip} from '@mui/material';
import type {MouseEvent} from 'react';
import {useState} from 'react';
import Brightness4Icon from '@mui/icons-material/Brightness4';
import Brightness7Icon from '@mui/icons-material/Brightness7';
import BrightnessAutoIcon from '@mui/icons-material/BrightnessAuto';
import CheckIcon from '@mui/icons-material/Check';
import {useThemeMode} from '../../hooks/useThemeMode';

export function ThemeSwitcher() {
    const {themeMode, setThemeMode, actualMode} = useThemeMode();
    const [anchorEl, setAnchorEl] = useState<null | HTMLElement>(null);
    const open = Boolean(anchorEl);

    const handleClick = (event: MouseEvent<HTMLButtonElement>) => {
        setAnchorEl(event.currentTarget);
    };

    const handleClose = () => {
        setAnchorEl(null);
    };

    const handleSelectMode = (mode: 'light' | 'dark' | 'system') => {
        setThemeMode(mode);
        handleClose();
    };

    const getIcon = () => {
        if (themeMode === 'system') {
            return <BrightnessAutoIcon/>;
        }
        return actualMode === 'dark' ? <Brightness4Icon/> : <Brightness7Icon/>;
    };

    const getTooltip = () => {
        if (themeMode === 'system') {
            return `System mode (${actualMode === 'dark' ? 'dark' : 'light'})`;
        }
        return themeMode === 'dark' ? 'Dark mode' : 'Light mode';
    };

    return (
        <>
            <Tooltip title={getTooltip()}>
                <IconButton
                    onClick={handleClick}
                    color="inherit"
                    aria-label="theme switcher"
                >
                    {getIcon()}
                </IconButton>
            </Tooltip>

            <Menu
                anchorEl={anchorEl}
                open={open}
                onClose={handleClose}
                transformOrigin={{horizontal: 'right', vertical: 'top'}}
                anchorOrigin={{horizontal: 'right', vertical: 'bottom'}}
            >
                <MenuItem onClick={() => handleSelectMode('light')}>
                    <ListItemIcon>
                        {themeMode === 'light' ? <CheckIcon fontSize="small"/> : <Brightness7Icon fontSize="small"/>}
                    </ListItemIcon>
                    <ListItemText>Light</ListItemText>
                </MenuItem>

                <MenuItem onClick={() => handleSelectMode('dark')}>
                    <ListItemIcon>
                        {themeMode === 'dark' ? <CheckIcon fontSize="small"/> : <Brightness4Icon fontSize="small"/>}
                    </ListItemIcon>
                    <ListItemText>Dark</ListItemText>
                </MenuItem>

                <MenuItem onClick={() => handleSelectMode('system')}>
                    <ListItemIcon>
                        {themeMode === 'system' ? <CheckIcon fontSize="small"/> :
                            <BrightnessAutoIcon fontSize="small"/>}
                    </ListItemIcon>
                    <ListItemText>System</ListItemText>
                </MenuItem>
            </Menu>
        </>
    );
}
