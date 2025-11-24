import { useState, useEffect } from 'react';
import { parseServerDate } from '../../utils/date';

interface LobbyCountdownProps {
    createdAt: string;
    durationSeconds?: number;
    onExpire?: () => void;
}

export default function LobbyCountdown({ createdAt, durationSeconds = 60, onExpire }: LobbyCountdownProps) {
    const [timeLeft, setTimeLeft] = useState(() => {
        const createdTimestamp = parseServerDate(createdAt);
        if (!createdTimestamp) return durationSeconds;
        const elapsed = (Date.now() - createdTimestamp) / 1000;
        return Math.ceil(Math.max(0, durationSeconds - elapsed));
    });

    useEffect(() => {
        // Update immediately on mount/prop changes
        const calculateTimeLeft = () => {
            const createdTimestamp = parseServerDate(createdAt);
            if (!createdTimestamp) return durationSeconds;
            const elapsed = (Date.now() - createdTimestamp) / 1000;
            return Math.ceil(Math.max(0, durationSeconds - elapsed));
        };

        setTimeLeft(calculateTimeLeft());

        const interval = setInterval(() => {
            const remaining = calculateTimeLeft();
            setTimeLeft(remaining);

            if (remaining === 0 && onExpire) {
                onExpire();
                clearInterval(interval);
            }
        }, 1000);

        return () => clearInterval(interval);
    }, [createdAt, durationSeconds, onExpire]);

    const minutes = Math.floor(timeLeft / 60);
    const seconds = timeLeft % 60;
    const percentage = durationSeconds > 0 ? (timeLeft / durationSeconds) * 100 : 0;

    const getColorClass = () => {
        if (percentage > 50) return 'countdown-safe';
        if (percentage > 25) return 'countdown-warning';
        return 'countdown-danger';
    };

    return (
        <div className={`lobby-countdown ${getColorClass()}`}>
            <div className="countdown-header">
                <span className="countdown-icon">⏱️</span>
                <span className="countdown-label">Game starts in</span>
            </div>
            <div className="countdown-timer">
                {minutes}:{seconds.toString().padStart(2, '0')}
            </div>
            <div className="countdown-bar">
                <div
                    className="countdown-bar-fill"
                    style={{ width: `${percentage}%` }}
                />
            </div>
            {timeLeft <= 10 && timeLeft > 0 && (
                <div className="countdown-message">
                    {timeLeft <= 5 ? '🔥 Starting soon!' : 'Get ready!'}
                </div>
            )}
            {timeLeft === 0 && (
                <div className="countdown-message">
                    🎮 Starting game...
                </div>
            )}
        </div>
    );
}