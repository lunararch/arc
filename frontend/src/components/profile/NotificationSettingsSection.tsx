import { Box, Divider, FormControlLabel, Stack, Switch, Typography, CircularProgress } from '@mui/material';
import {
  Notifications,
  NotificationsOff,
  SportsEsports,
  EmojiEvents,
  People,
  Chat,
  PlayArrow,
  Flag,
  PersonAdd,
  Handshake,
} from '@mui/icons-material';
import { useNotifications } from '../../context/NotificationContext';
import type { NotificationSettingsLocal } from '../../types/notification';
import React from "react";

interface SettingRowProps {
  icon: React.ReactNode;
  label: string;
  checked: boolean;
  onChange: (checked: boolean) => void;
  disabled?: boolean;
}

function SettingRow({ icon, label, checked, onChange, disabled }: SettingRowProps) {
  return (
    <Box
      sx={{
        opacity: disabled ? 0.5 : 1,
        p: 1.5,
        borderRadius: 2,
        bgcolor: checked && !disabled ? 'rgba(192, 132, 252, 0.08)' : 'transparent',
        border: '1px solid',
        borderColor: checked && !disabled ? 'rgba(192, 132, 252, 0.3)' : 'rgba(255, 255, 255, 0.1)',
        transition: 'all 0.2s ease',
        '&:hover': {
          bgcolor: disabled ? 'transparent' : checked ? 'rgba(192, 132, 252, 0.12)' : 'rgba(255, 255, 255, 0.05)',
        },
      }}
    >
      <FormControlLabel
        sx={{ m: 0, width: '100%' }}
        control={
          <Switch
            checked={checked}
            onChange={(e) => onChange(e.target.checked)}
            disabled={disabled}
            sx={{
              '& .MuiSwitch-switchBase.Mui-checked': {
                color: '#C084FC',
              },
              '& .MuiSwitch-switchBase.Mui-checked + .MuiSwitch-track': {
                backgroundColor: '#C084FC',
              },
            }}
          />
        }
        label={
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5, flex: 1 }}>
            <Box
              sx={{
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                width: 32,
                height: 32,
                borderRadius: 1.5,
                bgcolor: checked && !disabled ? 'rgba(192, 132, 252, 0.2)' : 'rgba(255, 255, 255, 0.05)',
                color: checked && !disabled ? '#C084FC' : 'text.secondary',
                transition: 'all 0.2s ease',
              }}
            >
              {icon}
            </Box>
            <Typography variant="body2" sx={{ fontWeight: checked && !disabled ? 500 : 400 }}>
              {label}
            </Typography>
          </Box>
        }
      />
    </Box>
  );
}

