import { useQuery } from '@tanstack/react-query';
import { getUsersByIds } from '@/services/user/userService.ts';

export function usePlayers(playerIds: string[]) {
  const { data, isLoading, isError, error } = useQuery({
    queryKey: ['players', playerIds],
    queryFn: () => getUsersByIds(playerIds),
    enabled: playerIds.length > 0,
  });

  return {
    players: data,
    isLoading,
    isError,
    error,
  };
}
