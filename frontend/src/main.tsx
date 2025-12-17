import ReactDOM from 'react-dom/client';
import {QueryClient, QueryClientProvider} from '@tanstack/react-query';
import App from './App';
import {AuthProvider} from './context/AuthContext';
import {OverlayProvider} from './context/OverlayContext';
import {ActiveGameProvider} from './context/ActiveGameContext';
import {ChatProvider} from './context/ChatContext';
import {NotificationProvider} from './context/NotificationContext';
import {ThemeProvider} from './context/ThemeContext';
import './index.css';
import './styles/overlay.css';
import './styles/notifications.css';

const queryClient = new QueryClient({
    defaultOptions: {
        queries: {
            staleTime: 1000,
            refetchOnWindowFocus: false,
        },
    },
});

ReactDOM.createRoot(document.getElementById('root')!).render(
    <ThemeProvider>
        <QueryClientProvider client={queryClient}>
            <AuthProvider>
                <NotificationProvider>
                    <OverlayProvider>
                        <ActiveGameProvider>
                            <ChatProvider>
                                <App/>
                            </ChatProvider>
                        </ActiveGameProvider>
                    </OverlayProvider>
                </NotificationProvider>
            </AuthProvider>
        </QueryClientProvider>
    </ThemeProvider>
);