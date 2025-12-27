import {createContext, type ReactNode, useContext, useEffect, useRef, useState} from 'react';

export interface WindowPosition {
  x: number;
  y: number;
}

export interface WindowSize {
  width: number;
  height: number;
}

export interface OverlayWindow {
  id: string;
  title: string;
  isOpen: boolean;
  position: WindowPosition;
  size: WindowSize;
  minWidth: number;
  minHeight: number;
}

export interface OverlayConfig {
  apiBaseUrl: string;
  toggleKey?: string;
  toggleModifier?: 'shift' | 'ctrl' | 'alt';
}

export interface AchievementNotification {
  id: string;
  achievementId: string;
  achievementName: string;
  description?: string;
  points?: number;
}

interface OverlayContextType {
  isOverlayVisible: boolean;
  toggleOverlay: () => void;
  openOverlay: () => void;
  closeOverlay: () => void;
  currentTime: Date;
  windows: Record<string, OverlayWindow>;
  openWindow: (windowId: string) => void;
  closeWindow: (windowId: string) => void;
  toggleWindow: (windowId: string) => void;
  updateWindowPosition: (windowId: string, position: WindowPosition) => void;
  updateWindowSize: (windowId: string, size: WindowSize) => void;
  bringToFront: (windowId: string) => void;
  windowOrder: string[];
  config: OverlayConfig;
  achievementNotifications: AchievementNotification[];
  showAchievementNotification: (notification: Omit<AchievementNotification, 'id'>) => void;
  removeAchievementNotification: (id: string) => void;
  currentGameId: string | null;
  setCurrentGameId: (gameId: string | null) => void;
}

interface OverlayProviderProps {
  children: ReactNode;
  config?: OverlayConfig;
}

const defaultWindows: Record<string, OverlayWindow> = {
  chat: {
    id: 'chat',
    title: 'Chat',
    isOpen: false,
    position: { x: 100, y: 100 },
    size: { width: 400, height: 300 },
    minWidth: 250,
    minHeight: 200,
  },
  friends: {
    id: 'friends',
    title: 'Friends',
    isOpen: false,
    position: { x: 150, y: 150 },
    size: { width: 350, height: 400 },
    minWidth: 250,
    minHeight: 250,
  },
  gameInfo: {
    id: 'gameInfo',
    title: 'Game Info',
    isOpen: false,
    position: { x: 200, y: 100 },
    size: { width: 450, height: 350 },
    minWidth: 300,
    minHeight: 200,
  },
  achievements: {
    id: 'achievements',
    title: 'Achievements',
    isOpen: false,
    position: { x: 250, y: 120 },
    size: { width: 500, height: 400 },
    minWidth: 350,
    minHeight: 300,
  },
};

const defaultConfig: OverlayConfig = {
  apiBaseUrl: '/api',
  toggleKey: 'Tab',
  toggleModifier: 'shift',
};

const OverlayContext = createContext<OverlayContextType | undefined>(undefined);

export function OverlayProvider({ children, config = defaultConfig }: OverlayProviderProps) {
  const [isOverlayVisible, setIsOverlayVisible] = useState(false);
  const [currentTime, setCurrentTime] = useState(new Date());
  const [windows, setWindows] = useState(defaultWindows);
  const [windowOrder, setWindowOrder] = useState(Object.keys(defaultWindows));
  const [achievementNotifications, setAchievementNotifications] = useState<AchievementNotification[]>([]);
  const [currentGameId, setCurrentGameId] = useState<string | null>(null);
  const overlayRef = useRef(false);

  const toggleKey = config.toggleKey ?? 'Tab';
  const toggleModifier = config.toggleModifier ?? 'shift';

  useEffect(() => {
      if (!isOverlayVisible) return;

      setCurrentTime(new Date());
    
    const interval = setInterval(() => {
      setCurrentTime(new Date());
    }, 1000);
    return () => clearInterval(interval);
  }, [isOverlayVisible]);

  useEffect(() => {
    const handleKeyDown = (event: KeyboardEvent) => {
      const modifierPressed =
        (toggleModifier === 'shift' && event.shiftKey) ||
        (toggleModifier === 'ctrl' && event.ctrlKey) ||
        (toggleModifier === 'alt' && event.altKey);

      if (modifierPressed && event.key === toggleKey) {
        event.preventDefault();
        setIsOverlayVisible((prev) => !prev);
      }

      if (event.key === 'Escape' && overlayRef.current) {
        setIsOverlayVisible(false);
      }
    };

    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [toggleKey, toggleModifier]);

  useEffect(() => {
    overlayRef.current = isOverlayVisible;
  }, [isOverlayVisible]);

    const toggleOverlay = () => {
    setIsOverlayVisible((prev) => !prev);
    };

    const openOverlay = () => {
    setIsOverlayVisible(true);
    };

    const closeOverlay = () => {
    setIsOverlayVisible(false);
    };

    const bringToFront = (windowId: string) => {
    setWindowOrder((prev) => {
      const filtered = prev.filter((id) => id !== windowId);
      return [...filtered, windowId];
    });
    };

    const openWindow = (windowId: string) => {
        setWindows((prev) => ({
            ...prev,
            [windowId]: {...prev[windowId], isOpen: true},
        }));
        bringToFront(windowId);
    };

    const closeWindow = (windowId: string) => {
    setWindows((prev) => ({
      ...prev,
      [windowId]: { ...prev[windowId], isOpen: false },
    }));
    };

    const toggleWindow = (windowId: string) => {
    setWindows((prev) => {
      const isCurrentlyOpen = prev[windowId]?.isOpen;
      return {
        ...prev,
        [windowId]: { ...prev[windowId], isOpen: !isCurrentlyOpen },
      };
    });
    setWindowOrder((prev) => {
      const filtered = prev.filter((id) => id !== windowId);
      return [...filtered, windowId];
    });
    };

    const updateWindowPosition = (windowId: string, position: WindowPosition) => {
    setWindows((prev) => ({
      ...prev,
      [windowId]: { ...prev[windowId], position },
    }));
    };

    const updateWindowSize = (windowId: string, size: WindowSize) => {
    setWindows((prev) => {
      const window = prev[windowId];
      const constrainedSize = {
        width: Math.max(size.width, window.minWidth),
        height: Math.max(size.height, window.minHeight),
      };
      return {
        ...prev,
        [windowId]: { ...prev[windowId], size: constrainedSize },
      };
    });
    };

  const showAchievementNotification = (notification: Omit<AchievementNotification, 'id'>) => {
    const newNotification: AchievementNotification = {
      ...notification,
      id: `achievement-${Date.now()}-${Math.random()}`,
    };
    setAchievementNotifications((prev) => [...prev, newNotification]);
  };

  const removeAchievementNotification = (id: string) => {
    setAchievementNotifications((prev) => prev.filter((n) => n.id !== id));
  };

  return (
    <OverlayContext.Provider
      value={{
        isOverlayVisible,
        toggleOverlay,
        openOverlay,
        closeOverlay,
        currentTime,
        windows,
        openWindow,
        closeWindow,
        toggleWindow,
        updateWindowPosition,
        updateWindowSize,
        bringToFront,
        windowOrder,
        config,
        achievementNotifications,
        showAchievementNotification,
        removeAchievementNotification,
        currentGameId,
        setCurrentGameId,
      }}
    >
      {children}
    </OverlayContext.Provider>
  );
}

export function useOverlay(): OverlayContextType {
  const context = useContext(OverlayContext);
  if (!context) {
    throw new Error('useOverlay must be used within OverlayProvider');
  }
  return context;
}
