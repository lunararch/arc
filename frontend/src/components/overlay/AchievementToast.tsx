import {useEffect, useState} from 'react';

interface AchievementToastProps {
    achievementId: string;
    achievementName: string;
    description?: string;
    points?: number;
    onClose: () => void;
}

export function AchievementToast({
                                     achievementName,
                                     description,
                                     points,
                                     onClose,
                                 }: AchievementToastProps) {
    const [isVisible, setIsVisible] = useState(false);

    useEffect(() => {
        setTimeout(() => setIsVisible(true), 10);

        const timer = setTimeout(() => {
            setIsVisible(false);
            setTimeout(onClose, 300);
        }, 5000);

        return () => clearTimeout(timer);
    }, [onClose]);

    return (
        <div className={`achievement-toast ${isVisible ? 'visible' : ''}`}>
            <div className="achievement-toast__icon">🏆</div>
            <div className="achievement-toast__content">
                <div className="achievement-toast__title">Achievement Unlocked!</div>
                <div className="achievement-toast__name">{achievementName}</div>
                {description && (
                    <div className="achievement-toast__description">{description}</div>
                )}
                {points && (
                    <div className="achievement-toast__points">+{points} points</div>
                )}
            </div>
            <button
                className="achievement-toast__close"
                onClick={() => {
                    setIsVisible(false);
                    setTimeout(onClose, 300);
                }}
            >
                ✕
            </button>
        </div>
    );
}
