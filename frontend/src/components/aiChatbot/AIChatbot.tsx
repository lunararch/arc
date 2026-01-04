import React, {useEffect, useRef, useState} from 'react';
import {
    Avatar,
    Box,
    CircularProgress,
    Collapse,
    Divider,
    Fab,
    FormControl,
    IconButton,
    InputLabel,
    List,
    ListItem,
    ListItemText,
    MenuItem,
    Paper,
    Select,
    type SelectChangeEvent,
    Slide,
    TextField,
    Tooltip,
    Typography,
} from '@mui/material';
import {
    Chat as ChatIcon,
    Close as CloseIcon,
    ExpandLess as ExpandLessIcon,
    ExpandMore as ExpandMoreIcon,
    Person as PersonIcon,
    Send as SendIcon,
    SmartToy as BotIcon,
} from '@mui/icons-material';
import {aiChatbotApi} from '../../services/aiChatbotApi';
import {api, type GameCatalogEntry} from '../../services/api';
import type {ChatbotMessage, ChatbotSource} from '../../types/aiChatbot';
import {useAuth} from '../../context/AuthContext';

interface AIChatbotProps {
    teamNumber?: number;
}

export function AIChatbot({ teamNumber = 19 }: AIChatbotProps) {
    const { user } = useAuth();
    const [isOpen, setIsOpen] = useState(false);
    const [messages, setMessages] = useState<ChatbotMessage[]>([]);
    const [inputValue, setInputValue] = useState('');
    const [isLoading, setIsLoading] = useState(false);
    const [expandedSources, setExpandedSources] = useState<Set<string>>(new Set());
    const [selectedGame, setSelectedGame] = useState<string>('general');
    const [games, setGames] = useState<GameCatalogEntry[]>([]);
    const [loadingGames, setLoadingGames] = useState(false);
    const messagesEndRef = useRef<HTMLDivElement>(null);
    const inputRef = useRef<HTMLInputElement>(null);

    useEffect(() => {
        messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
    }, [messages]);

    useEffect(() => {
        if (isOpen) {
            setTimeout(() => inputRef.current?.focus(), 100);
            if (games.length === 0 && !loadingGames) {
                const loadGamesData = async () => {
                    setLoadingGames(true);
                    try {
                        const allGames = await api.getActiveGames();
                        setGames(allGames);
                    } catch (err) {
                        console.error('Failed to load games:', err);
                    } finally {
                        setLoadingGames(false);
                    }
                };
                loadGamesData();
            }
        }
    }, [isOpen, games.length, loadingGames]);

    const toggleSourceExpanded = (messageId: string) => {
        setExpandedSources(prev => {
            const newSet = new Set(prev);
            if (newSet.has(messageId)) {
                newSet.delete(messageId);
            } else {
                newSet.add(messageId);
            }
            return newSet;
        });
    };

    const handleSendMessage = async () => {
        const question = inputValue.trim();
        if (!question || isLoading || !user?.id) return;

        const userMessage: ChatbotMessage = {
            id: `user-${Date.now()}`,
            content: question,
            isUser: true,
            timestamp: new Date(),
        };

        setMessages(prev => [...prev, userMessage]);
        setInputValue('');
        setIsLoading(true);

        const loadingMessageId = `bot-${Date.now()}`;
        setMessages(prev => [
            ...prev,
            {
                id: loadingMessageId,
                content: '',
                isUser: false,
                timestamp: new Date(),
                isLoading: true,
            },
        ]);

        try {
            const response = await aiChatbotApi.chat(question, user.id, selectedGame, teamNumber);
            
            setMessages(prev =>
                prev.map(msg =>
                    msg.id === loadingMessageId
                        ? {
                              ...msg,
                              content: response,
                              isLoading: false,
                          }
                        : msg
                )
            );
        } catch (error) {
            console.error('Chatbot error:', error);
            setMessages(prev =>
                prev.map(msg =>
                    msg.id === loadingMessageId
                        ? {
                              ...msg,
                              content: 'Sorry, I encountered an error. Please try again later.',
                              isLoading: false,
                          }
                        : msg
                )
            );
        } finally {
            setIsLoading(false);
        }
    };

    const handleKeyPress = (e: React.KeyboardEvent) => {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            handleSendMessage();
        }
    };

    const renderSources = (sources: ChatbotSource[], messageId: string) => {
        if (!sources || sources.length === 0) return null;

        const isExpanded = expandedSources.has(messageId);

        return (
            <Box sx={{ mt: 1 }}>
                <Box
                    sx={{
                        display: 'flex',
                        alignItems: 'center',
                        cursor: 'pointer',
                        '&:hover': { opacity: 0.8 },
                    }}
                    onClick={() => toggleSourceExpanded(messageId)}
                >
                    <Typography variant="caption" color="text.secondary">
                        {sources.length} source{sources.length > 1 ? 's' : ''}
                    </Typography>
                    {isExpanded ? (
                        <ExpandLessIcon fontSize="small" sx={{ ml: 0.5, color: 'text.secondary' }} />
                    ) : (
                        <ExpandMoreIcon fontSize="small" sx={{ ml: 0.5, color: 'text.secondary' }} />
                    )}
                </Box>
                <Collapse in={isExpanded}>
                    <List dense sx={{ py: 0 }}>
                        {sources.map((source, index) => (
                            <ListItem key={source.id || index} sx={{ px: 0, py: 0.5 }}>
                                <ListItemText
                                    primary={
                                        <Typography variant="caption" fontWeight={600}>
                                            {source.source}
                                        </Typography>
                                    }
                                    secondary={
                                        <Typography
                                            variant="caption"
                                            color="text.secondary"
                                            sx={{
                                                display: '-webkit-box',
                                                WebkitLineClamp: 2,
                                                WebkitBoxOrient: 'vertical',
                                                overflow: 'hidden',
                                            }}
                                        >
                                            {source.content}
                                        </Typography>
                                    }
                                />
                            </ListItem>
                        ))}
                    </List>
                </Collapse>
            </Box>
        );
    };

    const renderMessage = (message: ChatbotMessage) => {
        return (
            <Box
                key={message.id}
                sx={{
                    display: 'flex',
                    gap: 1.5,
                    mb: 2,
                    flexDirection: message.isUser ? 'row-reverse' : 'row',
                    alignItems: 'flex-start',
                }}
            >
                <Avatar
                    sx={{
                        width: 36,
                        height: 36,
                        background: message.isUser 
                            ? 'linear-gradient(135deg, #C084FC 0%, #FF87C0 100%)'
                            : 'linear-gradient(135deg, #7C3AED 0%, #A855F7 100%)',
                        boxShadow: message.isUser 
                            ? '0 4px 15px rgba(192, 132, 252, 0.3)'
                            : '0 4px 15px rgba(124, 58, 237, 0.3)',
                    }}
                >
                    {message.isUser ? (
                        <PersonIcon fontSize="small" />
                    ) : (
                        <BotIcon fontSize="small" />
                    )}
                </Avatar>
                <Paper
                    sx={{
                        px: 2,
                        py: 1.5,
                        maxWidth: '80%',
                        background: message.isUser 
                            ? 'linear-gradient(135deg, rgba(192, 132, 252, 0.25) 0%, rgba(255, 135, 192, 0.2) 100%)'
                            : 'linear-gradient(135deg, rgba(124, 58, 237, 0.15) 0%, rgba(168, 85, 247, 0.1) 100%)',
                        backdropFilter: 'blur(10px)',
                        border: message.isUser 
                            ? '1px solid rgba(192, 132, 252, 0.3)'
                            : '1px solid rgba(124, 58, 237, 0.2)',
                        color: 'text.primary',
                        borderRadius: 3,
                        borderTopLeftRadius: message.isUser ? 12 : 4,
                        borderTopRightRadius: message.isUser ? 4 : 12,
                    }}
                >
                    {message.isLoading ? (
                        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                            <CircularProgress size={16} sx={{ color: '#C084FC' }} />
                            <Typography variant="body2" sx={{ color: 'rgba(255,255,255,0.7)' }}>Thinking...</Typography>
                        </Box>
                    ) : (
                        <>
                            <Typography variant="body2" sx={{ whiteSpace: 'pre-wrap' }}>
                                {message.content}
                            </Typography>
                            {message.sources && renderSources(message.sources, message.id)}
                        </>
                    )}
                </Paper>
            </Box>
        );
    };

    return (
        <>
            <Slide direction="up" in={isOpen} mountOnEnter unmountOnExit>
                <Paper
                    elevation={8}
                    sx={{
                        position: 'fixed',
                        bottom: 90,
                        right: 24,
                        width: 400,
                        height: 550,
                        display: 'flex',
                        flexDirection: 'column',
                        borderRadius: 4,
                        overflow: 'hidden',
                        zIndex: 1300,
                        background: 'linear-gradient(135deg, rgba(26, 18, 37, 0.98) 0%, rgba(30, 22, 42, 0.98) 100%)',
                        backdropFilter: 'blur(20px)',
                        border: '1px solid rgba(192, 132, 252, 0.25)',
                        boxShadow: '0 20px 60px rgba(0, 0, 0, 0.4), 0 0 80px rgba(192, 132, 252, 0.15)',
                    }}
                >
                    <Box
                        sx={{
                            background: 'linear-gradient(135deg, rgba(124, 58, 237, 0.3) 0%, rgba(192, 132, 252, 0.2) 100%)',
                            borderBottom: '1px solid rgba(192, 132, 252, 0.2)',
                            color: 'white',
                            p: 2,
                        }}
                    >
                        <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                            <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5 }}>
                                <Avatar
                                    sx={{
                                        width: 44,
                                        height: 44,
                                        background: 'linear-gradient(135deg, #C084FC 0%, #FF87C0 100%)',
                                        boxShadow: '0 4px 15px rgba(192, 132, 252, 0.4)',
                                    }}
                                >
                                    <BotIcon />
                                </Avatar>
                                <Box>
                                    <Typography variant="h6" fontWeight={700} sx={{
                                        background: 'linear-gradient(135deg, #ffffff 0%, #E0E0E0 100%)',
                                        backgroundClip: 'text',
                                        WebkitBackgroundClip: 'text',
                                        WebkitTextFillColor: 'transparent',
                                    }}>
                                        hey!
                                    </Typography>
                                    <Typography variant="caption" sx={{ opacity: 0.8, color: 'rgba(255,255,255,0.9)' }}>
                                        We're here to help
                                    </Typography>
                                </Box>
                            </Box>
                            <IconButton
                                onClick={() => setIsOpen(false)}
                                sx={{ 
                                    color: 'white',
                                    '&:hover': {
                                        background: 'rgba(255,255,255,0.1)',
                                    },
                                }}
                                size="small"
                            >
                                <CloseIcon />
                            </IconButton>
                        </Box>
                    </Box>

                    <Box
                        sx={{
                            flexGrow: 1,
                            overflowY: 'auto',
                            p: 2,
                            background: 'transparent',
                        }}
                    >
                        {messages.length === 0 ? (
                            <Box
                                sx={{
                                    display: 'flex',
                                    flexDirection: 'column',
                                    alignItems: 'center',
                                    justifyContent: 'center',
                                    height: '100%',
                                    textAlign: 'center',
                                    px: 3,
                                }}
                            >
                                <Box sx={{
                                    width: 64,
                                    height: 64,
                                    borderRadius: '50%',
                                    background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.2) 0%, rgba(255, 135, 192, 0.15) 100%)',
                                    display: 'flex',
                                    alignItems: 'center',
                                    justifyContent: 'center',
                                    mb: 2,
                                }}>
                                    <BotIcon sx={{ fontSize: 32, color: '#C084FC' }} />
                                </Box>
                                <Typography variant="h6" gutterBottom sx={{
                                    background: 'linear-gradient(135deg, #C084FC 0%, #FF87C0 100%)',
                                    backgroundClip: 'text',
                                    WebkitBackgroundClip: 'text',
                                    WebkitTextFillColor: 'transparent',
                                    fontWeight: 700,
                                }}>
                                    Hi there! 👋
                                </Typography>
                                <Typography variant="body2" color="text.secondary">
                                    Ask me anything about the platform or our games. I'm here to help!
                                </Typography>
                            </Box>
                        ) : (
                            messages.map(renderMessage)
                        )}
                        <div ref={messagesEndRef} />
                    </Box>

                    <Divider sx={{ borderColor: 'rgba(192, 132, 252, 0.15)' }} />

                    <Box sx={{ 
                        p: 2.5, 
                        background: 'linear-gradient(135deg, rgba(26, 18, 37, 0.95) 0%, rgba(30, 22, 42, 0.95) 100%)',
                    }}>
                        <FormControl fullWidth size="small" sx={{ mb: 2 }}>
                            <InputLabel sx={{ color: 'rgba(255,255,255,0.6)' }}>Game Context</InputLabel>
                            <Select
                                value={selectedGame}
                                label="Game Context"
                                onChange={(e: SelectChangeEvent) => setSelectedGame(e.target.value)}
                                disabled={loadingGames}
                                sx={{
                                    borderRadius: 2,
                                    '& .MuiOutlinedInput-notchedOutline': {
                                        borderColor: 'rgba(192, 132, 252, 0.3)',
                                    },
                                    '&:hover .MuiOutlinedInput-notchedOutline': {
                                        borderColor: 'rgba(192, 132, 252, 0.5)',
                                    },
                                    '&.Mui-focused .MuiOutlinedInput-notchedOutline': {
                                        borderColor: '#C084FC',
                                    },
                                }}
                            >
                                <MenuItem value="general">General Platform Questions</MenuItem>
                                {games.map((game) => (
                                    <MenuItem key={game.gameId} value={game.name.toLowerCase()}>
                                        {game.name}
                                    </MenuItem>
                                ))}
                            </Select>
                        </FormControl>

                        <Box sx={{ display: 'flex', gap: 1.5, alignItems: 'flex-end' }}>
                            <TextField
                                inputRef={inputRef}
                                fullWidth
                                multiline
                                maxRows={3}
                                placeholder="Type your question..."
                                value={inputValue}
                                onChange={(e: React.ChangeEvent<HTMLInputElement>) => setInputValue(e.target.value)}
                                onKeyPress={handleKeyPress}
                                disabled={isLoading}
                                size="small"
                                sx={{
                                    '& .MuiOutlinedInput-root': {
                                        borderRadius: 3,
                                        background: 'rgba(192, 132, 252, 0.05)',
                                        '& fieldset': {
                                            borderColor: 'rgba(192, 132, 252, 0.25)',
                                        },
                                        '&:hover fieldset': {
                                            borderColor: 'rgba(192, 132, 252, 0.4)',
                                        },
                                        '&.Mui-focused fieldset': {
                                            borderColor: '#C084FC',
                                        },
                                    },
                                }}
                            />
                            <Tooltip title="Send message">
                                <span>
                                    <IconButton
                                        color="primary"
                                        onClick={handleSendMessage}
                                        disabled={!inputValue.trim() || isLoading}
                                        sx={{
                                            background: 'linear-gradient(135deg, #C084FC 0%, #A855F7 100%)',
                                            color: 'white',
                                            boxShadow: '0 4px 15px rgba(192, 132, 252, 0.4)',
                                            '&:hover': {
                                                background: 'linear-gradient(135deg, #A855F7 0%, #9333EA 100%)',
                                                boxShadow: '0 6px 20px rgba(192, 132, 252, 0.5)',
                                            },
                                            '&:disabled': {
                                                background: 'rgba(192, 132, 252, 0.2)',
                                                color: 'rgba(255,255,255,0.3)',
                                            },
                                        }}
                                    >
                                        <SendIcon />
                                    </IconButton>
                                </span>
                            </Tooltip>
                        </Box>
                    </Box>
                </Paper>
            </Slide>

            <Tooltip title={isOpen ? 'Close chat' : 'Chat with us'}>
                <Fab
                    color="primary"
                    onClick={() => setIsOpen(!isOpen)}
                    sx={{
                        position: 'fixed',
                        bottom: 24,
                        right: 24,
                        zIndex: 1300,
                        width: 60,
                        height: 60,
                        background: 'linear-gradient(135deg, #C084FC 0%, #A855F7 100%)',
                        boxShadow: '0 6px 25px rgba(192, 132, 252, 0.5)',
                        '&:hover': {
                            background: 'linear-gradient(135deg, #A855F7 0%, #9333EA 100%)',
                            boxShadow: '0 8px 30px rgba(192, 132, 252, 0.6)',
                            transform: 'scale(1.05)',
                        },
                        transition: 'all 0.3s ease',
                    }}
                >
                    {isOpen ? <ExpandMoreIcon /> : <ChatIcon />}
                </Fab>
            </Tooltip>
        </>
    );
}

export default AIChatbot;
