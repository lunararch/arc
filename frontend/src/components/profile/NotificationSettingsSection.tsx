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
  AccessTime,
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
  indent?: boolean;
}

function SettingRow({ icon, label, checked, onChange, disabled, indent }: SettingRowProps) {
  return (
    <FormControlLabel
      sx={{ ml: indent ? 4 : 0, opacity: disabled ? 0.5 : 1 }}
      control={
        <Switch
          checked={checked}
          onChange={(e) => onChange(e.target.checked)}
          disabled={disabled}
          size="small"
        />
      }
      label={
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          {icon}
          <Typography variant="body2">{label}</Typography>
        </Box>
      }
    />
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
    <Stack spacing={1}>
      <SettingRow
        icon={settings.enabled ? <Notifications fontSize="small" /> : <NotificationsOff fontSize="small" />}
        label={settings.enabled ? 'Notifications Enabled' : 'Notifications Disabled'}
        checked={settings.enabled}
        onChange={(checked) => handleChange('enabled', checked)}
      />

      <Divider sx={{ my: 1 }} />

      <Typography variant="caption" color="text.secondary" sx={{ pl: 1 }}>
        Categories
      </Typography>

      <SettingRow
        icon={<SportsEsports fontSize="small" />}
        label="Game Events"
        checked={settings.gameNotifications}
        onChange={(checked) => handleChange('gameNotifications', checked)}
        disabled={!settings.enabled}
      />

      <SettingRow
        icon={<EmojiEvents fontSize="small" />}
        label="Achievements"
        checked={settings.achievementNotifications}
        onChange={(checked) => handleChange('achievementNotifications', checked)}
        disabled={!settings.enabled}
      />

      <SettingRow
        icon={<People fontSize="small" />}
        label="Friend Activity"
        checked={settings.socialNotifications}
        onChange={(checked) => handleChange('socialNotifications', checked)}
        disabled={!settings.enabled}
      />

      <SettingRow
        icon={<Chat fontSize="small" />}
        label="Chat Messages"
        checked={settings.chatNotifications}
        onChange={(checked) => handleChange('chatNotifications', checked)}
        disabled={!settings.enabled}
      />

      <Divider sx={{ my: 1 }} />

      <Typography variant="caption" color="text.secondary" sx={{ pl: 1 }}>
        Game Notifications
      </Typography>

      <SettingRow
        icon={<PlayArrow fontSize="small" />}
        label="Game Started"
        checked={settings.gameStarted}
        onChange={(checked) => handleChange('gameStarted', checked)}
        disabled={!settings.enabled || !settings.gameNotifications}
        indent
      />

      <SettingRow
        icon={<Flag fontSize="small" />}
        label="Game Ended"
        checked={settings.gameEnded}
        onChange={(checked) => handleChange('gameEnded', checked)}
        disabled={!settings.enabled || !settings.gameNotifications}
        indent
      />

      <SettingRow
        icon={<AccessTime fontSize="small" />}
        label="Your Turn"
        checked={settings.yourTurn}
        onChange={(checked) => handleChange('yourTurn', checked)}
        disabled={!settings.enabled || !settings.gameNotifications}
        indent
      />

      <Typography variant="caption" color="text.secondary" sx={{ pl: 1, mt: 1 }}>
        Friend Notifications
      </Typography>

      <SettingRow
        icon={<PersonAdd fontSize="small" />}
        label="Friend Requests"
        checked={settings.friendRequests}
        onChange={(checked) => handleChange('friendRequests', checked)}
        disabled={!settings.enabled || !settings.socialNotifications}
        indent
      />

      <SettingRow
        icon={<Handshake fontSize="small" />}
        label="Request Accepted"
        checked={settings.friendAccepted}
        onChange={(checked) => handleChange('friendAccepted', checked)}
        disabled={!settings.enabled || !settings.socialNotifications}
        indent
      />
    </Stack>
  );
}
