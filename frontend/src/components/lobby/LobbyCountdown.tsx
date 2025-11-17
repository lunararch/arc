import { useState, useEffect } from 'react';

interface LobbyCountdownProps {
  createdAt: string;
  durationSeconds?: number;
  onExpire?: () => void;
}

export default function LobbyCountdown({ createdAt, durationSeconds = 60, onExpire }: LobbyCountdownProps) {
  const [timeLeft, setTimeLeft] = useState(0);

  useEffect(() => {
    const calculateTimeLeft = () => {
      const created = new Date(createdAt).getTime();
      const now = Date.now();
      const elapsed = (now - created) / 1000; // seconds elapsed
      const remaining = Math.max(0, durationSeconds - elapsed);
      return Math.ceil(remaining);
    };

    setTimeLeft(calculateTimeLeft());

    const interval = setInterval(() => {
      const remaining = calculateTimeLeft();
      setTimeLeft(remaining);

      if (remaining === 0 && onExpire) {
        onExpire();
      }
    }, 1000);

    return () => clearInterval(interval);
  }, [createdAt, durationSeconds, onExpire]);

  const minutes = Math.floor(timeLeft / 60);
  const seconds = timeLeft % 60;
  const percentage = (timeLeft / durationSeconds) * 100;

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
