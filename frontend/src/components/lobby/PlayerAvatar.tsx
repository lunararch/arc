import {useQuery} from '@tanstack/react-query';
import {api} from '../../services/api';
import type {PublicProfileDto} from '../../types/profile';

interface PlayerAvatarProps {
  id?: string | null;
  size?: number;
  className?: string;
}

export default function PlayerAvatar({ id, size = 40, className = '' }: PlayerAvatarProps) {
  const shouldFetch = !!id;
    const {data: profile} = useQuery<PublicProfileDto>({
    queryKey: ['profile', id],
    queryFn: () => api.getProfileById(id as string),
    enabled: shouldFetch,
    staleTime: 60_000,
  });

    const avatarUrl = profile?.avatarUrl || null;
    const displayName = profile?.displayName || profile?.username || id?.substring(0, 8) || '';

  const initials = displayName.split(' ').map((s: string) => s[0]).slice(0,2).join('').toUpperCase();

  const sizeStyle = { width: `${size}px`, height: `${size}px`, fontSize: `${Math.floor(size/2.5)}px` } as React.CSSProperties;

  if (!id) {
    return (
      <div className={`avatar avatar-empty ${className}`} style={sizeStyle} aria-hidden>
        <span className="avatar-dot" />
      </div>
    );
  }

  if (avatarUrl) {
    return (
      <div className={`avatar ${className}`} style={sizeStyle} title={displayName}>
          <img
              src={avatarUrl}
              alt={displayName}
              style={{width: '100%', height: '100%', objectFit: 'cover', borderRadius: '8px'}}
          />
      </div>
    );
  }

  return (
    <div className={`avatar avatar-initials ${className}`} style={sizeStyle} title={displayName}>
      {initials}
    </div>
  );
}
