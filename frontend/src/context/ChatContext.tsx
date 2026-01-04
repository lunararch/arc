import {createContext, type ReactNode, useContext, useEffect, useRef, useState} from 'react';
import type {ChatMessage, ChatRoom} from '../types/chat';
import {chatApi} from '../services/chatApi';
import {useActiveGame} from './ActiveGameContext';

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
  
  const pollIntervalRef = useRef<ReturnType<typeof setInterval> | null>(null);
  const activeChatRoomRef = useRef(activeChatRoom);
  const lastMessageTimeRef = useRef(lastMessageTime);
  const messagesRef = useRef(messages);
  const offsetRef = useRef(offset);
  
  useEffect(() => {
    activeChatRoomRef.current = activeChatRoom;
    lastMessageTimeRef.current = lastMessageTime;
    messagesRef.current = messages;
    offsetRef.current = offset;
  }, [activeChatRoom, lastMessageTime, messages, offset]);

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

  const loadMessages = async (roomId: string) => {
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
  };

  const loadMoreMessages = async () => {
    const currentRoom = activeChatRoomRef.current;
    if (!currentRoom) return;
    
    const currentOffset = offsetRef.current;
    const newOffset = currentOffset + 50;
    try {
      const moreMessages = await chatApi.getMessages(currentRoom.id, 50, newOffset);
      setMessages((prev) => [...moreMessages, ...prev]);
      setOffset(newOffset);
    } catch (error) {
      console.error('Failed to load more messages:', error);
    }
  };

  useEffect(() => {
    if (pollIntervalRef.current) {
      clearInterval(pollIntervalRef.current);
      pollIntervalRef.current = null;
    }

    if (!activeChatRoom) {
      return;
    }

    pollIntervalRef.current = setInterval(async () => {
      const currentRoom = activeChatRoomRef.current;
      const currentTime = lastMessageTimeRef.current;
      
      if (!currentRoom) {
        return;
      }

      try {
        if (currentTime) {
          const newMessages = await chatApi.getMessagesSince(currentRoom.id, currentTime);
          if (newMessages.length > 0) {
            setMessages((prev) => {
              const existingIds = new Set(prev.map((m) => m.id));
              const uniqueNewMessages = newMessages.filter((m) => !existingIds.has(m.id));
              return [...prev, ...uniqueNewMessages];
            });
            setLastMessageTime(newMessages[newMessages.length - 1].sentAt);
          }
        } else {
          const latestMessages = await chatApi.getMessages(currentRoom.id, 10, 0);
          if (latestMessages.length > 0) {
            setMessages(latestMessages);
            setLastMessageTime(latestMessages[latestMessages.length - 1].sentAt);
          }
        }
      } catch (error: unknown) {
          const err = error as { status?: number; message?: string };
          if (err?.status === 404 || err?.message?.includes('not found')) {
              console.log('Chat room was deleted, clearing active chat');
              setActiveChatRoom(null);
              setGameChatRoom(null);
              setMessages([]);
              setLastMessageTime(null);
              if (pollIntervalRef.current) {
                  clearInterval(pollIntervalRef.current);
                  pollIntervalRef.current = null;
              }
          } else {
              console.error('Failed to poll for new messages:', error);
          }
      }
    }, 3000);

    return () => {
      if (pollIntervalRef.current) {
        clearInterval(pollIntervalRef.current);
        pollIntervalRef.current = null;
      }
    };
  }, [activeChatRoom?.id]);

  const markAsRead = (roomId: string) => {
    setUnreadCounts((prev) => ({
      ...prev,
      [roomId]: 0,
    }));
  };

  useEffect(() => {
    if (activeChatRoom) {
      loadMessages(activeChatRoom.id);
      markAsRead(activeChatRoom.id);
    } else {
      setMessages([]);
      setLastMessageTime(null);
    }
  }, [activeChatRoom?.id]);

  const sendMessage = async (content: string) => {
    const currentRoom = activeChatRoomRef.current;
    if (!currentRoom || !content.trim()) return;

    try {
      const newMessage = await chatApi.sendMessage(currentRoom.id, { content: content.trim() });
      setMessages((prev) => [...prev, newMessage]);
      setLastMessageTime(newMessage.sentAt);
    } catch (error) {
      console.error('Failed to send message:', error);
      throw error;
    }
  };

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
