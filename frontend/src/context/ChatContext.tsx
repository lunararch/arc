import { createContext, useContext, useState, useCallback, useEffect, type ReactNode } from 'react';
import type { ChatRoom, ChatMessage } from '../types/chat';
import { chatApi } from '../services/chatApi';
import { useActiveGame } from './ActiveGameContext';

interface ChatContextType {
  activeChatRoom: ChatRoom | null;
  setActiveChatRoom: (room: ChatRoom | null) => void;
  
  messages: ChatMessage[];
  isLoadingMessages: boolean;
  
  gameChatRoom: ChatRoom | null;
  isLoadingGameChat: boolean;
  
  sendMessage: (content: string) => Promise<void>;
  loadMessages: (roomId: string) => Promise<void>;
  loadMoreMessages: () => Promise<void>;
  
  lastMessageTime: string | null;
  
  unreadCounts: Record<string, number>;
  markAsRead: (roomId: string) => void;
}

const ChatContext = createContext<ChatContextType | undefined>(undefined);

interface ChatProviderProps {
  children: ReactNode;
}

export function ChatProvider({ children }: ChatProviderProps) {
  const { activeGame } = useActiveGame();
  
  const [activeChatRoom, setActiveChatRoom] = useState<ChatRoom | null>(null);
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [isLoadingMessages, setIsLoadingMessages] = useState(false);
  const [gameChatRoom, setGameChatRoom] = useState<ChatRoom | null>(null);
  const [isLoadingGameChat, setIsLoadingGameChat] = useState(false);
  const [lastMessageTime, setLastMessageTime] = useState<string | null>(null);
  const [unreadCounts, setUnreadCounts] = useState<Record<string, number>>({});
  const [offset, setOffset] = useState(0);

  useEffect(() => {
    if (activeGame?.lobbyId) {
      const humanParticipants = (activeGame.participantIds || []).filter(
        (id) => !id.toUpperCase().startsWith('AI') && 
                !id.toUpperCase().includes('-AI-') && 
                !id.toUpperCase().endsWith('-AI')
      );
      
      if (humanParticipants.length <= 1) {
        setGameChatRoom(null);
        setIsLoadingGameChat(false);
        return;
      }
      
      setIsLoadingGameChat(true);
      chatApi.getChatRoomByGameSession(activeGame.lobbyId)
        .then((room) => {
          setGameChatRoom(room);
          if (!activeChatRoom) {
            setActiveChatRoom(room);
          }
        })
        .catch((error) => {
          console.log('Game chat room not found, may need to create:', error);
          if (activeGame.participantIds && activeGame.participantIds.length > 0) {
            chatApi.createGameChatRoom({
              gameSessionId: activeGame.lobbyId,
              gameName: activeGame.gameName,
              playerIds: activeGame.participantIds,
            })
              .then((room) => {
                // Room can be null/undefined for singleplayer games (204 No Content)
                if (room) {
                  setGameChatRoom(room);
                  if (!activeChatRoom) {
                    setActiveChatRoom(room);
                  }
                } else {
                  setGameChatRoom(null);
                }
              })
              .catch((createError) => {
                console.error('Failed to create game chat room:', createError);
              });
          }
        })
        .finally(() => setIsLoadingGameChat(false));
    } else {
      setGameChatRoom(null);
    }
  }, [activeGame?.lobbyId, activeGame?.gameName, activeGame?.participantIds, activeChatRoom]);

  const loadMessages = useCallback(async (roomId: string) => {
    setIsLoadingMessages(true);
    setOffset(0);
    try {
      const loadedMessages = await chatApi.getMessages(roomId, 50, 0);
      setMessages(loadedMessages);
      if (loadedMessages.length > 0) {
        setLastMessageTime(loadedMessages[loadedMessages.length - 1].sentAt);
      }
    } catch (error) {
      console.error('Failed to load messages:', error);
      setMessages([]);
    } finally {
      setIsLoadingMessages(false);
    }
  }, []);

  const loadMoreMessages = useCallback(async () => {
    if (!activeChatRoom) return;
    
    const newOffset = offset + 50;
    try {
      const moreMessages = await chatApi.getMessages(activeChatRoom.id, 50, newOffset);
      setMessages((prev) => [...moreMessages, ...prev]);
      setOffset(newOffset);
    } catch (error) {
      console.error('Failed to load more messages:', error);
    }
  }, [activeChatRoom, offset]);

  useEffect(() => {
    if (!activeChatRoom || !lastMessageTime) return;

    const pollInterval = setInterval(async () => {
      try {
        const newMessages = await chatApi.getMessagesSince(activeChatRoom.id, lastMessageTime);
        if (newMessages.length > 0) {
          setMessages((prev) => {
            const existingIds = new Set(prev.map((m) => m.id));
            const uniqueNewMessages = newMessages.filter((m) => !existingIds.has(m.id));
            return [...prev, ...uniqueNewMessages];
          });
          setLastMessageTime(newMessages[newMessages.length - 1].sentAt);
        }
      } catch (error) {
        console.error('Failed to poll for new messages:', error);
      }
    }, 2000);

    return () => clearInterval(pollInterval);
  }, [activeChatRoom, lastMessageTime]);

  useEffect(() => {
    if (activeChatRoom) {
      loadMessages(activeChatRoom.id);
      markAsRead(activeChatRoom.id);
    } else {
      setMessages([]);
      setLastMessageTime(null);
    }
  }, [activeChatRoom, loadMessages]);

  const sendMessage = useCallback(async (content: string) => {
    if (!activeChatRoom || !content.trim()) return;

    try {
      const newMessage = await chatApi.sendMessage(activeChatRoom.id, { content: content.trim() });
      setMessages((prev) => [...prev, newMessage]);
      setLastMessageTime(newMessage.sentAt);
    } catch (error) {
      console.error('Failed to send message:', error);
      throw error;
    }
  }, [activeChatRoom]);

  const markAsRead = useCallback((roomId: string) => {
    setUnreadCounts((prev) => ({
      ...prev,
      [roomId]: 0,
    }));
  }, []);

  return (
    <ChatContext.Provider
      value={{
        activeChatRoom,
        setActiveChatRoom,
        messages,
        isLoadingMessages,
        gameChatRoom,
        isLoadingGameChat,
        sendMessage,
        loadMessages,
        loadMoreMessages,
        lastMessageTime,
        unreadCounts,
        markAsRead,
      }}
    >
      {children}
    </ChatContext.Provider>
  );
}

export function useChat(): ChatContextType {
  const context = useContext(ChatContext);
  if (!context) {
    throw new Error('useChat must be used within ChatProvider');
  }
  return context;
}
