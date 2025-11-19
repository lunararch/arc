import { useQuery } from '@tanstack/react-query';
import { api } from '../../services/api';

interface PlayerNameProps {
  id?: string | null;
  name?: string | null;
  prefix?: string;
  className?: string;
}

export default function PlayerName({ id, name, prefix = '', className = '' }: PlayerNameProps) {
  const shouldFetch = !!id && !name;
  const { data: profile, isLoading } = useQuery<any>({
    queryKey: ['profile', id],
    queryFn: () => api.getProfileById(id as string),
    enabled: shouldFetch,
    staleTime: 60_000,
  });

  if (!id && !name) return <span className={className}>-</span>;

  if (name) return <span className={className}>{prefix}{name}</span>;


  if (isLoading) return <span className={className}>{prefix}{id?.substring(0,8)}</span>;

  if (profile) {
    const p: any = profile;
    const display = p.displayName || p.display_name || p.username || id?.substring(0,8);
    return <span className={className}>{prefix}{display}</span>;
  }

  return <span className={className}>{prefix}{id?.substring(0,8)}</span>;
}
