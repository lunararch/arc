import React, {useState} from 'react';
import {useQuery} from '@tanstack/react-query';
import {api} from '../../services/api';
import {UserProfilePopup} from '../common/UserProfilePopup';
import type {PublicProfileDto} from '../../types/profile';

interface PlayerNameProps {
  id?: string | null;
  name?: string | null;
  prefix?: string;
  className?: string;
    clickable?: boolean;
    onViewProfile?: (profileId: string) => void;
}

export default function PlayerName({
                                       id,
                                       name,
                                       prefix = '',
                                       className = '',
                                       clickable = true,
                                       onViewProfile
                                   }: PlayerNameProps) {
    const [anchorEl, setAnchorEl] = useState<HTMLElement | null>(null);
  
  const shouldFetch = !!id && !name;
    const {data: profile, isLoading} = useQuery<PublicProfileDto>({
    queryKey: ['profile', id],
    queryFn: () => api.getProfileById(id as string),
    enabled: shouldFetch,
    staleTime: 60_000,
  });

    const handleClick = (event: React.MouseEvent<HTMLElement>) => {
        if (clickable && id) {
            event.stopPropagation();
            setAnchorEl(event.currentTarget);
        }
    };

    const handleClosePopup = () => {
        setAnchorEl(null);
    };

    const handleViewProfile = (profileId: string) => {
        if (onViewProfile) {
            onViewProfile(profileId);
        } else {
            window.dispatchEvent(new CustomEvent('navigate', {detail: 'profile'}));
            window.dispatchEvent(new CustomEvent('viewProfile', {detail: profileId}));
        }
    };

  if (!id && !name) return <span className={className}>-</span>;

    const getDisplayName = () => {
        if (name) return name;
        if (isLoading) return id?.substring(0, 8);
        if (profile) {
            return profile.displayName || profile.username || id?.substring(0, 8);
        }
        return id?.substring(0, 8);
    };

    const display = getDisplayName();
    const isClickable = clickable && !!id;

    return (
        <>
      <span
          className={className}
          onClick={handleClick}
          style={{
              cursor: isClickable ? 'pointer' : 'default',
              textDecoration: isClickable ? 'none' : 'none',
          }}
          onMouseEnter={(e) => {
              if (isClickable) {
                  (e.target as HTMLElement).style.textDecoration = 'underline';
              }
          }}
          onMouseLeave={(e) => {
              (e.target as HTMLElement).style.textDecoration = 'none';
          }}
      >
        {prefix}{display}
      </span>
            {id && (
                <UserProfilePopup
                    profileId={id}
                    anchorEl={anchorEl}
                    onClose={handleClosePopup}
                    onViewProfile={handleViewProfile}
                />
            )}
        </>
    );
}
