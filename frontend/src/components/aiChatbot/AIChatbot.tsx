import { useState, useRef, useEffect } from 'react';
import {
    Box,
    Paper,
    Typography,
    TextField,
    IconButton,
    Avatar,
    Fab,
    Slide,
    CircularProgress,
    Collapse,
    Divider,
    List,
    ListItem,
    ListItemText,
    Tooltip,
    Select,
    MenuItem,
    FormControl,
    InputLabel,
} from '@mui/material';
import {
    Chat as ChatIcon,
    Close as CloseIcon,
    Send as SendIcon,
    ExpandMore as ExpandMoreIcon,
    ExpandLess as ExpandLessIcon,
    SmartToy as BotIcon,
    Person as PersonIcon,
} from '@mui/icons-material';
import { aiChatbotApi } from '../../services/aiChatbotApi';
import { api, type GameCatalogEntry } from '../../services/api';
import type { ChatbotMessage, ChatbotSource } from '../../types/aiChatbot';
import { useAuth } from '../../context/AuthContext';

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
                loadGames();
            }
        }
    }, [isOpen]);

    const loadGames = async () => {
        setLoadingGames(true);
        try {
            const allGames = await api.getActiveGames();
            setGames(allGames);
        } catch (error) {
            console.error('Failed to load games:', error);
        } finally {
            setLoadingGames(false);
        }
    };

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
                    gap: 1,
                    mb: 2,
                    flexDirection: message.isUser ? 'row-reverse' : 'row',
                    alignItems: 'flex-start',
                }}
            >
                <Avatar
                    sx={{
                        width: 32,
                        height: 32,
                        bgcolor: message.isUser ? 'primary.main' : 'secondary.main',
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
                        bgcolor: message.isUser ? 'primary.main' : 'background.paper',
                        color: message.isUser ? 'primary.contrastText' : 'text.primary',
                        borderRadius: 2,
                        borderTopLeftRadius: message.isUser ? 2 : 0,
                        borderTopRightRadius: message.isUser ? 0 : 2,
                    }}
                >
                    {message.isLoading ? (
                        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                            <CircularProgress size={16} color="inherit" />
                            <Typography variant="body2">Thinking...</Typography>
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
                        width: 380,
                        height: 520,
                        display: 'flex',
                        flexDirection: 'column',
                        borderRadius: 3,
                        overflow: 'hidden',
                        zIndex: 1300,
                    }}
                >
                    <Box
                        sx={{
                            background: (theme: any) =>
                                theme.palette.mode === 'dark'
                                    ? 'linear-gradient(135deg, #7C3AED 0%, #C084FC 100%)'
                                    : 'linear-gradient(135deg, #7C3AED 0%, #9F7AEA 100%)',
                            color: 'white',
                            p: 2,
                        }}
                    >
                        <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                            <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5 }}>
                                <Avatar
                                    sx={{
                                        width: 40,
                                        height: 40,
                                        bgcolor: 'rgba(255,255,255,0.2)',
                                    }}
                                >
                                    <BotIcon />
                                </Avatar>
                                <Box>
                                    <Typography variant="h6" fontWeight={700}>
                                        hey!
                                    </Typography>
                                    <Typography variant="caption" sx={{ opacity: 0.9 }}>
                                        We're here to help
                                    </Typography>
                                </Box>
                            </Box>
                            <IconButton
                                onClick={() => setIsOpen(false)}
                                sx={{ color: 'white' }}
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
                            bgcolor: 'background.default',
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
                                <BotIcon sx={{ fontSize: 48, color: 'text.secondary', mb: 2 }} />
                                <Typography variant="h6" gutterBottom>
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

                    <Divider />

                    <Box sx={{ p: 2, bgcolor: 'background.paper' }}>
                        <FormControl fullWidth size="small" sx={{ mb: 2 }}>
                            <InputLabel>Game Context</InputLabel>
                            <Select
                                value={selectedGame}
                                label="Game Context"
                                onChange={(e: any) => setSelectedGame(e.target.value)}
                                disabled={loadingGames}
                            >
                                <MenuItem value="general">General Platform Questions</MenuItem>
                                {games.map((game) => (
                                    <MenuItem key={game.gameId} value={game.name.toLowerCase()}>
                                        {game.name}
                                    </MenuItem>
                                ))}
                            </Select>
                        </FormControl>

                        <Box sx={{ display: 'flex', gap: 1, alignItems: 'flex-end' }}>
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
                                            bgcolor: 'primary.main',
                                            color: 'white',
                                            '&:hover': {
                                                bgcolor: 'primary.dark',
                                            },
                                            '&:disabled': {
                                                bgcolor: 'action.disabledBackground',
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
                        background: (theme: any) =>
                            theme.palette.mode === 'dark'
                                ? 'linear-gradient(135deg, #7C3AED 0%, #C084FC 100%)'
                                : 'linear-gradient(135deg, #7C3AED 0%, #9F7AEA 100%)',
                        '&:hover': {
                            background: (theme: any) =>
                                theme.palette.mode === 'dark'
                                    ? 'linear-gradient(135deg, #6D28D9 0%, #A855F7 100%)'
                                    : 'linear-gradient(135deg, #6D28D9 0%, #8B5CF6 100%)',
                        },
                    }}
                >
                    {isOpen ? <ExpandMoreIcon /> : <ChatIcon />}
                </Fab>
            </Tooltip>
        </>
    );
}

export default AIChatbot;
