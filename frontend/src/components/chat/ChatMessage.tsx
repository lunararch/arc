import React, {useEffect, useRef, useState} from 'react';
import {Avatar, Box, Chip, Paper, Stack, Typography} from '@mui/material';
import type {ChatMessage as ChatMessageType} from '../../types/chat';
import {useAuth} from '../../context/AuthContext';
import {useUserProfile} from '../../hooks/useChat.ts';
import {UserProfilePopup} from '../common/UserProfilePopup';

interface ChatMessageProps {
  message: ChatMessageType;
  isOwn?: boolean;
  compact?: boolean;
  showMeta?: boolean;
}

export function ChatMessage({ message, isOwn, showMeta }: ChatMessageProps) {
    const [popupAnchor, setPopupAnchor] = useState<HTMLElement | null>(null);
  
  const formatTime = (dateString: string) => {
    const date = new Date(dateString);
    return date.toLocaleTimeString('nl-BE', {
      hour: '2-digit',
      minute: '2-digit',
      hour12: false,
    });
  };
  const { data: profile } = useUserProfile(message.senderId);

  const avatar = profile?.avatarUrl;

    const handleAvatarClick = (event: React.MouseEvent<HTMLElement>) => {
        if (!isOwn) {
            event.stopPropagation();
            setPopupAnchor(event.currentTarget);
        }
    };

    const handleClosePopup = () => {
        setPopupAnchor(null);
    };

    const handleViewProfile = (profileId: string) => {
        window.dispatchEvent(new CustomEvent('viewProfile', {detail: profileId}));
    };

  return (
      <>
      <Box
          sx={{
              display: 'flex',
              gap: 1,
              mb: showMeta ? 2 : 0.5,
              flexDirection: isOwn ? 'row-reverse' : 'row',
              alignItems: 'flex-end',
          }}
      >
          <Box sx={{width: 32, height: 32, flexShrink: 0}}>
        {showMeta && !isOwn ? (
          avatar ? (
              <Avatar
                  src={avatar}
                  sx={{
                      width: 32,
                      height: 32,
                      cursor: 'pointer',
                      '&:hover': {opacity: 0.8}
                  }}
                  onClick={handleAvatarClick}
              />
          ) : (
              <Avatar
                  sx={{
                      width: 32,
                      height: 32,
                      bgcolor: 'primary.main',
                      cursor: 'pointer',
                      '&:hover': {opacity: 0.8}
                  }}
                  onClick={handleAvatarClick}
              >
                  {(profile?.displayName || message.senderUsername || '?').charAt(0).toUpperCase()}
              </Avatar>
          )
        ) : null}
          </Box>

          <Box sx={{maxWidth: '70%', display: 'flex', flexDirection: 'column', gap: 0.5}}>
              {showMeta && (
                  <Stack direction="row" spacing={1} sx={{px: 1, alignItems: 'center'}}>
                      <Typography variant="caption" fontWeight={600}>
                          {message.senderUsername}
                      </Typography>
                      <Typography variant="caption" color="text.disabled">
                          {formatTime(message.sentAt)}
                      </Typography>
                      {message.edited && (
                          <Typography variant="caption" color="text.disabled" fontStyle="italic">
                              (edited)
                          </Typography>
                      )}
                  </Stack>
              )}
              <Paper
                  sx={{
                      px: 2,
                      py: 1,
                      bgcolor: isOwn ? 'primary.main' : 'background.paper',
                      color: isOwn ? 'primary.contrastText' : 'text.primary',
                      borderRadius: 2,
                  }}
              >
                  <Typography variant="body2">{message.content}</Typography>
              </Paper>
          </Box>
      </Box>
          {!isOwn && message.senderId && (
              <UserProfilePopup
                  profileId={message.senderId}
                  anchorEl={popupAnchor}
                  onClose={handleClosePopup}
                  onViewProfile={handleViewProfile}
              />
          )}
      </>
  );
}

interface ChatMessageListProps {
  messages: ChatMessageType[];
  isLoading?: boolean;
  onLoadMore?: () => void;
  hasMore?: boolean;
}

export function ChatMessageList({ messages, isLoading, onLoadMore, hasMore, compact }: ChatMessageListProps & { compact?: boolean }) {
  const { user } = useAuth();
  const messagesEndRef = useRef<HTMLDivElement>(null);
  const containerRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const handleScroll = () => {
    if (!containerRef.current || !onLoadMore || !hasMore) return;
    
    if (containerRef.current.scrollTop === 0) {
      onLoadMore();
    }
  };

  if (isLoading && messages.length === 0) {
    return (
        <Box sx={{display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100%', py: 4}}>
            <Typography color="text.secondary">Loading messages...</Typography>
        </Box>
    );
  }

  if (messages.length === 0) {
    return (
        <Box sx={{display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100%', py: 4}}>
            <Typography color="text.secondary">
          No messages yet. Start the conversation!
            </Typography>
        </Box>
    );
  }

  return (
      <Box
      ref={containerRef}
      onScroll={handleScroll}
      sx={{
          flexGrow: 1,
          overflowY: 'auto',
          p: 2,
          display: 'flex',
          flexDirection: 'column',
      }}
    >
          {hasMore && onLoadMore && (
              <Box sx={{display: 'flex', justifyContent: 'center', mb: 2}}>
                  <Chip
                      label={isLoading ? 'Loading...' : 'Load more messages'}
                      onClick={onLoadMore}
                      disabled={isLoading}
                      clickable
                  />
              </Box>
      )}
      {(() => {
        const TIME_GAP_MS = 10 * 60 * 1000;
        if (messages.length === 0) return null;

        const firstTs = new Date(messages[0].sentAt).getTime();
        const lastTs = new Date(messages[messages.length - 1].sentAt).getTime();
        const ascending = firstTs <= lastTs;

        return messages.map((message, idx) => {
          let isLastOfGroup: boolean;
          if (ascending) {
            const next = messages[idx + 1];
            isLastOfGroup = !next || next.senderId !== message.senderId || (new Date(next.sentAt).getTime() - new Date(message.sentAt).getTime()) > TIME_GAP_MS;
          } else {
            const prev = messages[idx - 1];
            isLastOfGroup = !prev || prev.senderId !== message.senderId || (new Date(message.sentAt).getTime() - new Date(prev.sentAt).getTime()) > TIME_GAP_MS;
          }

          return (
            <ChatMessage
              key={message.id}
              message={message}
              isOwn={message.senderId === user?.id}
              compact={compact}
              showMeta={isLastOfGroup}
            />
          );
        });
      })()}
      <div ref={messagesEndRef} />
      </Box>
  );
}
