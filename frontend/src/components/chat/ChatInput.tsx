import React, {type FormEvent, useState} from 'react';
import {Box, IconButton, TextField} from '@mui/material';
import {Send} from '@mui/icons-material';

interface ChatInputProps {
  onSendMessage: (content: string) => Promise<void>;
  disabled?: boolean;
  placeholder?: string;
}

export function ChatInput({ onSendMessage, disabled, placeholder = 'Type a message...' }: ChatInputProps) {
  const [message, setMessage] = useState('');
  const [isSending, setIsSending] = useState(false);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!message.trim() || disabled || isSending) return;

    setIsSending(true);
    try {
      await onSendMessage(message.trim());
      setMessage('');
    } catch (error) {
      console.error('Failed to send message:', error);
    } finally {
      setIsSending(false);
    }
  };

    const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSubmit(e as unknown as FormEvent);
    }
  };

  return (
      <Box
          component="form"
          onSubmit={handleSubmit}
          sx={{p: 2, borderTop: 1, borderColor: 'divider', display: 'flex', gap: 1}}
      >
          <TextField
              fullWidth
              multiline
              maxRows={4}
        value={message}
        onChange={(e) => setMessage(e.target.value)}
        onKeyDown={handleKeyDown}
        placeholder={placeholder}
        disabled={disabled || isSending}
              size="small"
      />
          <IconButton
        type="submit"
        color="primary"
        disabled={!message.trim() || disabled || isSending}
        sx={{alignSelf: 'flex-end'}}
      >
              <Send/>
          </IconButton>
      </Box>
  );
}