export function NotificationSettingsSection() {
  const { settings, settingsLoading, updateSettings } = useNotifications();

  const handleChange = <K extends keyof NotificationSettingsLocal>(
    key: K,
    value: NotificationSettingsLocal[K]
  ) => {
    updateSettings({ [key]: value });
  };

  if (settingsLoading) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', p: 2 }}>
        <CircularProgress size={24} />
      </Box>
    );
  }

  return (
    <Box
      sx={{
        p: 2,
        borderRadius: 2,
        bgcolor: 'rgba(255, 255, 255, 0.02)',
        border: '1px solid',
        borderColor: 'rgba(255, 255, 255, 0.05)',
      }}
    >
      <Stack spacing={2}>
        <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 2 }}>
          <Box sx={{ flex: '1 1 calc(33.333% - 16px)', minWidth: '200px', maxWidth: 'calc(33.333% - 16px)' }}>
            <SettingRow
              icon={settings.enabled ? <Notifications fontSize="small" /> : <NotificationsOff fontSize="small" />}
              label={settings.enabled ? 'Notifications Enabled' : 'Notifications Disabled'}
              checked={settings.enabled}
              onChange={(checked) => handleChange('enabled', checked)}
            />
          </Box>
        </Box>

        <Divider sx={{ my: 1, borderColor: 'rgba(192, 132, 252, 0.2)' }} />

        <Typography
          variant="subtitle2"
          sx={{
            pl: 1,
            fontWeight: 600,
            color: 'primary.light',
            display: 'flex',
            alignItems: 'center',
            gap: 1,
          }}
        >
          📋 Categories
        </Typography>

        <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 2 }}>
          <Box sx={{ flex: '1 1 calc(33.333% - 16px)', minWidth: '200px', maxWidth: 'calc(33.333% - 16px)' }}>
            <SettingRow
              icon={<SportsEsports fontSize="small" />}
              label="Game Events"
              checked={settings.gameNotifications}
              onChange={(checked) => handleChange('gameNotifications', checked)}
              disabled={!settings.enabled}
            />
          </Box>

          <Box sx={{ flex: '1 1 calc(33.333% - 16px)', minWidth: '200px', maxWidth: 'calc(33.333% - 16px)' }}>
            <SettingRow
              icon={<EmojiEvents fontSize="small" />}
              label="Achievements"
              checked={settings.achievementNotifications}
              onChange={(checked) => handleChange('achievementNotifications', checked)}
              disabled={!settings.enabled}
            />
          </Box>

          <Box sx={{ flex: '1 1 calc(33.333% - 16px)', minWidth: '200px', maxWidth: 'calc(33.333% - 16px)' }}>
            <SettingRow
              icon={<People fontSize="small" />}
              label="Friend Activity"
              checked={settings.socialNotifications}
              onChange={(checked) => handleChange('socialNotifications', checked)}
              disabled={!settings.enabled}
            />
          </Box>

          <Box sx={{ flex: '1 1 calc(33.333% - 16px)', minWidth: '200px', maxWidth: 'calc(33.333% - 16px)' }}>
            <SettingRow
              icon={<Chat fontSize="small" />}
              label="Chat Messages"
              checked={settings.chatNotifications}
              onChange={(checked) => handleChange('chatNotifications', checked)}
              disabled={!settings.enabled}
            />
          </Box>
        </Box>

        <Divider sx={{ my: 1, borderColor: 'rgba(192, 132, 252, 0.2)' }} />

        <Typography
          variant="subtitle2"
          sx={{
            pl: 1,
            fontWeight: 600,
            color: 'primary.light',
            display: 'flex',
            alignItems: 'center',
            gap: 1,
          }}
        >
          🎮 Game Notifications
        </Typography>

        <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 2 }}>
          <Box sx={{ flex: '1 1 calc(33.333% - 16px)', minWidth: '200px', maxWidth: 'calc(33.333% - 16px)' }}>
            <SettingRow
              icon={<PlayArrow fontSize="small" />}
              label="Game Started"
              checked={settings.gameStarted}
              onChange={(checked) => handleChange('gameStarted', checked)}
              disabled={!settings.enabled || !settings.gameNotifications}
            />
          </Box>

          <Box sx={{ flex: '1 1 calc(33.333% - 16px)', minWidth: '200px', maxWidth: 'calc(33.333% - 16px)' }}>
            <SettingRow
              icon={<Flag fontSize="small" />}
              label="Game Ended"
              checked={settings.gameEnded}
              onChange={(checked) => handleChange('gameEnded', checked)}
              disabled={!settings.enabled || !settings.gameNotifications}
            />
          </Box>
        </Box>

        <Typography
          variant="subtitle2"
          sx={{
            pl: 1,
            fontWeight: 600,
            color: 'primary.light',
            display: 'flex',
            alignItems: 'center',
            gap: 1,
          }}
        >
          👥 Friend Notifications
        </Typography>

        <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 2 }}>
          <Box sx={{ flex: '1 1 calc(33.333% - 16px)', minWidth: '200px', maxWidth: 'calc(33.333% - 16px)' }}>
            <SettingRow
              icon={<PersonAdd fontSize="small" />}
              label="Friend Requests"
              checked={settings.friendRequests}
              onChange={(checked) => handleChange('friendRequests', checked)}
              disabled={!settings.enabled || !settings.socialNotifications}
            />
          </Box>

          <Box sx={{ flex: '1 1 calc(33.333% - 16px)', minWidth: '200px', maxWidth: 'calc(33.333% - 16px)' }}>
            <SettingRow
              icon={<Handshake fontSize="small" />}
              label="Request Accepted"
              checked={settings.friendAccepted}
              onChange={(checked) => handleChange('friendAccepted', checked)}
              disabled={!settings.enabled || !settings.socialNotifications}
            />
          </Box>
        </Box>
      </Stack>
    </Box>
  );
}
