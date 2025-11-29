import ReactDOM from 'react-dom/client';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import App from './App';
import { AuthProvider } from './context/AuthContext';
import { OverlayProvider } from './context/OverlayContext';
import { ActiveGameProvider } from './context/ActiveGameContext';
import './index.css';

const queryClient = new QueryClient();

ReactDOM.createRoot(document.getElementById('root')!).render(
    <QueryClientProvider client={queryClient}>
        <AuthProvider>
            <OverlayProvider>
                <ActiveGameProvider>
                    <App />
                </ActiveGameProvider>
            </OverlayProvider>
        </AuthProvider>
    </QueryClientProvider>
);